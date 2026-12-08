package program;

import program.action.Action;
import program.action.ActionFactory;
import program.action.AppContext;
import program.logger.Logger;
import program.service.CarFileGenerator;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;

/**
 * Обработчик консольных команд пользователя.
 * Отвечает за маршрутизацию ввода в соответствующие Action и обработку подтверждений.
 */
public class CommandProcessor {
    private final ActionFactory actionFactory = new ActionFactory();
    private final AppContext context;
    private final Logger logger;

    public CommandProcessor(CarFileGenerator carFileGenerator, Path workFile, Logger logger) {
        this.context = new AppContext(carFileGenerator, workFile);
        this.logger = logger;
    }

    public String process(String command) {
        String trimmed = command.trim();
        if (trimmed.isEmpty()) {
            return "";
        }

        String[] rawParts = trimmed.split("\\s+");
        String mainCommand = rawParts[0].toLowerCase();

        try {
            // 1. Команды-прерыватели (exit, cancel) срабатывают всегда
            if (actionFactory.isInterruptCommand(mainCommand)) {
                Optional<Action> interruptAction = actionFactory.getAction(mainCommand);
                if (interruptAction.isPresent()) {
                    logger.info("Interrupt command: '" + mainCommand + "'");
                    String[] args = Arrays.copyOfRange(rawParts, 1, rawParts.length);
                    return interruptAction.get().execute(args, context);
                }
            }

            // 2. Если есть активная многошаговая команда — передаём ей весь ввод пользователя
            if (context.getActiveAction() != null) {
                String activeName = context.getActiveAction().getClass().getSimpleName();
                logger.info("Step input for [" + activeName + "]: " + Arrays.toString(rawParts));
                return context.getActiveAction().execute(rawParts, context);
            }

            // 3. Обычный вызов новой команды
            Optional<Action> action = actionFactory.getAction(mainCommand);
            if (action.isPresent()) {
                String[] args = Arrays.copyOfRange(rawParts, 1, rawParts.length);
                String actionName = action.get().getClass().getSimpleName();
                logger.info("Executing [" + actionName + "] with args: " + Arrays.toString(args));
                return action.get().execute(args, context);
            }

            logger.warn("Unknown command: '" + mainCommand + "'");
            return "Неизвестная команда. Введите 'help' для просмотра списка команд.";

        } catch (Exception e) {
            logger.error("Error executing command: '" + trimmed + "'", e);
            return "Ошибка при выполнении команды: " + e.getMessage();
        }
    }
}