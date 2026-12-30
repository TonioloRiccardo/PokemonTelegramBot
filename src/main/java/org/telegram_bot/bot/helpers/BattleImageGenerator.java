package org.telegram_bot.bot.helpers;

import org.apache.commons.lang3.StringUtils;
import org.telegram_bot.api.records.finals.ElementType;
import org.telegram_bot.bot.battle.BattleSession;
import org.telegram_bot.bot.battle.PokemonBattle;
import org.telegram_bot.bot.battle.TurnResult;
import org.telegram_bot.database.User;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Random;

/**
 * Genera l'immagine della battaglia Pokémon in stile moderno, pulito e coerente
 * con TeamImageGenerator (palette scura sfumata, card vetrate tinte dal tipo,
 * font Poppins e rendering ad alta qualità senza pixelatura).
 */
public class BattleImageGenerator {

    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;

    // Imposta a true per specchiare orizzontalmente il Pokémon del giocatore
    private static final boolean FLIP_PLAYER_SPRITE = true;

    private static final Font FONT_BOLD;
    private static final Font FONT_REGULAR;

    static {
        FONT_BOLD = loadFont("/fonts/Poppins-Bold.ttf", Font.BOLD);
        FONT_REGULAR = loadFont("/fonts/Poppins-Regular.ttf", Font.PLAIN);
    }

    private BattleImageGenerator() {
    }

