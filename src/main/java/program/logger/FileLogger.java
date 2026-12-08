package program.logger;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileLogger implements Logger {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final Path logFilePath;
    private final Level minLevel;

    public FileLogger() {
        this("logs/app.log", Level.INFO);
    }

    public FileLogger(String filePath, Level minLevel) {
        this.logFilePath = Paths.get(filePath);
        this.minLevel = minLevel;
        initLogDirectory();
    }

    private void initLogDirectory() {
        try {
            if (logFilePath.getParent() != null) {
                Files.createDirectories(logFilePath.getParent());
            }
        } catch (IOException e) {
            System.err.println("Не удалось создать директорию для логов: " + e.getMessage());
        }
    }

    @Override
    public void info(String message) {
        log(Level.INFO, message, null);
    }

    @Override
    public void warn(String message) {
        log(Level.WARN, message, null);
    }

    @Override
    public void debug(String message) {
        log(Level.DEBUG, message, null);
    }

    @Override
    public void error(String message, Throwable e) {
        log(Level.ERROR, message, e);
    }

    private synchronized void log(Level level, String message, Throwable e) {
        if (level.ordinal() < minLevel.ordinal()) {
            return; // Фильтрация по уровню (например, не пишем DEBUG в продакшене)
        }

        String timestamp = LocalDateTime.now().format(FORMATTER);
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(timestamp).append("] ")
                .append("[").append(level).append("] ")
                .append(message)
                .append(System.lineSeparator());

        if (e != null) {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            sb.append(sw).append(System.lineSeparator());
        }

        try {
            Files.writeString(
                    logFilePath,
                    sb.toString(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException ioEx) {
            System.err.println("Ошибка записи в файл лога: " + ioEx.getMessage());
        }
    }
}