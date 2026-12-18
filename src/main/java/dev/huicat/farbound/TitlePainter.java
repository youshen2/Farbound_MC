package dev.huicat.farbound;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;

final class TitlePainter {
    static final int WIDTH = 2048, HEIGHT = 512;
    private static final Font FACE = loadFont();

    private static Font loadFont() {
        try (var stream = TitlePainter.class.getResourceAsStream("/assets/farbound/font/harmonyos_sans_sc_black.ttf")) {
            return Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(350f);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        } catch (FontFormatException ex) {
            throw new IllegalStateException(ex);
        }
    }

    // 后台按需栅格化，只有最后上传纹理的步骤在渲染线程上执行。
    static BufferedImage render(String name, String fallback) {
        if (FACE.canDisplayUpTo(name) >= 0) name = fallback;
        var image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
        var g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Shape title = outline(g, name);
        g.translate(0,3);
        for (int i=34; i>=2; i-=4) {
            g.setStroke(new BasicStroke(i,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g.setColor(new Color(9,17,20,5));
            g.draw(title);
        }
        g.translate(0,-3);
        g.setColor(Color.WHITE);
        g.fill(title);
        g.dispose();
        return image;
    }

    // 中文按全角字身排列，拉丁字母保留字宽。长地名整体等比缩小。
    private static Shape outline(Graphics2D g, String name) {
        var glyphs = FACE.createGlyphVector(g.getFontRenderContext(), name);
        boolean han = name.codePoints().allMatch(Character::isIdeographic);
        for (int i=0; i<glyphs.getNumGlyphs(); i++) {
            double x = han ? 441*i : glyphs.getGlyphPosition(i).getX()+14*i;
            glyphs.setGlyphPosition(i,new Point2D.Double(x,0));
        }
        var shape = glyphs.getOutline();
        var bounds = shape.getBounds2D();
        double scale = Math.min(1, Math.min((WIDTH-160)/bounds.getWidth(), (HEIGHT-60)/bounds.getHeight()));
        var transform = AffineTransform.getTranslateInstance(WIDTH/2., HEIGHT/2.);
        transform.scale(scale,scale);
        transform.translate(-bounds.getCenterX(),-bounds.getCenterY());
        return transform.createTransformedShape(shape);
    }
}
