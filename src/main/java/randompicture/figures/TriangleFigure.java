package randompicture.figures;

import randompicture.ui.DrawingPanel;

import java.awt.Graphics2D;
import java.util.Random;

/** Треугольник со случайным положением вершин в квадрате со стороной size. */
public class TriangleFigure extends Figure {

    private final double[] xs;
    private final double[] ys;

    /** Создаёт треугольник около точки (x, y). */
    public TriangleFigure(double x, double y, double size, Random random) {
        super(random);
        double half = size / 2;
        xs = new double[]{x - half, x + half, x - half + size * random.nextDouble()};
        ys = new double[]{y - half, y - half + half * random.nextDouble(), y + half};
    }

    /** Рисует треугольник. */
    @Override
    protected void drawShape(Graphics2D g, DrawingPanel panel) {
        drawPolyline(g, panel, xs, ys, true);
    }
}
