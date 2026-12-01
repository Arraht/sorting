package program.util;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomArrayListTest {

    @Test
    void testAddGetAndDynamicResize() {
        List<Integer> list = new CustomArrayList<>(2);
        for (int i = 0; i < 15; i++) {
            list.add(i * 10);
        }

        assertEquals(15, list.size());
        assertEquals(0, list.get(0));
        assertEquals(140, list.get(14));
    }

    @Test
    void testAddByIndexSetAndRemove() {
        List<String> list = new CustomArrayList<>();
        list.add("A");
        list.add("C");
        list.add(1, "B");

        assertEquals(List.of("A", "B", "C"), list);
        assertEquals("B", list.set(1, "B_NEW"));
        assertEquals("B_NEW", list.remove(1));
        assertEquals(2, list.size());
        assertEquals("C", list.get(1));
    }

    @Test
    void testClearAndIsEmpty() {
        List<String> list = new CustomArrayList<>();
        assertTrue(list.isEmpty());
        list.add("Item");
        assertFalse(list.isEmpty());

        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertEquals("[]", list.toString());
    }

    @Test
    void testExceptionsOnInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new CustomArrayList<>(-1));

        List<String> list = new CustomArrayList<>();
        list.add("One");

        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(2, "Two"));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(1));
    }
}