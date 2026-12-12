package randompicture.settings;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Читает настройки из файла settings.txt и проверяет их значения. */
public class SettingsReader {

    private static final int MAX_FIGURES = 5000;
    private static final int MAX_GRID_LINES = 100;
    private static final int MAX_COORDINATE = 1_000_000;

    /** Читает файл настроек и возвращает проверенные параметры рисунка. */
    public Settings read(Path path) throws SettingsException {
        Map<String, String> values = readValues(path);
        Settings settings = new Settings(
                readCount(values, "lines"), readCount(values, "circles"), readCount(values, "rectangles"),
                readCount(values, "triangles"), readCount(values, "parabolas"), readCount(values, "trapezoids"),
                readDouble(values, "xMin"), readDouble(values, "xMax"),
                readDouble(values, "yMin"), readDouble(values, "yMax"),
                readInt(values, "density"), readBoolean(values, "grid"), readDouble(values, "gridStep"));
        validate(settings);
        return settings;
    }

    /** Разбирает строки вида «ключ=значение», пропуская пустые строки и комментарии. */
    private Map<String, String> readValues(Path path) throws SettingsException {
        if (!Files.exists(path)) {
            throw new SettingsException("Файл настроек не найден: " + path.toAbsolutePath());
        }
        try (Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)) {
            return lines.map(String::strip)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#") && line.contains("="))
                    .map(line -> line.split("=", 2))
                    .collect(Collectors.toMap(pair -> pair[0].strip(), pair -> pair[1].strip(), (old, last) -> last));
        } catch (IOException | UncheckedIOException e) {
            throw new SettingsException("Не удалось прочитать файл настроек: " + e.getMessage());
        }
    }

    /** Возвращает текст значения параметра или сообщает, что параметр не задан. */
    private String require(Map<String, String> values, String key) throws SettingsException {
        String value = values.get(key);
        if (value == null || value.isEmpty()) {
            throw new SettingsException("В файле настроек не задан параметр " + key);
        }
        return value;
    }

    /** Читает целое число. */
    private int readInt(Map<String, String> values, String key) throws SettingsException {
        String text = require(values, key);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new SettingsException("Параметр " + key + " должен быть целым числом, а указано: " + text);
        }
    }

    /** Читает количество фигур, которое не может быть отрицательным. */
    private int readCount(Map<String, String> values, String key) throws SettingsException {
        int count = readInt(values, key);
        if (count < 0) {
            throw new SettingsException("Количество фигур не может быть отрицательным: " + key + "=" + count);
        }
        return count;
    }

    /** Читает конечное число с дробной частью через точку. */
    private double readDouble(Map<String, String> values, String key) throws SettingsException {
        String text = require(values, key);
        double value;
        try {
            value = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            value = Double.NaN;
        }
        if (!Double.isFinite(value)) {
            throw new SettingsException("Параметр " + key + " должен быть числом (дробная часть через точку), а указано: " + text);
        }
        return value;
    }

    /** Читает логическое значение true или false. */
    private boolean readBoolean(Map<String, String> values, String key) throws SettingsException {
        String text = require(values, key);
        if (!text.equalsIgnoreCase("true") && !text.equalsIgnoreCase("false")) {
            throw new SettingsException("Параметр " + key + " должен быть true или false, а указано: " + text);
        }
        return Boolean.parseBoolean(text);
    }

    /** Проверяет согласованность значений между собой. */
    private void validate(Settings s) throws SettingsException {
        if (s.xMin() >= s.xMax() || s.yMin() >= s.yMax()) {
            throw new SettingsException("Область координат задана неверно: должно быть xMin < xMax и yMin < yMax");
        }
        if (Math.max(Math.abs(s.xMin()), Math.abs(s.xMax())) > MAX_COORDINATE
                || Math.max(Math.abs(s.yMin()), Math.abs(s.yMax())) > MAX_COORDINATE) {
            throw new SettingsException("Координаты области должны быть по модулю не больше " + MAX_COORDINATE);
        }
        if (s.density() < 1 || s.density() > 10) {
            throw new SettingsException("Кучность должна быть от 1 до 10, а указано: " + s.density());
        }
        if (s.gridStep() <= 0) {
            throw new SettingsException("Шаг сетки должен быть больше 0, а указано: " + s.gridStep());
        }
        if (Math.max(s.width(), s.height()) / s.gridStep() > MAX_GRID_LINES) {
            throw new SettingsException("Шаг сетки слишком мал: линий получится больше " + MAX_GRID_LINES);
        }
        if (s.totalFigures() > MAX_FIGURES) {
            throw new SettingsException("Слишком много фигур: " + s.totalFigures() + ", допустимо не более " + MAX_FIGURES);
        }
    }
}
