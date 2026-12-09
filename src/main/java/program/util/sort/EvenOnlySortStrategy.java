package program.util.sort;

import program.util.CustomArrayList;

import java.util.Comparator;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * Декоратор над {@link SortStrategy}, который сортирует только элементы
 * с чётным значением заданного числового поля, оставляя элементы с нечётным
 * значением на их исходных позициях.
 *
 * @param <T> тип сортируемых элементов
 */
public class EvenOnlySortStrategy<T> implements SortStrategy<T> {

    private final SortStrategy<T> delegate;
    private final ToIntFunction<T> numericFieldExtractor;

    public EvenOnlySortStrategy(SortStrategy<T> delegate, ToIntFunction<T> numericFieldExtractor) {
        this.delegate = delegate;
        this.numericFieldExtractor = numericFieldExtractor;
    }

    @Override
    public void sort(List<T> list, Comparator<T> comparator) {
        if (list == null || list.size() < 2) {
            return;
        }

        List<Integer> evenIndices = new CustomArrayList<>();
        List<T> evenElements = new CustomArrayList<>();

        //Собирает элементы с чётным значением поля и их исходные индексы
        for (int i = 0; i < list.size(); i++) {
            T item = list.get(i);
            if (item != null && numericFieldExtractor.applyAsInt(item) % 2 == 0) {
                evenIndices.add(i);
                evenElements.add(item);
            }
        }

        //Сортирует только чётные элементы выбранным алгоритмом
        if (evenElements.size() > 1) {
            delegate.sort(evenElements, comparator);
        }

        //Возвращает отсортированные чётные элементы на их позиции
        for (int i = 0; i < evenIndices.size(); i++) {
            list.set(evenIndices.get(i), evenElements.get(i));
        }
    }
}