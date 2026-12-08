package program.logger;

public interface Logger {
    enum Level {
        DEBUG, INFO, WARN, ERROR
    }

    void info(String message);
    void warn(String message);
    void debug(String message);
    void error(String message, Throwable e);

    // Удобный перегруженный метод, если исключения нет
    default void error(String message) {
        error(message, null);
    }
}