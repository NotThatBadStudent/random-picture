package randompicture.ui;

import randompicture.figures.Figure;
import randompicture.settings.Settings;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.DecimalFormat;
import java.util.List;

/** Панель, на которой рисуются область координат, сетка с подписями и фигуры. */
public class DrawingPanel extends JPanel {

    private static final int MARGIN = 45;
    private static final int MIN_LABEL_GAP = 35;
    private static final double EPS = 1e-9;
    private static final Color GRID_COLOR = new Color(220, 220, 220);
    private static final Color AXIS_COLOR = Color.GRAY;
    private static final BasicStroke FIGURE_STROKE = new BasicStroke(2f);
    private static final DecimalFormat LABEL_FORMAT = new DecimalFormat("0.##");

    private Settings settings = Settings.defaults();
    private List<Figure> figures = List.of();
    private double scale;
    private double offsetX;
    private double offsetY;

    /** Создаёт пустую панель с белым фоном. */
    public DrawingPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 600));
    }

    /** Запоминает настройки и фигуры нового рисунка и перерисовывает панель. */
    public void showPicture(Settings settings, List<Figure> figures) {
        this.settings = settings;
        this.figures = figures;
        repaint();
    }

    /** Рисует сетку, фигуры и рамку области координат. */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        updateScale();
        if (settings.gridEnabled()) {
            drawGrid(g2);
        }
        drawFigures(g2);
        drawBorder(g2);
    }

    /** Переводит координату x области в пиксели панели. */
    public int toScreenX(double x) {
        return (int) Math.round(offsetX + (x - settings.xMin()) * scale);
    }

    /** Переводит координату y области в пиксели панели (ось y направлена вверх). */
    public int toScreenY(double y) {
        return (int) Math.round(getHeight() - offsetY - (y - settings.yMin()) * scale);
    }

    /** Переводит длину из единиц области в пиксели. */
    public int toScreenLength(double length) {
        return (int) Math.round(length * scale);
    }

    /** Вычисляет единый масштаб по осям, чтобы область целиком помещалась на панели. */
    private void updateScale() {
        double scaleX = (getWidth() - 2.0 * MARGIN) / settings.width();
        double scaleY = (getHeight() - 2.0 * MARGIN) / settings.height();
        scale = Math.min(scaleX, scaleY);
        offsetX = (getWidth() - settings.width() * scale) / 2;
        offsetY = (getHeight() - settings.height() * scale) / 2;
    }

    /** Рисует линии сетки с шагом gridStep и подписи значений. */
    private void drawGrid(Graphics2D g) {
        double step = settings.gridStep();
        int labelEvery = Math.max(1, (int) Math.ceil(MIN_LABEL_GAP / (step * scale)));
        double firstX = Math.ceil(settings.xMin() / step - EPS) * step;
        for (int i = 0; firstX + i * step <= settings.xMax() + EPS * step; i++) {
            drawVerticalLine(g, firstX + i * step, i % labelEvery == 0);
        }
        double firstY = Math.ceil(settings.yMin() / step - EPS) * step;
        for (int i = 0; firstY + i * step <= settings.yMax() + EPS * step; i++) {
            drawHorizontalLine(g, firstY + i * step, i % labelEvery == 0);
        }
    }

    /** Рисует вертикальную линию сетки и подпись под областью. */
    private void drawVerticalLine(Graphics2D g, double x, boolean withLabel) {
        int screenX = toScreenX(x);
        int bottom = toScreenY(settings.yMin());
        g.setColor(isZero(x) ? AXIS_COLOR : GRID_COLOR);
        g.drawLine(screenX, toScreenY(settings.yMax()), screenX, bottom);
        if (withLabel) {
            String text = formatLabel(x);
            g.setColor(Color.DARK_GRAY);
            g.drawString(text, screenX - g.getFontMetrics().stringWidth(text) / 2, bottom + 16);
        }
    }

    /** Рисует горизонтальную линию сетки и подпись слева от области. */
    private void drawHorizontalLine(Graphics2D g, double y, boolean withLabel) {
        int screenY = toScreenY(y);
        int left = toScreenX(settings.xMin());
        g.setColor(isZero(y) ? AXIS_COLOR : GRID_COLOR);
        g.drawLine(left, screenY, toScreenX(settings.xMax()), screenY);
        if (withLabel) {
            String text = formatLabel(y);
            g.setColor(Color.DARK_GRAY);
            g.drawString(text, left - g.getFontMetrics().stringWidth(text) - 6, screenY + 5);
        }
    }

    /** Рисует фигуры, обрезая всё, что выходит за область координат. */
    private void drawFigures(Graphics2D g) {
        Graphics2D figuresGraphics = (Graphics2D) g.create();
        figuresGraphics.clipRect(toScreenX(settings.xMin()), toScreenY(settings.yMax()),
                toScreenLength(settings.width()), toScreenLength(settings.height()));
        figuresGraphics.setStroke(FIGURE_STROKE);
        figures.forEach(figure -> figure.draw(figuresGraphics, this));
        figuresGraphics.dispose();
    }

    /** Рисует рамку области координат. */
    private void drawBorder(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.drawRect(toScreenX(settings.xMin()), toScreenY(settings.yMax()),
                toScreenLength(settings.width()), toScreenLength(settings.height()));
    }

    /** Проверяет, совпадает ли значение линии сетки с нулём (ось координат). */
    private boolean isZero(double value) {
        return Math.abs(value) < settings.gridStep() * EPS;
    }

    /** Форматирует подпись линии сетки без лишних нулей. */
    private String formatLabel(double value) {
        return LABEL_FORMAT.format(isZero(value) ? 0 : value);
    }
}
