package randompicture.settings;

/** Ошибка чтения или проверки файла настроек. */
public class SettingsException extends Exception {

    /** Создаёт исключение с понятным пользователю сообщением. */
    public SettingsException(String message) {
        super(message);
    }
}
