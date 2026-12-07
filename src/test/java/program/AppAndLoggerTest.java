package program;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import program.logger.*;
import program.service.CarFileGenerator;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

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
    void testAppLifecycleAndCommandExecution() {
        String simulatedUserInput = String.join("\n",
                "",          // пустой ввод (проверка ветки !response.isEmpty())
                "help",      // обычная команда
                "exit"       // выход из цикла
        ) + "\n";

        System.setIn(new ByteArrayInputStream(simulatedUserInput.getBytes(StandardCharsets.UTF_8)));

        Logger logger = new FileLogger();
        CommandProcessor processor = new CommandProcessor(new CarFileGenerator(), tempDir.resolve("cars.json"));
        App app = new App(processor, logger);

        app.start();
        app.close();

        String consoleOutput = outContent.toString(StandardCharsets.UTF_8);
        assertTrue(consoleOutput.contains("The application is running"));
        assertTrue(consoleOutput.contains("Доступные команды:"));
        assertTrue(consoleOutput.contains("terminating the application"));
        assertTrue(consoleOutput.contains("scanner is closed"));
    }

    @Test
    void testLoggerOutputsInfoAndError() {
        Logger logger = new FileLogger();
        logger.info("Test info message");
        logger.error("Test error without exception", null);
        logger.error("Test error with exception", new RuntimeException("Boom"));

        String output = outContent.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("[INFO] Test info message"));
        assertTrue(output.contains("[ERROR] Test error without exception"));
        assertTrue(output.contains("[ERROR] Test error with exception"));
    }
}