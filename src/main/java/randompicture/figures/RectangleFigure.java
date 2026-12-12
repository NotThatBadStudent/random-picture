package randompicture.figures;

import randompicture.ui.DrawingPanel;

import java.awt.Graphics2D;
import java.util.Random;

/** Прямоугольник шириной size и случайной высотой. */
public class RectangleFigure extends Figure {

    private final double[] xs;
    private final double[] ys;

    /** Создаёт прямоугольник с центром в точке (x, y). */
    public RectangleFigure(double x, double y, double size, Random random) {
        super(random);
        double halfWidth = size / 2;
        double halfHeight = size * (0.2 + 0.4 * random.nextDouble());
        xs = new double[]{x - halfWidth, x + halfWidth, x + halfWidth, x - halfWidth};
        ys = new double[]{y - halfHeight, y - halfHeight, y + halfHeight, y + halfHeight};
    }

    /** Рисует прямоугольник. */
    @Override
    protected void drawShape(Graphics2D g, DrawingPanel panel) {
        drawPolyline(g, panel, xs, ys, true);
    }
}
