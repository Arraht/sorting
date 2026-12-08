package program;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import program.logger.FileLogger;
import program.service.CarFileGenerator;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandProcessorTest {

    @TempDir
    Path tempDir;

    private CommandProcessor processor;

    @BeforeEach
    void setUp() {
        Path initialWorkFile = tempDir.resolve("user_cars.json");
        processor = new CommandProcessor(new CarFileGenerator(), initialWorkFile, new FileLogger());
    }

    @Test
    void testEmptyAndUnknownCommands() {
        assertEquals("", processor.process("   "));
        assertTrue(processor.process("unknown_cmd").contains("Неизвестная команда"));
    }

    @Test
    void testHelpAndExitCommands() {
        String helpOutput = processor.process("help");
        assertTrue(helpOutput.contains("Доступные команды:"));
        assertTrue(helpOutput.contains("fill"));
        assertTrue(helpOutput.contains("sort"));

        assertEquals("EXIT", processor.process("exit"));
    }

    @Test
    void testFileSwitchingAndPathTraversalValidation() {
        String current = processor.process("file");
        assertTrue(current.contains("user_cars.json"));

        // Защита от перехода по директориям
        String error = processor.process("file ../secret");
        assertTrue(error.contains("Ошибка:"));

        // Успешное переключение с автодобавлением .json
        String switched = processor.process("file garage_bmw");
        assertTrue(switched.contains("garage_bmw.json"));
    }

    @Test
    void testMultiStepFillAndOverwriteConfirmation() {
        // 1. Запуск fill без параметров -> переход в пошаговый режим
        String step1 = processor.process("fill");
        assertTrue(step1.contains("Укажите режим заполнения"));

        // 2. Ввод параметров
        String step2 = processor.process("car Tesla Model S");
        assertTrue(step2.contains("Успешно"));

        // 3. Попытка перезаписать существующий файл без --force -> запрос подтверждения
        String confirmPrompt = processor.process("fill car Ford Mustang");
        assertTrue(confirmPrompt.contains("Перезаписать? (y/n)"));

        // 4. Некорректный ответ на подтверждение
        String invalidAnswer = processor.process("maybe");
        assertTrue(invalidAnswer.contains("Пожалуйста, введите 'y'"));

        // 5. Подтверждение перезаписи
        String confirmed = processor.process("y");
        assertTrue(confirmed.contains("перезаписан"));

        // 6. Проверка через view
        String viewOutput = processor.process("view");
        assertTrue(viewOutput.contains("Ford Mustang"));
        assertFalse(viewOutput.contains("Tesla"));
    }

    @Test
    void testCancelInterruptsMultiStepAction() {
        assertEquals("Нет активной операции для отмены.", processor.process("cancel"));

        processor.process("fill"); // активируем пошаговый ввод
        assertEquals("Операция отменена.", processor.process("cancel"));

        // После cancel следующая команда воспринимается как обычная, а не аргументы fill
        assertTrue(processor.process("unknown").contains("Неизвестная команда"));
    }

    @Test
    void testSortCommandFlow() {
        // Ошибка при отсутствии файла
        assertTrue(processor.process("sort brand").contains("рабочий файл не найден"));

        // Создаём 1 машину -> ошибка (нужно > 1)
        processor.process("fill car BMW X5");
        assertTrue(processor.process("sort brand").contains("больше одной машины"));

        // Добавляем вторую машину
        processor.process("fill car Audi A4 --append");

        // Пошаговый запуск sort без аргументов
        String prompt = processor.process("sort");
        assertTrue(prompt.contains("Введите поля для сортировки"));

        String sorted = processor.process("insertion brand");
        assertTrue(sorted.contains("Успешно: файл отсортирован"));

        String view = processor.process("view");
        assertTrue(view.indexOf("Audi") < view.indexOf("BMW"));
    }
}