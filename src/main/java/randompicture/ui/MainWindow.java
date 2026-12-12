package randompicture.ui;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import randompicture.figures.FigureGenerator;
import randompicture.settings.Settings;
import randompicture.settings.SettingsException;
import randompicture.settings.SettingsReader;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.nio.file.Path;

/** Главное окно: панель с рисунком и кнопки «Считать настройки» и «Сгенерировать». */
public class MainWindow extends JFrame {

    private static final Logger LOG = LogManager.getLogger(MainWindow.class);
    private static final Path SETTINGS_FILE = Path.of("settings.txt");

    private final SettingsReader reader = new SettingsReader();
    private final FigureGenerator generator = new FigureGenerator();
    private final DrawingPanel drawingPanel = new DrawingPanel();
    private Settings settings = Settings.defaults();

    /** Создаёт окно и размещает на нём панель рисунка и кнопки. */
    public MainWindow() {
        super("Генератор случайного рисунка");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        add(drawingPanel, BorderLayout.CENTER);
        add(createButtons(), BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    /** Показывает окно и строит первый рисунок; при ошибке в файле берёт настройки по умолчанию. */
    public void start() {
        setVisible(true);
        if (!loadSettings("Будут использованы настройки по умолчанию.")) {
            LOG.warn("Используются настройки по умолчанию");
            generate();
        }
    }

    /** Создаёт панель с двумя кнопками. */
    private JPanel createButtons() {
        JButton readButton = new JButton("Считать настройки");
        readButton.addActionListener(e -> loadSettings("Оставлен предыдущий рисунок."));
        JButton generateButton = new JButton("Сгенерировать");
        generateButton.addActionListener(e -> generate());
        JPanel buttons = new JPanel();
        buttons.add(readButton);
        buttons.add(generateButton);
        return buttons;
    }

    /** Перечитывает settings.txt и перерисовывает рисунок; возвращает false, если файл содержит ошибку. */
    private boolean loadSettings(String errorNote) {
        try {
            settings = reader.read(SETTINGS_FILE);
            LOG.info("Настройки прочитаны из {}: {}", SETTINGS_FILE.toAbsolutePath(), settings);
            generate();
            return true;
        } catch (SettingsException e) {
            LOG.error("Ошибка в настройках: {}", e.getMessage());
            JOptionPane.showMessageDialog(this, e.getMessage() + "\n" + errorNote,
                    "Ошибка в настройках", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** Создаёт новый случайный рисунок с текущими настройками. */
    private void generate() {
        drawingPanel.showPicture(settings, generator.generate(settings));
    }
}
