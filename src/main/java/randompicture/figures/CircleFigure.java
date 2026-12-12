package randompicture.figures;

import randompicture.ui.DrawingPanel;

import java.awt.Graphics2D;
import java.util.Random;

/** Окружность диаметром size. */
public class CircleFigure extends Figure {

    private final double centerX;
    private final double centerY;
    private final double radius;

    /** Создаёт окружность с центром в точке (x, y). */
    public CircleFigure(double x, double y, double size, Random random) {
        super(random);
        centerX = x;
        centerY = y;
        radius = size / 2;
    }

    /** Рисует окружность. */
    @Override
    protected void drawShape(Graphics2D g, DrawingPanel panel) {
        int r = panel.toScreenLength(radius);
        g.drawOval(panel.toScreenX(centerX) - r, panel.toScreenY(centerY) - r, 2 * r, 2 * r);
    }
}
