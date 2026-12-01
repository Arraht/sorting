package program.action.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import program.action.AppContext;
import program.service.CarFileGenerator;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FillActionEdgeCasesTest {

    @TempDir
    Path tempDir;

    private AppContext context;
    private FillAction fillAction;

    @BeforeEach
    void setUp() {
        context = new AppContext(new CarFileGenerator(), tempDir.resolve("work.json"));
        fillAction = new FillAction();
    }

    @Test
    void testValidationErrorsInFill() {
        // Только флаг без режима
        assertTrue(fillAction.execute(new String[]{"--force"}, context).contains("укажите режим"));

        // Неизвестный режим
        assertTrue(fillAction.execute(new String[]{"unknown"}, context).contains("неизвестный режим"));

        // random без числа
        assertTrue(fillAction.execute(new String[]{"random"}, context).contains("укажите количество"));

        // random с нечисловым аргументом (NumberFormatException)
        assertTrue(fillAction.execute(new String[]{"random", "abc"}, context).contains("целым числом"));

        // car без модели
        assertTrue(fillAction.execute(new String[]{"car", "BMW"}, context).contains("укажите марку и модель"));
    }

    @Test
    void testForceFlagAndDeclineOverwrite() {
        // Создаём первый файл
        fillAction.execute(new String[]{"car", "BMW", "X5"}, context);

        // Перезаписываем с --force без подтверждения
        String forceRes = fillAction.execute(new String[]{"all", "--force"}, context);
        assertTrue(forceRes.contains("Успешно: рабочий файл заполнен всеми машинами"));

        // Попытка перезаписать без --force -> отказ ("нет")
        String prompt = fillAction.execute(new String[]{"car", "Audi", "A4"}, context);
        assertTrue(prompt.contains("Перезаписать?"));

        String cancelRes = fillAction.execute(new String[]{"нет"}, context);
        assertEquals("Операция отменена.", cancelRes);
        assertNull(context.getActiveAction());
    }

    @Test
    void testSecondStepEmptyArgsCancelsOperation() {
        fillAction.execute(new String[]{}, context); // переход в WAITING_FOR_PARAMS
        String res = fillAction.execute(new String[]{}, context); // пустой ввод на 2 шаге
        assertTrue(res.contains("параметры не введены"));
    }
}