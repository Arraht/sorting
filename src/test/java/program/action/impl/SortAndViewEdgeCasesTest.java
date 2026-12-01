package program.action.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import program.action.AppContext;
import program.service.CarFileGenerator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SortAndViewEdgeCasesTest {

    @TempDir
    Path tempDir;

    private AppContext context;
    private Path workFile;

    @BeforeEach
    void setUp() {
        workFile = tempDir.resolve("cars.json");
        context = new AppContext(new CarFileGenerator(), workFile);
    }

    @Test
    void testViewWhenFileNotExistsAndWhenFileIsEmptyJson() throws IOException {
        ViewAction viewAction = new ViewAction();

        // Файла нет
        assertTrue(viewAction.execute(new String[]{}, context).contains("ещё не создан"));

        // Файл есть, но пустой массив []
        Files.writeString(workFile, "[]");
        assertTrue(viewAction.execute(new String[]{}, context).contains("пуст"));
    }

    @Test
    void testSortRussianAlgorithmNamesAndInvalidFields() {
        // Заполняем 2 машинами
        context.getCarFileGenerator().fillWithSpecificCar(workFile, "Volvo", "XC90", false);
        context.getCarFileGenerator().fillWithSpecificCar(workFile, "Mazda", "6", true);

        SortAction sortAction = new SortAction();

        // Русские названия алгоритмов
        assertTrue(sortAction.execute(new String[]{"пузырьком", "brand"}, context).contains("BubbleSort"));
        assertTrue(sortAction.execute(new String[]{"выбором", "model"}, context).contains("SelectionSort"));
        assertTrue(sortAction.execute(new String[]{"вставками", "year"}, context).contains("InsertionSort"));

        // Невалидное количество полей (0 или > 3)
        assertTrue(sortAction.execute(new String[]{"bubble"}, context).contains("от 1 до 3 полей"));
        assertTrue(sortAction.execute(new String[]{"brand", "model", "power", "year"}, context).contains("от 1 до 3 полей"));

        // Несуществующее поле (перехват IllegalArgumentException из CarComparatorBuilder)
        assertTrue(sortAction.execute(new String[]{"price"}, context).contains("Ошибка: Неизвестное поле"));
    }
}