package program;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import program.logger.FileLogger;
import program.logger.Logger;
import program.logger.Logger.Level;
import program.service.CarFileGenerator;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppAndLoggerTest {

    @TempDir
    Path tempDir;

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    @BeforeEach
    void setUpStreams() {
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreStreams() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    @Test
    void testAppLifecycleAndCommandExecution() throws IOException {
        String simulatedUserInput = String.join("\n",
                "",          // пустой ввод (проверка ветки !response.isEmpty())
                "help",      // обычная команда
                "exit"       // выход из цикла
        ) + "\n";

        System.setIn(new ByteArrayInputStream(simulatedUserInput.getBytes(StandardCharsets.UTF_8)));

        Path appLogPath = tempDir.resolve("app.log");
        Logger logger = new FileLogger(appLogPath.toString(), Level.INFO);
        CommandProcessor processor = new CommandProcessor(new CarFileGenerator(), tempDir.resolve("cars.json"), logger);
        App app = new App(processor, logger);

        app.start();
        app.close();

        String consoleOutput = outContent.toString(StandardCharsets.UTF_8);
        String logOutput = Files.readString(appLogPath, StandardCharsets.UTF_8);

        assertTrue(consoleOutput.contains("Доступные команды:"));

        assertTrue(logOutput.contains("The application is running"));
        assertTrue(logOutput.contains("terminating the application"));
        assertTrue(logOutput.contains("scanner is closed"));
    }

    @Test
    void testLoggerOutputsInfoAndError() throws IOException {
        Path testLogPath = tempDir.resolve("test.log");
        Logger logger = new FileLogger(testLogPath.toString(), Level.INFO);

        logger.debug("Debug message should be filtered");
        logger.info("Test info message");
        logger.error("Test error without exception");
        logger.error("Test error with exception", new RuntimeException("Boom"));

        String output = Files.readString(testLogPath, StandardCharsets.UTF_8);

        assertFalse(output.contains("Debug message should be filtered"));
        assertTrue(output.contains("[INFO] Test info message"));
        assertTrue(output.contains("[ERROR] Test error without exception"));
        assertTrue(output.contains("[ERROR] Test error with exception"));
        assertTrue(output.contains("RuntimeException: Boom"));
    }
}