package randompicture.settings;

import java.util.stream.LongStream;

/** Параметры рисунка: количество фигур, область координат, кучность и сетка. */
public record Settings(int lines, int circles, int rectangles, int triangles, int parabolas, int trapezoids,
                       double xMin, double xMax, double yMin, double yMax,
                       int density, boolean gridEnabled, double gridStep) {

    /** Возвращает настройки по умолчанию, которые используются при ошибке первого чтения файла. */
    public static Settings defaults() {
        return new Settings(3, 3, 3, 3, 2, 2, -10, 10, -10, 10, 5, true, 2);
    }

    /** Возвращает общее количество фигур всех видов. */
    public long totalFigures() {
        return LongStream.of(lines, circles, rectangles, triangles, parabolas, trapezoids).sum();
    }

    /** Возвращает ширину области координат. */
    public double width() {
        return xMax - xMin;
    }

    /** Возвращает высоту области координат. */
    public double height() {
        return yMax - yMin;
    }
}
