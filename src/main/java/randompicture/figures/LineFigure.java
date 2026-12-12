package randompicture.figures;

import randompicture.ui.DrawingPanel;

import java.awt.Graphics2D;
import java.util.Random;

/** Отрезок длиной size со случайным углом наклона. */
public class LineFigure extends Figure {

    private final double[] xs;
    private final double[] ys;

    /** Создаёт отрезок с серединой в точке (x, y). */
    public LineFigure(double x, double y, double size, Random random) {
        super(random);
        double angle = random.nextDouble() * Math.PI;
        double dx = size / 2 * Math.cos(angle);
        double dy = size / 2 * Math.sin(angle);
        xs = new double[]{x - dx, x + dx};
        ys = new double[]{y - dy, y + dy};
    }

    /** Рисует отрезок. */
    @Override
    protected void drawShape(Graphics2D g, DrawingPanel panel) {
        drawPolyline(g, panel, xs, ys, false);
    }
}
