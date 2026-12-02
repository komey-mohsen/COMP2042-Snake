package com.comp2042;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.*;
import javafx.scene.shape.StrokeLineCap;

/** Resolution-independent artwork in local coordinates spanning one unit cell. */
/** Draws coins and oriented snake segments in cell-relative canvas coordinates. */
final class BoardArtwork {
    private BoardArtwork() { }

    /**
     * Draws a snake segment around the current graphics origin.
     * @param g Canvas graphics context
     * @param kind Sprite segment kind
     */
    static void snake(GraphicsContext g, SnakeSprites.Kind kind) {
        Color mint = Color.web("#65e8ba");
        g.setLineCap(StrokeLineCap.ROUND);
        g.setStroke(Color.web("#163f47"));
        g.setLineWidth(0.78);
        segment(g, kind);
        g.setStroke(new LinearGradient(-0.4, -0.4, 0.4, 0.4, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#a5f7d4")), new Stop(1, Color.web("#29bda5"))));
        g.setLineWidth(0.64);
        segment(g, kind);
        if (kind == SnakeSprites.Kind.HEAD) {
            g.setFill(mint);
            g.fillRoundRect(-0.39, -0.44, 0.78, 0.81, 0.42, 0.42);
            for (double x : new double[] {-0.23, 0.10}) {
                g.setFill(Color.web("#f4fff9"));
                g.fillOval(x, -0.30, 0.19, 0.24);
                g.setFill(Color.web("#162d40"));
                g.fillOval(x + 0.055, -0.29, 0.09, 0.13);
                g.setFill(Color.WHITE);
                g.fillOval(x + 0.075, -0.28, 0.035, 0.04);
            }
            g.setFill(Color.web("#209e8e"));
            g.fillOval(-0.20, 0.02, 0.07, 0.05);
            g.fillOval(0.13, 0.02, 0.07, 0.05);
        } else if (kind != SnakeSprites.Kind.TAIL) {
            g.setFill(Color.web("#d4ffe5", 0.48));
            g.fillOval(-0.10, -0.12, 0.13, 0.19);
        }
    }

    private static void segment(GraphicsContext g, SnakeSprites.Kind kind) {
        g.beginPath();
        switch (kind) {
            case HEAD -> { g.moveTo(0, 0.5); g.lineTo(0, -0.05); }
            case BODY -> { g.moveTo(0, -0.5); g.lineTo(0, 0.5); }
            case CORNER -> { g.moveTo(-0.5, 0); g.quadraticCurveTo(0, 0, 0, 0.5); }
            case TAIL -> { g.moveTo(0, -0.5); g.lineTo(0, 0.12); }
        }
        g.stroke();
        if (kind == SnakeSprites.Kind.TAIL) {
            g.setFill(g.getStroke());
            g.fillPolygon(new double[] {-0.24, 0, 0.24}, new double[] {0.04, 0.46, 0.04}, 3);
        }
    }

    /**
     * Draws the given coin around the current graphics origin.
     * @param g Canvas graphics context
     * @param coin Coin whose appearance is drawn
     */
    static void coin(GraphicsContext g, Coin coin) {
        CoinType type = coin.type();
        Color color = Color.web(switch (type) {
            case NORMAL -> "#ff718b";
            case GOLD -> "#ffd166";
            case RAINBOW -> "#d997ff";
            case BLUE -> "#69cfff";
            case SILVER -> "#cad5eb";
        });
        g.setFill(new RadialGradient(0, 0, 0, 0, 0.49, false, CycleMethod.NO_CYCLE,
                new Stop(0, color.deriveColor(0, 1, 1, 0.32)), new Stop(1, Color.TRANSPARENT)));
        g.fillOval(-0.49, -0.49, 0.98, 0.98);
        g.setFill(Color.web("#101c32", 0.7));
        g.fillOval(-0.34, -0.29, 0.72, 0.72);
        g.setFill(new LinearGradient(-0.3, -0.3, 0.3, 0.3, false, CycleMethod.NO_CYCLE,
                new Stop(0, color.brighter()), new Stop(1, color.darker())));
        g.fillOval(-0.35, -0.35, 0.70, 0.70);
        g.setStroke(color.brighter());
        g.setLineWidth(0.045);
        g.strokeOval(-0.27, -0.27, 0.54, 0.54);
        g.setFill(Color.web("#28304c"));
        if (type == CoinType.RAINBOW) {
            g.fillPolygon(new double[] {0.02, -0.16, -0.02, -0.04, 0.17, 0.03},
                    new double[] {-0.22, 0.04, 0.04, 0.23, -0.04, -0.04}, 6);
        } else if (type == CoinType.BLUE) {
            g.setStroke(Color.web("#28304c")); g.setLineWidth(0.06);
            g.strokeLine(-0.17, 0, 0.17, 0);
            g.strokeLine(-0.17, 0, -0.08, -0.09); g.strokeLine(-0.17, 0, -0.08, 0.09);
            g.strokeLine(0.17, 0, 0.08, -0.09); g.strokeLine(0.17, 0, 0.08, 0.09);
        } else if (type == CoinType.SILVER) {
            g.fillRoundRect(-0.13, -0.13, 0.26, 0.26, 0.04, 0.04);
        } else {
            g.fillPolygon(new double[] {0, 0.13, 0, -0.13}, new double[] {-0.19, 0, 0.19, 0}, 4);
        }
        g.setFill(Color.web("#ffffff", 0.7));
        g.fillOval(-0.19, -0.23, 0.10, 0.055);
    }
}
