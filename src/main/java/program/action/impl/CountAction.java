
package program.action.impl;

import program.action.Action;
import program.action.AppContext;
import program.dto.CarDto;
import program.parser.WorkFileParser;
import program.util.CustomArrayList;

import java.util.List;

public class CountAction implements Action {

    @Override
    public String execute(String[] args, AppContext context) {

        if (args.length == 0) {
            return "Использование: count <Марка машины> <количество_потоков>";
        }

        if (args.length < 2) {
            return "Укажите марку автомобиля и количество потоков.";
        }

        String brand = args[0];

        int threadCount;

        try {
            threadCount = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            return "Количество потоков должно быть числом.";
        }

        if (threadCount <= 0) {
            return "Количество потоков должно быть больше 0.";
        }

        List<CarDto> cars =
                WorkFileParser.parseWorkFile(context.getWorkFile());

        CustomArrayList<String> brands = new CustomArrayList<>();

         for (CarDto car : cars) {
            brands.add(car.getBrand());
        }

        // Однопоточный подсчет
        int singleResult = brands.countOccurrences(brand);
        System.out.println();

        // Многопоточный подсчёт
        int parallelResult =
                brands.countOccurrencesParallel(brand, threadCount);

        // Сравнение результатов
        System.out.println("\n========== ИТОГ ==========");

        if (singleResult == parallelResult) {
            System.out.println(
                    "Результаты совпадают: " + singleResult
            );
        } else {
            System.out.println(
                    "ОШИБКА: результаты различаются!"
            );
        }

        return "Сравнение завершено.";
    }

    @Override
    public String getDescription() {
        return "count <Марка машины> <количество потоков> - подсчёт автомобилей указанной марки в нескольких потоках";
    }
}
