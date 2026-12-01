package program.util;

import org.junit.jupiter.api.Test;
import program.action.ActionFactory;

import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HashMapAndFactoryEdgeCasesTest {

    @Test
    void testHashMapIteratorExceptionsAndMissingKeys() {
        Map<String, Integer> map = new CustomHashMap<>();
        assertNull(map.get("missing"));
        assertNull(map.remove("missing"));
        assertFalse(map.containsKey("missing"));

        Iterator<Map.Entry<String, Integer>> emptyIt = map.entrySet().iterator();
        assertFalse(emptyIt.hasNext());
        assertThrows(NoSuchElementException.class, emptyIt::next);
        assertThrows(IllegalStateException.class, emptyIt::remove);

        // Проверка Entry equals & hashCode
        map.put("Key", 100);
        Map.Entry<String, Integer> entry = map.entrySet().iterator().next();
        assertEquals(entry, Map.entry("Key", 100));
        assertEquals(Map.entry("Key", 100).hashCode(), entry.hashCode());
    }

    @Test
    void testActionFactoryRegistrationAndInterrupts() {
        ActionFactory factory = new ActionFactory();

        assertTrue(factory.isInterruptCommand("EXIT"));
        assertTrue(factory.isInterruptCommand("cancel"));
        assertFalse(factory.isInterruptCommand("fill"));

        assertTrue(factory.getAction("HELP").isPresent());
        assertTrue(factory.getAction("nonexistent").isEmpty());
        assertEquals(9, factory.getAllActions().size());
    }
}