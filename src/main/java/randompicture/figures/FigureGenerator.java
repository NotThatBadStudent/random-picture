package randompicture.figures;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import randompicture.settings.Settings;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Создаёт список случайных фигур по настройкам с учётом кучности. */
public class FigureGenerator {

    private static final Logger LOG = LogManager.getLogger(FigureGenerator.class);
    private static final double MIN_SIZE = 0.04;
    private static final double MAX_SIZE = 0.12;

    private final Random random = new Random();
    private double centerX;
    private double centerY;

    /** Конструктор фигуры по точке привязки, размеру и генератору случайных чисел. */
    private interface FigureMaker {

        /** Создаёт фигуру в точке (x, y) размером size. */
        Figure make(double x, double y, double size, Random random);
    }

    /** Генерирует новый случайный рисунок: выбирает центр скопления и создаёт все фигуры. */
    public List<Figure> generate(Settings settings) {
        centerX = randomBetween(settings.xMin(), settings.xMax());
        centerY = randomBetween(settings.yMin(), settings.yMax());
        List<Figure> figures = new ArrayList<>();
        addFigures(figures, settings, settings.lines(), LineFigure::new);
        addFigures(figures, settings, settings.circles(), CircleFigure::new);
        addFigures(figures, settings, settings.rectangles(), RectangleFigure::new);
        addFigures(figures, settings, settings.triangles(), TriangleFigure::new);
        addFigures(figures, settings, settings.parabolas(), ParabolaFigure::new);
        addFigures(figures, settings, settings.trapezoids(), TrapezoidFigure::new);
        logStatistics(figures);
        return figures;
    }

    /** Добавляет в список count фигур одного вида. */
    private void addFigures(List<Figure> figures, Settings settings, int count, FigureMaker maker) {
        for (int i = 0; i < count; i++) {
            double x = clustered(settings.xMin(), settings.xMax(), centerX, settings.density());
            double y = clustered(settings.yMin(), settings.yMax(), centerY, settings.density());
            figures.add(maker.make(x, y, nextSize(settings), random));
        }
    }

    /** Возвращает случайную координату, притянутую к центру тем сильнее, чем больше кучность. */
    private double clustered(double min, double max, double center, int density) {
        double uniform = randomBetween(min, max);
        return center + (uniform - center) * (11 - density) / 10.0;
    }

    /** Возвращает случайный размер фигуры относительно меньшей стороны области. */
    private double nextSize(Settings settings) {
        double side = Math.min(settings.width(), settings.height());
        return side * randomBetween(MIN_SIZE, MAX_SIZE);
    }

    /** Возвращает случайное число из диапазона [min, max). */
    private double randomBetween(double min, double max) {
        return min + (max - min) * random.nextDouble();
    }

    /** Записывает в лог, сколько фигур каждого вида создано. */
    private void logStatistics(List<Figure> figures) {
        Map<String, Long> byType = figures.stream()
                .collect(Collectors.groupingBy(f -> f.getClass().getSimpleName(), TreeMap::new, Collectors.counting()));
        LOG.info("Сгенерировано фигур: {}, по видам: {}", figures.size(), byType);
    }
}
