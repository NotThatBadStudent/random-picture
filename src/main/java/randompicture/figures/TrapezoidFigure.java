package randompicture.figures;

import randompicture.ui.DrawingPanel;

import java.awt.Graphics2D;
import java.util.Random;

/** Равнобедренная трапеция с нижним основанием size. */
public class TrapezoidFigure extends Figure {

    private final double[] xs;
    private final double[] ys;

    /** Создаёт трапецию с центром в точке (x, y). */
    public TrapezoidFigure(double x, double y, double size, Random random) {
        super(random);
        double bottomHalf = size / 2;
        double topHalf = bottomHalf * (0.3 + 0.5 * random.nextDouble());
        double halfHeight = size * (0.2 + 0.2 * random.nextDouble());
        xs = new double[]{x - bottomHalf, x + bottomHalf, x + topHalf, x - topHalf};
        ys = new double[]{y - halfHeight, y - halfHeight, y + halfHeight, y + halfHeight};
    }

    /** Рисует трапецию. */
    @Override
    protected void drawShape(Graphics2D g, DrawingPanel panel) {
        drawPolyline(g, panel, xs, ys, true);
    }
}
