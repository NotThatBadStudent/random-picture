package randompicture.figures;

import randompicture.ui.DrawingPanel;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

/** Базовая фигура рисунка: хранит цвет и умеет рисовать себя на панели. */
public abstract class Figure {

    private static final Color[] COLORS = {
            new Color(200, 30, 30), new Color(30, 110, 200), new Color(20, 150, 60),
            new Color(230, 120, 0), new Color(140, 50, 170), new Color(0, 150, 150)
    };

    private final Color color;

    /** Создаёт фигуру со случайным цветом из палитры. */
    protected Figure(Random random) {
        color = COLORS[random.nextInt(COLORS.length)];
    }

    /** Рисует фигуру её цветом. */
    public void draw(Graphics2D g, DrawingPanel panel) {
        g.setColor(color);
        drawShape(g, panel);
    }

    /** Рисует контур конкретной фигуры. */
    protected abstract void drawShape(Graphics2D g, DrawingPanel panel);

    /** Рисует ломаную по точкам в координатах области; при closed = true ломаная замыкается. */
    protected void drawPolyline(Graphics2D g, DrawingPanel panel, double[] xs, double[] ys, boolean closed) {
        int[] screenXs = new int[xs.length];
        int[] screenYs = new int[ys.length];
        for (int i = 0; i < xs.length; i++) {
            screenXs[i] = panel.toScreenX(xs[i]);
            screenYs[i] = panel.toScreenY(ys[i]);
        }
        if (closed) {
            g.drawPolygon(screenXs, screenYs, xs.length);
        } else {
            g.drawPolyline(screenXs, screenYs, xs.length);
        }
    }
}
