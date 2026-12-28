package org.telegram_bot.bot.helpers;

import org.apache.commons.lang3.StringUtils;
import org.telegram_bot.api.records.finals.BaseStats;
import org.telegram_bot.api.records.finals.ElementType;
import org.telegram_bot.api.records.finals.Pokemon;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TeamImageGenerator {

    private static final int WIDTH = 1000;
    private static final int HEIGHT = 640;

    private static final int PADDING = 32;
    private static final int HEADER_HEIGHT = 82;
    private static final int COLS = 2;
    private static final int ROWS = 3;
    private static final int GAP = 20;

    private static final int MAX_SPRITE_CACHE = 42;

    private static final Map<String, BufferedImage> SPRITE_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, BufferedImage> eldest) {
                    return size() > MAX_SPRITE_CACHE;
                }
            }
    );

    private static BufferedImage loadSprite(String url) {
        if (url == null || url.isBlank()) return null;

        BufferedImage cached = SPRITE_CACHE.get(url);
        if (cached != null) {
            return cached;
        }

        try {
            BufferedImage downloaded = ImageIO.read(URI.create(url).toURL());
            if (downloaded != null) {
                SPRITE_CACHE.put(url, downloaded);
            }
            return downloaded;
        } catch (Exception e) {
            System.err.println("Errore caricamento sprite: " + url);
            return null;
        }
    }

    // Palette colori ufficiali/piacevoli per ogni tipo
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

    private static final Font FONT_BOLD;
    private static final Font FONT_REGULAR;

    static {
        FONT_BOLD = loadFont("/fonts/Poppins-Bold.ttf", Font.BOLD);
        FONT_REGULAR = loadFont("/fonts/Poppins-Regular.ttf", Font.PLAIN);
    }

    private static Font loadFont(String path, int fallbackStyle) {
        try (var is = TeamImageGenerator.class.getResourceAsStream(path)) {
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

    /**
     * Genera l'immagine PNG del team (lista di 6 Elementi, con null per gli slot vuoti).
     */
    public static byte[] generateTeamImage(String trainerName, List<Pokemon> pokemons) throws IOException {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();

        // Qualità massima per bordi, testo e sprite
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // 1. Sfondo sfumato scuro
        GradientPaint bgGradient = new GradientPaint(
                0, 0, new Color(16, 22, 34),
                WIDTH, HEIGHT, new Color(28, 22, 48)
        );
        g.setPaint(bgGradient);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // 2. Header
        long filledCount = pokemons.stream().filter(p -> p != null).count();
        drawHeader(g, trainerName, (int) filledCount);

        // 3. Griglia 2x3 di card
        int cardWidth = (WIDTH - (PADDING * 2) - GAP) / COLS;
        int gridTop = HEADER_HEIGHT + 16;
        int availableHeight = HEIGHT - gridTop - PADDING;
        int cardHeight = (availableHeight - (GAP * (ROWS - 1))) / ROWS;

        for (int i = 0; i < 6; i++) {
            int col = i % COLS;
            int row = i / COLS;
            int x = PADDING + col * (cardWidth + GAP);
            int y = gridTop + row * (cardHeight + GAP);

            Pokemon pokemon = (i < pokemons.size()) ? pokemons.get(i) : null;
            drawCard(g, x, y, cardWidth, cardHeight, i + 1, pokemon);
        }

        g.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "png", baos);
        return baos.toByteArray();
    }

    private static void drawHeader(Graphics2D g, String trainerName, int filledCount) {
        int barW = 580;
        int barH = 50;
        int barX = (WIDTH - barW) / 2;
        int barY = 24;

        // Sfondo barra header
        g.setColor(new Color(255, 255, 255, 18));
        g.fillRoundRect(barX, barY, barW, barH, 24, 24);

        // Bordo sfumato azzurro/viola
        g.setStroke(new BasicStroke(2f));
        g.setPaint(new GradientPaint(barX, barY, new Color(72, 198, 239), barX + barW, barY, new Color(167, 139, 250)));
        g.drawRoundRect(barX, barY, barW, barH, 24, 24);

        // Testo centrato
        String title = "TEAM DI " + trainerName.toUpperCase() + "   •   " + filledCount + " / 6 POKÉMON";
        g.setFont(FONT_BOLD.deriveFont(22f));
        FontMetrics fm = g.getFontMetrics();
        int textX = barX + (barW - fm.stringWidth(title)) / 2;
        int textY = barY + (barH - fm.getHeight()) / 2 + fm.getAscent();

        g.setColor(Color.WHITE);
        g.drawString(title, textX, textY);
    }

    private static void drawCard(Graphics2D g, int x, int y, int w, int h, int slotNumber, Pokemon pokemon) {
        Shape clip = new RoundRectangle2D.Float(x, y, w, h, 20, 20);

        if (pokemon == null) {
            // Card vuota con bordo tratteggiato
            g.setColor(new Color(255, 255, 255, 10));
            g.fill(clip);

            Stroke dashed = new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{8, 6}, 0);
            g.setStroke(dashed);
            g.setColor(new Color(148, 163, 184, 120));
            g.draw(clip);

            drawSlotBadge(g, x, y, slotNumber, new Color(100, 116, 139));

            // Testo centrale "Slot vuoto"
            g.setFont(FONT_BOLD.deriveFont(28f));
            g.setColor(new Color(148, 163, 184));
            String emptyText = "+ SLOT VUOTO";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(emptyText, x + (w - fm.stringWidth(emptyText)) / 2, y + h / 2 + fm.getAscent() / 2 - 2);
            return;
        }

        // Ricava i tipi del Pokémon (adatta questa riga alla tua classe Pokemon/Types se necessario)
        List<ElementType> types = pokemon.getTypes();
        ElementType primary = types.isEmpty() ? ElementType.NORMAL : types.get(0);
        Color accent = getTypeColor(primary);

        // Sfondo card con leggera tinta del tipo principale
        GradientPaint cardBg = new GradientPaint(
                x, y, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 65),
                x + w, y + h, new Color(25, 30, 45, 220)
        );
        g.setPaint(cardBg);
        g.fill(clip);

        // Bordo colorato
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 190));
        g.draw(clip);

        // Numero slot in alto a sinistra
        drawSlotBadge(g, x, y, slotNumber, accent);

        // Sprite del Pokémon
        BufferedImage sprite = loadSprite(pokemon.sprite_url());
        if (sprite != null) {
            int spriteSize = h - 22;
            int sx = x + 38;
            int sy = y + (h - spriteSize) / 2;
            g.drawImage(sprite, sx, sy, spriteSize, spriteSize, null);
        }

        // Zona testi a destra dello sprite
        int textX = x + h + 28;
        int currentY = y + 48;

        // Badge dei tipi
        int badgeX = textX;
        for (ElementType t : types) {
            badgeX += drawTypeBadge(g, badgeX, currentY - 22, t) + 8;
        }

        // Nome Pokémon
        g.setFont(FONT_BOLD.deriveFont(28f));
        g.setColor(Color.WHITE);
        g.drawString(StringUtils.capitalize(pokemon.name()), textX, currentY + 34);

        // ID Pokédex sotto al nome
        g.setFont(FONT_REGULAR.deriveFont(15f));
        g.setColor(new Color(203, 213, 225));
        g.drawString(String.format("#%04d", pokemon.id()), textX, currentY + 62);
    }

    private static void drawSlotBadge(Graphics2D g, int cardX, int cardY, int slotNumber, Color color) {
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 180));
        g.fillRoundRect(cardX + 12, cardY + 12, 28, 28, 8, 8);

        g.setFont(FONT_BOLD.deriveFont(16f));
        g.setColor(Color.WHITE);
        String num = String.valueOf(slotNumber);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(num, cardX + 12 + (28 - fm.stringWidth(num)) / 2, cardY + 12 + (28 - fm.getHeight()) / 2 + fm.getAscent());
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

        // Testo scuro per tipi molto chiari (es. Elettro), bianco per gli altri
        boolean isLight = type == ElementType.ELECTRIC || type == ElementType.ICE || type == ElementType.GROUND;
        g.setColor(isLight ? new Color(20, 20, 20) : Color.WHITE);
        g.drawString(label, x + padX, y + (h - fm.getHeight()) / 2 + fm.getAscent());

        return w;
    }

    public static byte[] generateSinglePokemonImage(int slotPosition, Pokemon pokemon) throws IOException {
        int cardW = 640;
        int cardH = 780;

        BufferedImage image = new BufferedImage(cardW, cardH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // 1. Sfondo scuro coerente con il team
        g.setPaint(new GradientPaint(0, 0, new Color(16, 22, 34), cardW, cardH, new Color(28, 22, 48)));
        g.fillRect(0, 0, cardW, cardH);

        // Caso slot vuoto
        if (pokemon == null) {
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{10, 8}, 0));
            g.setColor(new Color(148, 163, 184, 140));
            g.drawRoundRect(28, 28, cardW - 56, cardH - 56, 28, 28);

            g.setFont(FONT_BOLD.deriveFont(28f));
            g.setColor(new Color(148, 163, 184));
            String emptyText = "SLOT " + slotPosition + " VUOTO";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(emptyText, (cardW - fm.stringWidth(emptyText)) / 2, cardH / 2);

            g.dispose();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            return baos.toByteArray();
        }

        List<ElementType> types = pokemon.getTypes();
        ElementType primary = types.isEmpty() ? ElementType.NORMAL : types.get(0);
        Color accent = getTypeColor(primary);

        // 2. Cornice esterna della carta con tinta del tipo
        Shape cardFrame = new RoundRectangle2D.Float(24, 24, cardW - 48, cardH - 48, 28, 28);
        g.setPaint(new GradientPaint(
                24, 24, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 75),
                cardW - 24, cardH - 24, new Color(20, 26, 40, 240)
        ));
        g.fill(cardFrame);
        g.setStroke(new BasicStroke(3f));
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 210));
        g.draw(cardFrame);

        // 3. Header: Slot + Nome + PS placeholder
        drawSlotBadge(g, 38, 38, slotPosition, accent);

        g.setFont(FONT_BOLD.deriveFont(34f));
        g.setColor(Color.WHITE);
        g.drawString(StringUtils.capitalize(pokemon.name()), 92, 76);

        g.setFont(FONT_REGULAR.deriveFont(16f));
        g.setColor(new Color(203, 213, 225));
        g.drawString(String.format("#%04d", pokemon.id()), 92, 98);

        // PS in alto a destra
        String hpText = "PS " + pokemon.getStat(BaseStats.HP);
        g.setFont(FONT_BOLD.deriveFont(24f));
        FontMetrics hpFm = g.getFontMetrics();
        g.setColor(new Color(134, 239, 172));
        g.drawString(hpText, cardW - 56 - hpFm.stringWidth(hpText), 76);

        // Badge dei tipi sotto al nome
        int badgeX = 92;
        for (ElementType t : types) {
            badgeX += drawTypeBadge(g, badgeX, 110, t) + 8;
        }

        // 4. Riquadro centrale con sprite grande
        int artX = 52;
        int artY = 152;
        int artW = cardW - 104;
        int artH = 290;

        g.setColor(new Color(12, 16, 28, 170));
        g.fillRoundRect(artX, artY, artW, artH, 20, 20);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 120));
        g.drawRoundRect(artX, artY, artW, artH, 20, 20);

        BufferedImage sprite = loadSprite(pokemon.sprite_url());
        if (sprite != null) {
            int spriteSize = 250;
            g.drawImage(sprite, artX + (artW - spriteSize) / 2, artY + (artH - spriteSize) / 2, spriteSize, spriteSize, null);
        }

        // 5. Statistiche base (placeholder)
        int statsY = 478;
        g.setFont(FONT_BOLD.deriveFont(16f));
        g.setColor(new Color(203, 213, 225));
        g.drawString("STATISTICHE BASE", 56, statsY);

        drawStatBar(g, 56, statsY + 18, cardW - 112, "ATT", pokemon.getStat(BaseStats.ATTACK), 150, new Color(248, 113, 113));
        drawStatBar(g, 56, statsY + 46, cardW - 112, "DIF", pokemon.getStat(BaseStats.DEFENSE), 150, new Color(96, 165, 250));
        drawStatBar(g, 56, statsY + 74, cardW - 112, "VEL", pokemon.getStat(BaseStats.SPEED), 150, new Color(250, 204, 21));

        // 6. Griglia 2x2 Mosse (placeholder)
        int movesY = 602;
        g.setFont(FONT_BOLD.deriveFont(16f));
        g.setColor(new Color(203, 213, 225));
        g.drawString("MOSSE", 56, movesY);

        String[] placeholderMoves = {"Lanciafiamme • 90", "Artigliombra • 70", "Eterelama • 75", "— Vuota —"};
        int moveW = (cardW - 112 - 14) / 2;
        int moveH = 44;
        for (int i = 0; i < 4; i++) {
            int mx = 56 + (i % 2) * (moveW + 14);
            int my = movesY + 16 + (i / 2) * (moveH + 12);

            g.setColor(new Color(255, 255, 255, 16));
            g.fillRoundRect(mx, my, moveW, moveH, 12, 12);
            g.setStroke(new BasicStroke(1f));
            g.setColor(new Color(255, 255, 255, 35));
            g.drawRoundRect(mx, my, moveW, moveH, 12, 12);

            g.setFont(FONT_BOLD.deriveFont(15f));
            g.setColor(i == 3 ? new Color(148, 163, 184) : Color.WHITE);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(placeholderMoves[i], mx + 14, my + (moveH - fm.getHeight()) / 2 + fm.getAscent());
        }

        g.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "png", baos);
        return baos.toByteArray();
    }

    private static void drawStatBar(Graphics2D g, int x, int y, int width, String label, int value, int max, Color barColor) {
        g.setFont(FONT_BOLD.deriveFont(14f));
        g.setColor(new Color(203, 213, 225));
        g.drawString(label, x, y + 14);

        int barX = x + 48;
        int barW = width - 96;
        int barH = 12;

        g.setColor(new Color(255, 255, 255, 25));
        g.fillRoundRect(barX, y + 3, barW, barH, 6, 6);

        int fillW = (int) (barW * Math.min(1.0, (double) value / max));
        g.setColor(barColor);
        g.fillRoundRect(barX, y + 3, fillW, barH, 6, 6);

        g.setColor(Color.WHITE);
        g.drawString(String.valueOf(value), barX + barW + 12, y + 14);
    }
}