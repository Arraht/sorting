package program.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import program.dto.BrandCarsDto;
import program.dto.CarDto;
import program.parser.CarJsonParser;
import program.parser.WorkFileParser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParserAndGeneratorTest {

    @TempDir
    Path tempDir;

    private CarFileGenerator generator;
    private Path workFile;

    @BeforeEach
    void setUp() {
        generator = new CarFileGenerator();
        workFile = tempDir.resolve("test_cars.json");
    }

    @Test
    void testCarJsonParserReadsCatalog() {
        List<BrandCarsDto> catalog = CarJsonParser.parseFromResources("cars.json");
        assertFalse(catalog.isEmpty());
        assertFalse(catalog.get(0).getModels().isEmpty());

        assertThrows(IllegalArgumentException.class,
                () -> CarJsonParser.parseFromResources("non_existent_file.json"));
    }

    @Test
    void testWorkFileParserReturnsEmptyListWhenFileMissing() {
        List<CarDto> result = WorkFileParser.parseWorkFile(tempDir.resolve("missing.json"));
        assertTrue(result.isEmpty());
    }

    @Test
    void testFillAllAndRandomSubset() {
        generator.fillAllFromCatalog(workFile, false);
        assertTrue(Files.exists(workFile));
        List<CarDto> allCars = WorkFileParser.parseWorkFile(workFile);
        assertTrue(allCars.size() > 1);

        // Проверка случайной выборки
        generator.fillRandomSubset(workFile, 2, false);
        List<CarDto> subset = WorkFileParser.parseWorkFile(workFile);
        assertEquals(2, subset.size());

        // Проверка невалидного count
        assertThrows(IllegalArgumentException.class, () -> generator.fillRandomSubset(workFile, 0, false));
        assertThrows(IllegalArgumentException.class, () -> generator.fillRandomSubset(workFile, allCars.size(), false));
    }

    @Test
    void testFillSpecificCarAndAppendMode() {
        generator.fillWithSpecificCar(workFile, "BMW", "M5", false);
        generator.fillWithSpecificCar(workFile, "Audi", "RS6", true); // --append

        List<CarDto> cars = WorkFileParser.parseWorkFile(workFile);
        assertEquals(2, cars.size());
        assertEquals("BMW", cars.get(0).getBrand());
        assertEquals("M5", cars.get(0).getModel());
        assertEquals("Audi", cars.get(1).getBrand());
        assertEquals("RS6", cars.get(1).getModel());
    }
}