    private static Font loadFont(String path, int fallbackStyle) {
        try (var is = BattleImageGenerator.class.getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("Font non trovato: " + path);
                return new Font("SansSerif", fallbackStyle, 16);
            }
            return Font.createFont(Font.TRUETYPE_FONT, is);
        } catch (Exception e) {
            System.err.println("Errore caricamento font " + path + ": " + e.getMessage());
            return new Font("SansSerif", fallbackStyle, 16);
        }
    }

    // Palette coerente con TeamImageGenerator
    private static Color getTypeColor(ElementType type) {
        if (type == null) return new Color(110, 118, 135);
        return switch (type) {
            case NORMAL -> new Color(168, 167, 122);
            case FIRE -> new Color(238, 129, 48);
            case WATER -> new Color(99, 144, 240);
            case ELECTRIC -> new Color(247, 208, 44);
            case GRASS -> new Color(122, 199, 76);
            case ICE -> new Color(150, 217, 214);
            case FIGHTING -> new Color(194, 46, 40);
            case POISON -> new Color(163, 62, 161);
            case GROUND -> new Color(226, 191, 101);
            case FLYING -> new Color(169, 143, 243);
            case PSYCHIC -> new Color(249, 85, 135);
            case BUG -> new Color(166, 185, 26);
            case ROCK -> new Color(182, 161, 54);
            case GHOST -> new Color(115, 87, 151);
            case DRAGON -> new Color(111, 53, 252);
            case DARK -> new Color(112, 87, 70);
            case STEEL -> new Color(183, 183, 206);
            case FAIRY -> new Color(214, 133, 173);
        };
    }

    /**
     * Genera l'immagine della battaglia vista da 'viewer' come BufferedImage.
     */
    public static BufferedImage renderBattle(BattleSession session, User viewer) {
        boolean viewerIsPlayer1 = viewer.getUserId() == session.player1.getUserId();

        User playerUser = viewerIsPlayer1 ? session.player1 : session.player2;
        User opponentUser = viewerIsPlayer1 ? session.player2 : session.player1;

        PokemonBattle playerPokemon = viewerIsPlayer1 ? session.getActivePokemon1() : session.getActivePokemon2();
        PokemonBattle opponentPokemon = viewerIsPlayer1 ? session.getActivePokemon2() : session.getActivePokemon1();

        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();

        // Qualità massima (niente effetto pixelato)
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        Color playerAccent = getPrimaryColor(playerPokemon);
        Color opponentAccent = getPrimaryColor(opponentPokemon);

        // Coordinate centrali delle due piattaforme
        int oppCenterX = 895;
        int oppCenterY = 305;
        int playerCenterX = 365;
        int playerCenterY = 500;

        // 1. Sfondo moderno con cielo sfumato, stelle/bokeh, griglia prospettica e foschia morbida
        drawArenaBackground(g, playerAccent, opponentAccent, playerCenterX, playerCenterY, oppCenterX, oppCenterY);

        // 2. Piattaforme olografiche in prospettiva con tinta del tipo
        drawArenaPlatform(g, oppCenterX, oppCenterY, 340, 102, opponentAccent);
        drawArenaPlatform(g, playerCenterX, playerCenterY, 470, 142, playerAccent);

        // 3. Particelle di energia attorno alle piattaforme
        long seed = (long) playerPokemon.getId() * 31L + opponentPokemon.getId();
        drawPlatformParticles(g, oppCenterX, oppCenterY - 20, 140, 90, opponentAccent, seed + 1);
        drawPlatformParticles(g, playerCenterX, playerCenterY - 30, 195, 120, playerAccent, seed + 2);

        // 4. Sprite dei Pokémon (centrati meglio sulle piattaforme, con ombra radiale morbida)
        drawPokemonSprite(g, opponentPokemon.getSprite(), oppCenterX, oppCenterY + 12, 238, false);
        drawPokemonSprite(g, playerPokemon.getSprite(), playerCenterX, playerCenterY + 16, 328, FLIP_PLAYER_SPRITE);

        // 5. HUD Avversario (in alto a sinistra)
        drawPokemonHud(g, 48, 42, 460, 152,
                "SFIDANTE: " + formatUsername(opponentUser.getUsername()),
                opponentPokemon, false);

        // 6. HUD Giocatore (in basso a destra, sopra la barra inferiore)
        drawPokemonHud(g, WIDTH - 48 - 476, 404, 476, 162,
                "TU: " + formatUsername(playerUser.getUsername()),
                playerPokemon, true);

        // 7. Barra inferiore moderna (stato del turno)
        TurnResult turnState = session.getTurnState(playerUser.getUserId());
        String statusText = switch (turnState) {
            case WAITING -> "Cosa farà " + formatPokemonName(playerPokemon.getName()) + "?";
            case WAITING_OPPONENT -> "In attesa della mossa di " + formatUsername(opponentUser.getUsername()) + "...";
            case TURN_COMPLETED -> "Turno completato!";
            default -> "Cosa farà " + formatPokemonName(playerPokemon.getName()) + "?";
        };
        drawBottomBar(g, 36, 598, WIDTH - 72, 88, statusText, turnState, playerAccent);

        g.dispose();
        return image;
    }

    /**
     * Comodo wrapper per ottenere direttamente i byte PNG (come TeamImageGenerator).
     */
    public static byte[] renderBattleBytes(BattleSession session, User viewer) throws IOException {
        BufferedImage image = renderBattle(session, viewer);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "png", baos);
        return baos.toByteArray();
    }

    private static void drawArenaBackground(Graphics2D g, Color playerAccent, Color opponentAccent,
                                            int playerX, int playerY, int oppX, int oppY) {
        int horizonY = 262;

        // Cielo scuro sfumato (identico alla palette di TeamImageGenerator)
        GradientPaint sky = new GradientPaint(
                0, 0, new Color(13, 18, 30),
                0, horizonY, new Color(28, 22, 50)
        );
        g.setPaint(sky);
        g.fillRect(0, 0, WIDTH, horizonY);

        // Particelle/stelle sottili nel cielo
        Random rng = new Random(42);
        for (int i = 0; i < 45; i++) {
            int sx = rng.nextInt(WIDTH);
            int sy = rng.nextInt(horizonY - 20);
            int size = rng.nextInt(3) + 1;
            int alpha = 25 + rng.nextInt(55);
            g.setColor(new Color(210, 225, 255, alpha));
            g.fillOval(sx, sy, size, size);
        }

        // Piano dell'arena scuro
        GradientPaint floor = new GradientPaint(
                0, horizonY, new Color(20, 30, 46),
                0, HEIGHT, new Color(11, 15, 25)
        );
        g.setPaint(floor);
        g.fillRect(0, horizonY, WIDTH, HEIGHT - horizonY);

        // Griglia prospettica molto discreta sul pavimento per dare profondità
        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(120, 165, 220, 16));
        int vanishX = WIDTH / 2;
        for (int i = -7; i <= 7; i++) {
            int bottomX = vanishX + i * 190;
            g.draw(new Line2D.Double(vanishX + i * 32, horizonY, bottomX, HEIGHT));
        }
        for (int row = 1; row <= 6; row++) {
            double t = Math.pow(row / 6.0, 1.65);
            int ry = horizonY + (int) ((HEIGHT - horizonY) * t);
            int alpha = (int) (10 + 14 * t);
            g.setColor(new Color(120, 165, 220, alpha));
            g.drawLine(0, ry, WIDTH, ry);
        }

        // Luci radiali ambientali colorate dai tipi dei due Pokémon
        drawRadialGlow(g, oppX, oppY - 35, 340,
                withAlpha(opponentAccent, 52));
        drawRadialGlow(g, playerX, playerY - 45, 420,
                withAlpha(playerAccent, 46));

        // Fascia morbida di foschia sull'orizzonte (nessuna linea dura che taglia i piedi dei Pokémon)
        GradientPaint horizonHaze = new GradientPaint(
                0, horizonY - 28, new Color(72, 198, 239, 0),
                0, horizonY, new Color(120, 140, 235, 34)
        );
        g.setPaint(horizonHaze);
        g.fillRect(0, horizonY - 28, WIDTH, 28);

        GradientPaint horizonHazeBottom = new GradientPaint(
                0, horizonY, new Color(120, 140, 235, 28),
                0, horizonY + 46, new Color(20, 30, 46, 0)
        );
        g.setPaint(horizonHazeBottom);
        g.fillRect(0, horizonY, WIDTH, 46);
    }

    private static void drawRadialGlow(Graphics2D g, int cx, int cy, int radius, Color centerColor) {
        RadialGradientPaint glow = new RadialGradientPaint(
                new Point(cx, cy), radius,
                new float[]{0f, 1f},
                new Color[]{centerColor, withAlpha(centerColor, 0)}
        );
        g.setPaint(glow);
        g.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
    }

    private static void drawArenaPlatform(Graphics2D g, int centerX, int centerY, int w, int h, Color accent) {
        int x = centerX - w / 2;
        int y = centerY - h / 2;

        Color cyan = new Color(96, 214, 245);
        Color ringTint = blendColors(cyan, accent, 0.35f);

        // Alone morbido diffuso sotto la piattaforma
        RadialGradientPaint padGlow = new RadialGradientPaint(
                new Point(centerX, centerY), w / 1.75f,
                new float[]{0f, 0.65f, 1f},
                new Color[]{
                        withAlpha(ringTint, 85),
                        withAlpha(accent, 28),
                        new Color(0, 0, 0, 0)
                }
        );
        g.setPaint(padGlow);
        g.fillOval(x - 50, y - 30, w + 100, h + 60);

        // Base scura semitrasparente
        g.setColor(new Color(16, 22, 36, 215));
        g.fill(new Ellipse2D.Double(x, y, w, h));

        // Bordo esterno sfumato
        g.setStroke(new BasicStroke(2.5f));
        g.setPaint(new GradientPaint(x, y, withAlpha(ringTint, 210), x + w, y + h, withAlpha(accent, 165)));
        g.draw(new Ellipse2D.Double(x, y, w, h));

        // Anello intermedio
        int inset1X = (int) (w * 0.14);
        int inset1Y = (int) (h * 0.18);
        g.setStroke(new BasicStroke(1.8f));
        g.setColor(withAlpha(ringTint, 115));
        g.draw(new Ellipse2D.Double(x + inset1X, y + inset1Y, w - inset1X * 2, h - inset1Y * 2));

        // Nucleo interno luminoso
        int inset2X = (int) (w * 0.30);
        int inset2Y = (int) (h * 0.32);
        g.setColor(withAlpha(ringTint, 42));
        g.fill(new Ellipse2D.Double(x + inset2X, y + inset2Y, w - inset2X * 2, h - inset2Y * 2));
        g.setColor(withAlpha(accent, 150));
        g.setStroke(new BasicStroke(1.6f));
        g.draw(new Ellipse2D.Double(x + inset2X, y + inset2Y, w - inset2X * 2, h - inset2Y * 2));
    }

    private static void drawPlatformParticles(Graphics2D g, int cx, int cy, int spreadX, int spreadY,
                                              Color accent, long seed) {
        Random rng = new Random(seed);
        for (int i = 0; i < 14; i++) {
            int px = cx + rng.nextInt(spreadX * 2) - spreadX;
            int py = cy + rng.nextInt(spreadY) - spreadY / 2;
            int r = 2 + rng.nextInt(4);
            int alpha = 60 + rng.nextInt(95);
            g.setColor(withAlpha(blendColors(Color.WHITE, accent, 0.55f), alpha));
            g.fillOval(px, py, r, r);
        }
    }

    private static void drawPokemonSprite(Graphics2D g, BufferedImage sprite, int centerX, int baselineY,
                                          int targetSize, boolean flipHorizontal) {
        if (sprite == null) {
            return;
        }

        double scale = Math.min((double) targetSize / sprite.getWidth(), (double) targetSize / sprite.getHeight());
        int drawW = (int) Math.round(sprite.getWidth() * scale);
        int drawH = (int) Math.round(sprite.getHeight() * scale);

        int drawX = centerX - drawW / 2;
        int drawY = baselineY - drawH;

        // Ombra radiale morbida (molto più naturale di un'ellisse piatta)
        int shadowRadius = Math.max(24, (int) (drawW * 0.34));
        RadialGradientPaint shadow = new RadialGradientPaint(
                new Point(centerX, baselineY - 6), shadowRadius,
                new float[]{0f, 1f},
                new Color[]{new Color(0, 0, 0, 145), new Color(0, 0, 0, 0)}
        );
        Graphics2D sg = (Graphics2D) g.create();
        sg.translate(centerX, baselineY - 6);
        sg.scale(1.0, 0.28);
        sg.translate(-centerX, -(baselineY - 6));
        sg.setPaint(shadow);
        sg.fillOval(centerX - shadowRadius, (baselineY - 6) - shadowRadius, shadowRadius * 2, shadowRadius * 2);
        sg.dispose();

        if (flipHorizontal) {
            g.drawImage(sprite, drawX + drawW, drawY, -drawW, drawH, null);
        } else {
            g.drawImage(sprite, drawX, drawY, drawW, drawH, null);
        }
    }

    private static void drawPokemonHud(Graphics2D g, int x, int y, int w, int h,
                                       String trainerLabel, PokemonBattle pokemon, boolean showNumericHp) {
        Color accent = getPrimaryColor(pokemon);
        Shape card = new RoundRectangle2D.Float(x, y, w, h, 22, 22);

        // Ombra esterna morbida
        g.setColor(new Color(0, 0, 0, 105));
        g.fill(new RoundRectangle2D.Float(x + 4, y + 6, w, h, 22, 22));

        // Sfondo card coerente con TeamImageGenerator
        GradientPaint cardBg = new GradientPaint(
                x, y, withAlpha(accent, 68),
                x + w, y + h, new Color(18, 24, 38, 238)
        );
        g.setPaint(cardBg);
        g.fill(card);

        // Riflesso superiore sottile (effetto vetro moderno)
        Shape oldClip = g.getClip();
        g.setClip(card);
        GradientPaint topShine = new GradientPaint(
                x, y, new Color(255, 255, 255, 28),
                x, y + 36, new Color(255, 255, 255, 0)
        );
        g.setPaint(topShine);
        g.fillRect(x, y, w, 36);
        g.setClip(oldClip);

        // Bordo accentuato
        g.setStroke(new BasicStroke(2f));
        g.setColor(withAlpha(accent, 200));
        g.draw(card);

        // Etichetta allenatore
        g.setFont(FONT_BOLD.deriveFont(13f));
        g.setColor(new Color(203, 213, 225));
        g.drawString(trainerLabel.toUpperCase(), x + 22, y + 29);

        // ID Pokédex discreto in alto a destra
        String dexId = String.format("#%04d", pokemon.getId());
        g.setFont(FONT_REGULAR.deriveFont(14f));
        FontMetrics idFm = g.getFontMetrics();
        g.setColor(new Color(203, 213, 225, 190));
        g.drawString(dexId, x + w - 22 - idFm.stringWidth(dexId), y + 29);

        // Nome Pokémon
        g.setFont(FONT_BOLD.deriveFont(28f));
        g.setColor(Color.WHITE);
        g.drawString(formatPokemonName(pokemon.getName()), x + 22, y + 63);

        // Badge dei tipi
        int badgeX = x + 22;
        int badgeY = y + 75;
        List<ElementType> types = pokemon.getTypes();
        if (types != null) {
            for (ElementType t : types) {
                badgeX += drawTypeBadge(g, badgeX, badgeY, t) + 8;
            }
        }

        // Barra PS
        int barY = showNumericHp ? y + 116 : y + 112;
        drawHpBar(g, x + 22, barY, w - 44, pokemon.getCurrentHp(), pokemon.getHpDefault(), showNumericHp);
    }

    private static void drawHpBar(Graphics2D g, int x, int y, int width, int currentHp, int maxHp, boolean showNumericHp) {
        int clampedHp = Math.max(0, currentHp);
        double ratio = maxHp <= 0 ? 0.0 : Math.max(0.0, Math.min(1.0, (double) clampedHp / maxHp));

        // Etichetta PS
        g.setFont(FONT_BOLD.deriveFont(14f));
        g.setColor(new Color(148, 163, 184));
        g.drawString("PS", x, y + 14);

        // Barra
        int barX = x + 32;
        int hpTextReserve = showNumericHp ? 94 : 0;
        int barW = width - 32 - hpTextReserve;
        int barH = 14;

        g.setColor(new Color(255, 255, 255, 28));
        g.fillRoundRect(barX, y + 2, barW, barH, 8, 8);

        int fillW = (int) Math.round(barW * ratio);
        if (fillW > 0) {
            Color barTop;
            Color barBottom;
            if (ratio > 0.5) {
                barTop = new Color(110, 238, 154);
                barBottom = new Color(34, 197, 94);
            } else if (ratio > 0.2) {
                barTop = new Color(253, 224, 71);
                barBottom = new Color(234, 179, 8);
            } else {
                barTop = new Color(252, 134, 134);
                barBottom = new Color(220, 38, 38);
            }
            g.setPaint(new GradientPaint(barX, y + 2, barTop, barX, y + 2 + barH, barBottom));
            g.fillRoundRect(barX, y + 2, fillW, barH, 8, 8);

            // Lucentezza superiore sottile sulla barra HP
            g.setColor(new Color(255, 255, 255, 55));
            g.fillRoundRect(barX + 1, y + 3, Math.max(0, fillW - 2), 4, 4, 4);
        }

        // Valore numerico per il giocatore
        if (showNumericHp) {
            String hpText = clampedHp + " / " + maxHp;
            g.setFont(FONT_BOLD.deriveFont(15f));
            FontMetrics fm = g.getFontMetrics();
            g.setColor(Color.WHITE);
            g.drawString(hpText, x + width - fm.stringWidth(hpText), y + 15);
        }
    }

    private static int drawTypeBadge(Graphics2D g, int x, int y, ElementType type) {
        Color color = getTypeColor(type);
        String label = type.getItalianName().toUpperCase();

        g.setFont(FONT_BOLD.deriveFont(12f));
        FontMetrics fm = g.getFontMetrics();
        int padX = 12;
        int w = fm.stringWidth(label) + padX * 2;
        int h = 24;

        g.setColor(color);
        g.fillRoundRect(x, y, w, h, 12, 12);

        boolean isLight = type == ElementType.ELECTRIC || type == ElementType.ICE || type == ElementType.GROUND;
        g.setColor(isLight ? new Color(20, 20, 20) : Color.WHITE);
        g.drawString(label, x + padX, y + (h - fm.getHeight()) / 2 + fm.getAscent());

        return w;
    }

    private static void drawBottomBar(Graphics2D g, int x, int y, int w, int h,
                                      String message, TurnResult result, Color accent) {
        Shape bar = new RoundRectangle2D.Float(x, y, w, h, 24, 24);

        // Ombra esterna leggera
        g.setColor(new Color(0, 0, 0, 95));
        g.fill(new RoundRectangle2D.Float(x + 2, y + 4, w, h, 24, 24));

        // Sfondo scuro semitrasparente
        g.setColor(new Color(18, 24, 38, 236));
        g.fill(bar);

        // Riflesso superiore interno
        Shape oldClip = g.getClip();
        g.setClip(bar);
        g.setPaint(new GradientPaint(x, y, new Color(255, 255, 255, 20), x, y + 26, new Color(255, 255, 255, 0)));
        g.fillRect(x, y, w, 26);
        g.setClip(oldClip);

        // Bordo sfumato azzurro/viola (stesso stile dell'header di TeamImageGenerator)
        g.setStroke(new BasicStroke(2f));
        g.setPaint(new GradientPaint(x, y, new Color(72, 198, 239), x + w, y, new Color(167, 139, 250)));
        g.draw(bar);

        // Testo principale
        g.setFont(FONT_BOLD.deriveFont(26f));
        FontMetrics fm = g.getFontMetrics();
        int textY = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(Color.WHITE);
        g.drawString(message, x + 36, textY);

        // Pillola stato turno con pallino indicatore
        String badgeText;
        Color badgeBg;
        Color dotColor;

        switch (result) {
            case WAITING -> {
                badgeText = "TUO TURNO";
                badgeBg = withAlpha(accent, 195);
                dotColor = new Color(134, 239, 172); // verde
            }
            case WAITING_OPPONENT -> {
                badgeText = "ATTESA";
                badgeBg = new Color(100, 116, 139, 145);
                dotColor = new Color(253, 224, 71); // giallo
            }
            case TURN_COMPLETED -> {
                badgeText = "COMPLETATO";
                badgeBg = new Color(34, 197, 94, 170);
                dotColor = Color.WHITE;
            }
            default -> {
                badgeText = "—";
                badgeBg = new Color(100, 116, 139, 145);
                dotColor = new Color(203, 213, 225);
            }
        }

        g.setFont(FONT_BOLD.deriveFont(14f));
        FontMetrics bfm = g.getFontMetrics();
        int bw = bfm.stringWidth(badgeText) + 52;
        int bh = 38;
        int bx = x + w - bw - 28;
        int by = y + (h - bh) / 2;

        g.setColor(badgeBg);
        g.fillRoundRect(bx, by, bw, bh, 19, 19);

        // Pallino stato
        int dotSize = 9;
        g.setColor(dotColor);
        g.fillOval(bx + 16, by + (bh - dotSize) / 2, dotSize, dotSize);

        g.setColor(Color.WHITE);
        g.drawString(badgeText, bx + 33, by + (bh - bfm.getHeight()) / 2 + bfm.getAscent());
    }

    private static Color getPrimaryColor(PokemonBattle pokemon) {
        if (pokemon == null || pokemon.getTypes() == null || pokemon.getTypes().isEmpty()) {
            return new Color(99, 144, 240);
        }
        return getTypeColor(pokemon.getTypes().get(0));
    }

    private static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
    }

    private static Color blendColors(Color c1, Color c2, float ratio) {
        float inv = 1f - ratio;
        return new Color(
                Math.round(c1.getRed() * inv + c2.getRed() * ratio),
                Math.round(c1.getGreen() * inv + c2.getGreen() * ratio),
                Math.round(c1.getBlue() * inv + c2.getBlue() * ratio)
        );
    }

    private static String formatPokemonName(String name) {
        if (name == null || name.isBlank()) return "Pokémon";
        return StringUtils.capitalize(name);
    }

    private static String formatUsername(String username) {
        if (username == null || username.isBlank()) return "Allenatore";
        return username;
    }
}