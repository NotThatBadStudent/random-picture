package randompicture.figures;

import randompicture.ui.DrawingPanel;

import java.awt.Graphics2D;
import java.util.Random;

/** Парабола y = a(x - x0)² + y0 на отрезке длиной size, рисуется ломаной. */
public class ParabolaFigure extends Figure {

    private static final int POINTS = 21;

    private final double[] xs = new double[POINTS];
    private final double[] ys = new double[POINTS];

    /** Создаёт параболу с вершиной в точке (x, y) и случайным коэффициентом a. */
    public ParabolaFigure(double x, double y, double size, Random random) {
        super(random);
        double half = size / 2;
        double depth = size * (random.nextDouble() - 0.5) * 2;
        double a = depth / (half * half);
        for (int i = 0; i < POINTS; i++) {
            xs[i] = x - half + size * i / (POINTS - 1);
            ys[i] = a * (xs[i] - x) * (xs[i] - x) + y;
        }
    }

    /** Рисует параболу. */
    @Override
    protected void drawShape(Graphics2D g, DrawingPanel panel) {
        drawPolyline(g, panel, xs, ys, false);
    }
}
