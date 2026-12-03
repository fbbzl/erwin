package org.fz.erwin.exception;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

import static org.junit.jupiter.api.Assertions.*;

class ThrowsGuardTest {

    @Test
    void booleanAndNullGuardsOnlyTriggerForMatchingValues() {
        verify(ThrowsGuardTest.<Object>guard(Throws::ifTrue, Throws::ifTrue, Throws::ifTrue),
                inputs(Boolean.TRUE), inputs("true", null, Boolean.FALSE));
        verify(ThrowsGuardTest.<Object>guard(Throws::ifFalse, Throws::ifFalse, Throws::ifFalse),
                inputs(Boolean.FALSE), inputs(Boolean.TRUE, "false", null));
        verify(ThrowsGuardTest.<Object>guard(Throws::ifNull, Throws::ifNull, Throws::ifNull),
                inputs((Object) null), inputs("value"));
        verify(ThrowsGuardTest.<Object>guard(Throws::ifNotNull, Throws::ifNotNull, Throws::ifNotNull),
                inputs("value"), inputs((Object) null));
    }

    @Test
    void emptyGuardsDistinguishNullEmptyAndPopulatedInputs() {
        verify(ThrowsGuardTest.<Object[]>guard(Throws::ifEmpty, Throws::ifEmpty, Throws::ifEmpty),
                inputs((Object[]) null, new Object[0]), List.<Object[]>of(new Object[]{"item"}));
        verify(ThrowsGuardTest.<Object[]>guard(Throws::ifNotEmpty, Throws::ifNotEmpty, Throws::ifNotEmpty),
                List.<Object[]>of(new Object[]{"item"}), inputs((Object[]) null, new Object[0]));
        verify(ThrowsGuardTest.<Collection<?>>guard(Throws::ifEmpty, Throws::ifEmpty, Throws::ifEmpty),
                inputs((Collection<?>) null, List.of()), inputs(List.of("item")));
        verify(ThrowsGuardTest.<Collection<?>>guard(Throws::ifNotEmpty, Throws::ifNotEmpty, Throws::ifNotEmpty),
                inputs(List.of("item")), inputs((Collection<?>) null, List.of()));
        verify(ThrowsGuardTest.<Map<?, ?>>guard(Throws::ifEmpty, Throws::ifEmpty, Throws::ifEmpty),
                inputs((Map<?, ?>) null, Map.of()), inputs(Map.of("key", "value")));
        verify(ThrowsGuardTest.<Map<?, ?>>guard(Throws::ifNotEmpty, Throws::ifNotEmpty, Throws::ifNotEmpty),
                inputs(Map.of("key", "value")), inputs((Map<?, ?>) null, Map.of()));
        verify(ThrowsGuardTest.<String>guard(Throws::ifEmpty, Throws::ifEmpty, Throws::ifEmpty),
                inputs((String) null, ""), inputs(" "));
        verify(ThrowsGuardTest.<String>guard(Throws::ifNotEmpty, Throws::ifNotEmpty, Throws::ifNotEmpty),
                inputs(" "), inputs((String) null, ""));
        verify(ThrowsGuardTest.<String>guard(Throws::ifBlank, Throws::ifBlank, Throws::ifBlank),
                inputs((String) null, "", " \t"), inputs("text"));
        verify(ThrowsGuardTest.<String>guard(Throws::ifNotBlank, Throws::ifNotBlank, Throws::ifNotBlank),
                inputs("text"), inputs((String) null, "", " \t"));
    }

