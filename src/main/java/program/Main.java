package program;

import program.logger.Logger;
import program.logger.FileLogger;
import program.service.CarFileGenerator;

import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        // Инициализируем файловый логгер через интерфейс
        Logger logger = new FileLogger("logs/app.log", Logger.Level.DEBUG);
        App app = null;

        try {
            logger.debug("Application is starting...");

            Path workFile = Path.of("data/user_cars.json");
            CarFileGenerator carFileGenerator = new CarFileGenerator();

            CommandProcessor commandProcessor = new CommandProcessor(carFileGenerator, workFile, logger);
            app = new App(commandProcessor, logger);

            app.start();

        } catch (Exception e) {
            logger.error("Fatal error: application has crashed.", e);
            System.err.println("Fatal error: application has crashed. Check logs/app.log for details.");
        } finally {
            if (app != null) {
                app.close();
            }
            logger.info("Application has finished.");
        }
    }
}