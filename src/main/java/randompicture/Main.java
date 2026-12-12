package randompicture;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import randompicture.ui.MainWindow;

import javax.swing.SwingUtilities;

/** Точка входа в приложение генерации случайного рисунка. */
public class Main {

    private static final Logger LOG = LogManager.getLogger(Main.class);

    /** Запускает приложение и открывает главное окно. */
    public static void main(String[] args) {
        LOG.info("Запуск приложения");
        Thread.setDefaultUncaughtExceptionHandler((thread, e) -> LOG.error("Непредвиденная ошибка", e));
        SwingUtilities.invokeLater(() -> new MainWindow().start());
    }
}