    @Test
    void equalityAndMembershipGuardsHonorTheirPolarity() {
        verify(ThrowsGuardTest.<String, String>guard(Throws::ifEquals, Throws::ifEquals, Throws::ifEquals),
                List.of(pair("same", "same")), List.of(pair("left", "right")));
        verify(ThrowsGuardTest.<String, String>guard(Throws::ifNotEquals, Throws::ifNotEquals, Throws::ifNotEquals),
                List.of(pair("left", "right")), List.of(pair("same", "same")));
        verify(ThrowsGuardTest.<Collection<String>, String>guard(Throws::ifContains, Throws::ifContains, Throws::ifContains),
                List.of(pair(List.of("item"), "item")), List.of(pair(List.of("item"), "missing")));
        verify(ThrowsGuardTest.<Collection<String>, String>guard(Throws::ifNotContains, Throws::ifNotContains, Throws::ifNotContains),
                List.of(pair(List.of("item"), "missing")), List.of(pair(List.of("item"), "item")));
        verify(ThrowsGuardTest.<CharSequence, CharSequence>guard(Throws::ifContains, Throws::ifContains, Throws::ifContains),
                List.of(pair("abcd", "bc"), pair(null, "bc"), pair("abcd", null)), List.of(pair("abcd", "xy")));
        verify(ThrowsGuardTest.<CharSequence, CharSequence>guard(Throws::ifNotContains, Throws::ifNotContains, Throws::ifNotContains),
                List.of(pair("abcd", "xy"), pair(null, "bc"), pair("abcd", null)), List.of(pair("abcd", "bc")));
        verify(ThrowsGuardTest.<Map<String, Integer>, String>guard(Throws::ifContainsKey, Throws::ifContainsKey, Throws::ifContainsKey),
                List.of(pair(Map.of("item", 1), "item")), List.of(pair(Map.of("item", 1), "missing")));
        verify(ThrowsGuardTest.<Map<String, Integer>, String>guard(Throws::ifNotContainsKey, Throws::ifNotContainsKey, Throws::ifNotContainsKey),
                List.of(pair(Map.of("item", 1), "missing")), List.of(pair(Map.of("item", 1), "item")));
        verify(ThrowsGuardTest.<Map<String, Integer>, Integer>guard(Throws::ifContainsValue, Throws::ifContainsValue, Throws::ifContainsValue),
                List.of(pair(Map.of("item", 1), 1)), List.of(pair(Map.of("item", 1), 2)));
        verify(ThrowsGuardTest.<Map<String, Integer>, Integer>guard(Throws::ifNotContainsValue, Throws::ifNotContainsValue, Throws::ifNotContainsValue),
                List.of(pair(Map.of("item", 1), 2)), List.of(pair(Map.of("item", 1), 1)));
    }

    @Test
    void typeGuardsDistinguishInstancesAndDirectionOfAssignment() {
        verify(ThrowsGuardTest.<Class<?>, Object>guard(Throws::ifInstanceOf, Throws::ifInstanceOf, Throws::ifInstanceOf),
                List.of(pair(Number.class, 1)), List.of(pair(String.class, 1)));
        verify(ThrowsGuardTest.<Class<?>, Object>guard(Throws::ifNotInstanceOf, Throws::ifNotInstanceOf, Throws::ifNotInstanceOf),
                List.of(pair(String.class, 1)), List.of(pair(Number.class, 1)));
        verify(ThrowsGuardTest.<Class<?>, Class<?>>guard(Throws::ifAssignable, Throws::ifAssignable, Throws::ifAssignable),
                List.of(pair(Number.class, Integer.class), pair(null, Integer.class), pair(Number.class, null)), List.of(pair(Integer.class, Number.class)));
        verify(ThrowsGuardTest.<Class<?>, Class<?>>guard(Throws::ifNotAssignable, Throws::ifNotAssignable, Throws::ifNotAssignable),
                List.of(pair(Integer.class, Number.class), pair(null, Integer.class), pair(Number.class, null)), List.of(pair(Number.class, Integer.class)));
    }

    @Test
    void nullElementGuardsCheckArraysAndCollections() {
        verify(ThrowsGuardTest.<String[]>guard(Throws::ifHasNullElement, Throws::ifHasNullElement, Throws::ifHasNullElement),
                List.<String[]>of(new String[]{"ok", null}), inputs(new String[0], new String[]{"ok"}));
        verify(ThrowsGuardTest.<Collection<String>>guard(Throws::ifHasNullElement, Throws::ifHasNullElement, Throws::ifHasNullElement),
                inputs(Arrays.asList("ok", null)), inputs(List.of(), List.of("ok")));
    }

