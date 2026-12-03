package org.fz.erwin.lang;

import org.fz.erwin.exception.Throws;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class VarsTest {

    private static final Throws.MessageSupplier NOTICE = () -> "custom message";

    @Test
    void checksBooleanAndNullPreconditions() {
        Object token = new Object();
        assertDoesNotThrow(() -> Vars.requireTrue(true));
        assertDoesNotThrow(() -> Vars.requireTrue(true, NOTICE));
        assertMessages("require true but still false",
                () -> Vars.requireTrue(false), () -> Vars.requireTrue(false, NOTICE));

        assertDoesNotThrow(() -> Vars.requireFalse(false));
        assertDoesNotThrow(() -> Vars.requireFalse(false, NOTICE));
        assertMessages("require false but still true",
                () -> Vars.requireFalse(true), () -> Vars.requireFalse(true, NOTICE));

        assertSame(token, Vars.requireNotNull(token));
        assertSame(token, Vars.requireNotNull(token, NOTICE));
        assertMessages("require not null but still null",
                () -> Vars.requireNotNull(null), () -> Vars.requireNotNull(null, NOTICE));

        assertSame(null, Vars.requireNull(null));
        assertSame(null, Vars.requireNull(null, NOTICE));
        assertMessages("require null but still not null",
                () -> Vars.requireNull(token), () -> Vars.requireNull(token, NOTICE));
    }

    @Test
    void nonEmptyPreconditionsReturnTheOriginalValue() {
        String[] array = {"x"};
        List<String> list = List.of("x");
        Map<String, Integer> map = Map.of("x", 1);
        assertSame(array, Vars.requireNotEmpty(array));
        assertSame(array, Vars.requireNotEmpty(array, NOTICE));
        assertMessages("require array not empty but still empty",
                () -> Vars.requireNotEmpty(new String[0]), () -> Vars.requireNotEmpty(new String[0], NOTICE));

        assertSame(list, Vars.requireNotEmpty(list));
        assertSame(list, Vars.requireNotEmpty(list, NOTICE));
        assertMessages("require collection not empty but still empty",
                () -> Vars.requireNotEmpty(List.<String>of()), () -> Vars.requireNotEmpty(List.<String>of(), NOTICE));

        assertSame(map, Vars.requireNotEmpty(map));
        assertSame(map, Vars.requireNotEmpty(map, NOTICE));
        assertMessages("require map not empty but still empty",
                () -> Vars.requireNotEmpty(Map.<String, Integer>of()), () -> Vars.requireNotEmpty(Map.<String, Integer>of(), NOTICE));

        assertSame("value", Vars.requireNotBlank("value"));
        assertSame("value", Vars.requireNotBlank("value", NOTICE));
        assertMessages("require not blank but still blank",
                () -> Vars.requireNotBlank(" \t"), () -> Vars.requireNotBlank(" \t", NOTICE));
    }

    @Test
    void checksEqualityAndCollectionMembership() {
        List<String> list = List.of("x");
        assertDoesNotThrow(() -> Vars.requireEquals("x", "x"));
        assertDoesNotThrow(() -> Vars.requireEquals("x", "x", NOTICE));
        assertMessages("require equals but still not equals",
                () -> Vars.requireEquals("x", "y"), () -> Vars.requireEquals("x", "y", NOTICE));

        assertDoesNotThrow(() -> Vars.requireNotEquals("x", "y"));
        assertDoesNotThrow(() -> Vars.requireNotEquals("x", "y", NOTICE));
        assertMessages("require not equals but still equals",
                () -> Vars.requireNotEquals("x", "x"), () -> Vars.requireNotEquals("x", "x", NOTICE));

        assertDoesNotThrow(() -> Vars.requireContains(list, "x"));
        assertDoesNotThrow(() -> Vars.requireContains(list, "x", NOTICE));
        assertMessages("require contains but still not contains",
                () -> Vars.requireContains(list, "y"), () -> Vars.requireContains(list, "y", NOTICE));

        assertDoesNotThrow(() -> Vars.requireNotContains(list, "y"));
        assertDoesNotThrow(() -> Vars.requireNotContains(list, "y", NOTICE));
        assertMessages("require not contains but still contains",
                () -> Vars.requireNotContains(list, "x"), () -> Vars.requireNotContains(list, "x", NOTICE));
    }

    private static void assertMessages(String message, Executable defaultCall, Executable customCall) {
        assertEquals(message, assertThrows(IllegalArgumentException.class, defaultCall).getMessage());
        assertEquals("custom message", assertThrows(IllegalArgumentException.class, customCall).getMessage());
    }
}
