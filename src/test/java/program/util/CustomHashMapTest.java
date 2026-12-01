package program.util;

import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomHashMapTest {

    /**
     * Вспомогательный класс для намеренного создания коллизий хешейя
     */
    private record CollidingKey(String id) {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    @Test
    void testPutGetUpdateAndNullKey() {
        Map<String, Integer> map = new CustomHashMap<>();
        assertNull(map.put("BMW", 1));
        assertEquals(1, map.put("BMW", 2)); // обновление
        assertNull(map.put(null, 99));      // null-ключ

        assertEquals(2, map.get("BMW"));
        assertEquals(99, map.get(null));
        assertTrue(map.containsKey("BMW"));
        assertTrue(map.containsKey(null));
        assertEquals(2, map.size());
    }

    @Test
    void testCollisionsAndRemove() {
        Map<CollidingKey, String> map = new CustomHashMap<>();
        CollidingKey k1 = new CollidingKey("1");
        CollidingKey k2 = new CollidingKey("2");
        CollidingKey k3 = new CollidingKey("3");

        map.put(k1, "First");
        map.put(k2, "Second");
        map.put(k3, "Third");

        assertEquals(3, map.size());
        assertEquals("Second", map.remove(k2)); // удаление из середины бакета
        assertNull(map.get(k2));
        assertEquals("First", map.get(k1));
        assertEquals("Third", map.get(k3));
        assertEquals(2, map.size());
    }

    @Test
    void testResizeBeyondThreshold() {
        Map<Integer, String> map = new CustomHashMap<>();
        for (int i = 0; i < 30; i++) {
            map.put(i, "Val_" + i);
        }

        assertEquals(30, map.size());
        for (int i = 0; i < 30; i++) {
            assertEquals("Val_" + i, map.get(i));
        }
    }

    @Test
    void testEntrySetIteratorAndClear() {
        Map<String, String> map = new CustomHashMap<>();
        map.put("A", "1");
        map.put("B", "2");

        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        it.next();
        it.remove();

        assertEquals(1, map.size());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals("{}", map.toString());
    }
}