    @Test
    void rejectsMissingInputsWithSpecificMessages() {
        assertEquals("collection is null", assertThrows(IllegalArgumentException.class,
                () -> Throws.ifContains((Collection<String>) null, "x", "{}")).getMessage());
        assertEquals("element is null", assertThrows(IllegalArgumentException.class,
                () -> Throws.ifNotContains(List.of("x"), null, "{}")).getMessage());
        assertEquals("map is null", assertThrows(IllegalArgumentException.class,
                () -> Throws.ifContainsKey(null, "x", "{}")).getMessage());
        assertEquals("key is null", assertThrows(IllegalArgumentException.class,
                () -> Throws.ifContainsKey(Map.of(), null, "{}")).getMessage());
        assertEquals("value is null", assertThrows(IllegalArgumentException.class,
                () -> Throws.ifNotContainsValue(Map.of(), null, "{}")).getMessage());
        assertEquals("type can not be null", assertThrows(IllegalArgumentException.class,
                () -> Throws.ifInstanceOf(null, "x", "{}")).getMessage());
        assertEquals("instanced object can not be null", assertThrows(IllegalArgumentException.class,
                () -> Throws.ifNotInstanceOf(String.class, null, "{}")).getMessage());
        assertEquals("array is null", assertThrows(IllegalArgumentException.class,
                () -> Throws.ifHasNullElement((Object[]) null, "{}")).getMessage());
        assertEquals("exception can not be null", assertThrows(NullPointerException.class,
                () -> Throws.ifTrue(true, (Throws.ExceptionSupplier<RuntimeException>) () -> null)).getMessage());
    }

    private static <T> void verify(Guard<T> guard, List<T> throwing, List<T> passing) {
        for (T input : throwing) {
            assertEquals("supplied detail", assertThrows(IllegalArgumentException.class,
                    () -> guard.withMessage().accept(input, () -> "supplied detail")).getMessage());
            assertEquals("formatted detail", assertThrows(IllegalArgumentException.class,
                    () -> guard.withTemplate().accept(input, "detail")).getMessage());
            IllegalStateException expected = new IllegalStateException("supplied exception");
            assertSame(expected, assertThrows(IllegalStateException.class,
                    () -> guard.withException().accept(input, () -> expected)));
        }
        for (T input : passing) {
            assertDoesNotThrow(() -> guard.withMessage().accept(input, () -> fail("evaluated message supplier")));
            assertDoesNotThrow(() -> guard.withException().accept(input, () -> fail("evaluated exception supplier")));
            assertDoesNotThrow(() -> guard.withTemplate().accept(input, new Object() {
                @Override
                public String toString() {
                    return fail("formatted an inactive guard");
                }
            }));
        }
    }

    private static <T> Guard<T> guard(BiConsumer<T, Throws.MessageSupplier> withMessage,
                                     BiConsumer<T, Throws.ExceptionSupplier<?>> withException,
                                     TemplateCall<T> withTemplate) {
        return new Guard<>(withMessage, withException,
                (input, value) -> withTemplate.accept(input, "formatted {}", value));
    }

    private static <A, B> Guard<Pair<A, B>> guard(BinaryCall<A, B, Throws.MessageSupplier> withMessage,
                                                 BinaryCall<A, B, Throws.ExceptionSupplier<?>> withException,
                                                 BinaryTemplateCall<A, B> withTemplate) {
        return new Guard<>((pair, message) -> withMessage.accept(pair.first(), pair.second(), message),
                (pair, exception) -> withException.accept(pair.first(), pair.second(), exception),
                (pair, value) -> withTemplate.accept(pair.first(), pair.second(), "formatted {}", value));
    }

    @SafeVarargs
    private static <T> List<T> inputs(T... values) {
        return Arrays.asList(values);
    }

    private static <A, B> Pair<A, B> pair(A first, B second) {
        return new Pair<>(first, second);
    }

    private record Guard<T>(BiConsumer<T, Throws.MessageSupplier> withMessage,
                            BiConsumer<T, Throws.ExceptionSupplier<?>> withException,
                            BiConsumer<T, Object> withTemplate) {
    }

    private record Pair<A, B>(A first, B second) {
    }

    @FunctionalInterface
    private interface BinaryCall<A, B, M> {
        void accept(A first, B second, M message);
    }

    @FunctionalInterface
    private interface TemplateCall<T> {
        void accept(T input, String template, Object... arguments);
    }

    @FunctionalInterface
    private interface BinaryTemplateCall<A, B> {
        void accept(A first, B second, String template, Object... arguments);
    }
}
