package org.fz.erwin.lang;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class NullSafeBehaviorTest {
    private final NullPointerException missing = new NullPointerException("missing");
    private final IllegalStateException replacement = new IllegalStateException("replacement");
    private final Supplier<IllegalStateException> replacementSupplier = () -> replacement;
    private final AtomicReference<NullPointerException> captured = new AtomicReference<>();
    private final Consumer<NullPointerException> handler = captured::set;
    private final Supplier<String> absentValue = () -> { throw missing; };
    private final Runnable absentAction = () -> { throw missing; };
    private final Consumer<String> absentConsumer = value -> { throw missing; };
    private final Function<String, Integer> absentFunction = value -> { throw missing; };

    @Test
    void supplierFallbacksHandleMissingValuesAndKeepDefaultsLazy() {
        assertEquals("value", NullSafe.nullable(() -> "value"));
        assertNull(NullSafe.nullable(absentValue));
        assertNull(NullSafe.nullThen(absentValue, handler));
        assertSame(missing, captured.get());
        assertEquals("fallback", NullSafe.nullDefault(absentValue, "fallback"));
        assertEquals("value", NullSafe.nullDefault(() -> "value", "fallback"));
        assertEquals("fallback", NullSafe.nullDefault(absentValue, () -> "fallback"));
        assertNull(NullSafe.nullDefault(absentValue, (Supplier<String>) null));
        assertEquals("value", NullSafe.nullDefault(() -> "value", () -> fail("evaluated a default")));
        assertSame(replacement, assertThrows(IllegalStateException.class,
                () -> NullSafe.nullThrow(absentValue, replacement)));
        assertSame(replacement, assertThrows(IllegalStateException.class,
                () -> NullSafe.nullThrow(absentValue, replacementSupplier)));
        assertSame(replacement, assertThrows(IllegalStateException.class,
                () -> NullSafe.nullable((Supplier<String>) () -> { throw replacement; })));
    }

    @Test
    void runnableAndConsumerHandleOnlyNullPointerExceptions() {
        List<String> events = new ArrayList<>();
        NullSafe.nullable(() -> { events.add("ran"); });
        assertDoesNotThrow(() -> NullSafe.nullable(absentAction));
        NullSafe.nullThen(absentAction, handler);
        assertSame(missing, captured.getAndSet(null));
        assertSame(replacement, assertThrows(IllegalStateException.class,
                () -> NullSafe.nullThrow(absentAction, replacement)));
        assertSame(replacement, assertThrows(IllegalStateException.class,
                () -> NullSafe.nullThrow(absentAction, replacementSupplier)));

        Consumer<String> record = events::add;
        NullSafe.nullable("consumed", record);
        assertDoesNotThrow(() -> NullSafe.nullable("x", absentConsumer));
        NullSafe.nullThen("x", absentConsumer, handler);
        assertSame(missing, captured.get());
        assertSame(replacement, assertThrows(IllegalStateException.class,
                () -> NullSafe.nullThrow("x", absentConsumer, replacement)));
        assertSame(replacement, assertThrows(IllegalStateException.class,
                () -> NullSafe.nullThrow("x", absentConsumer, replacementSupplier)));
        assertEquals(List.of("ran", "consumed"), events);
    }

    @Test
    void functionFallbacksPreserveArgumentsAndUseTheSelectedDefault() {
        Function<String, Integer> length = value -> value.length();
        assertEquals(3, NullSafe.nullable("abc", length));
        assertNull(NullSafe.nullable("x", absentFunction));
        assertNull(NullSafe.nullThen("x", absentFunction, handler));
        assertSame(missing, captured.get());
        assertEquals(7, NullSafe.nullDefault("x", absentFunction, 7));
        assertEquals(3, NullSafe.nullDefault("abc", length, 7));
        assertEquals(8, NullSafe.nullDefault("x", absentFunction, () -> 8));
        assertNull(NullSafe.nullDefault("x", absentFunction, (Supplier<Integer>) null));
        assertEquals(3, NullSafe.nullDefault("abc", length, () -> fail("evaluated a default")));
        assertSame(replacement, assertThrows(IllegalStateException.class,
                () -> NullSafe.nullThrow("x", absentFunction, replacement)));
        assertSame(replacement, assertThrows(IllegalStateException.class,
                () -> NullSafe.nullThrow("x", absentFunction, replacementSupplier)));
    }

    @Test
    void wrappedSuppliersDeferExecutionAndApplyTheSelectedPolicy() {
        var supplied = NullSafe.NullSafeLambda.nullThen(absentValue, handler);
        assertNull(captured.get());
        assertNull(supplied.get());
        assertSame(missing, captured.get());
        assertNull(NullSafe.NullSafeLambda.nullable(absentValue).get());
        assertEquals("fallback", NullSafe.NullSafeLambda.nullDefault(absentValue, "fallback").get());
        assertEquals("fallback", NullSafe.NullSafeLambda.nullDefault(absentValue, () -> "fallback").get());
        assertSame(replacement, assertThrows(IllegalStateException.class,
                NullSafe.NullSafeLambda.nullThrow(absentValue, replacement)::get));
        assertSame(replacement, assertThrows(IllegalStateException.class,
                NullSafe.NullSafeLambda.nullThrow(absentValue, replacementSupplier)::get));
    }

    @Test
    void wrappedActionsAndConsumersApplyTheSelectedPolicy() {
        assertDoesNotThrow(NullSafe.NullSafeLambda.nullable(absentAction)::run);
        NullSafe.NullSafeLambda.nullThen(absentAction, handler).run();
        assertSame(missing, captured.getAndSet(null));
        assertSame(replacement, assertThrows(IllegalStateException.class,
                NullSafe.NullSafeLambda.nullThrow(absentAction, replacement)::run));
        assertSame(replacement, assertThrows(IllegalStateException.class,
                NullSafe.NullSafeLambda.nullThrow(absentAction, replacementSupplier)::run));

        assertDoesNotThrow(() -> NullSafe.NullSafeLambda.nullable(absentConsumer).accept("x"));
        NullSafe.NullSafeLambda.nullThen(absentConsumer, handler).accept("x");
        assertSame(missing, captured.get());
        var withException = NullSafe.NullSafeLambda.nullThrow(absentConsumer, replacement);
        var withSupplier = NullSafe.NullSafeLambda.nullThrow(absentConsumer, replacementSupplier);
        assertSame(replacement, assertThrows(IllegalStateException.class, () -> withException.accept("x")));
        assertSame(replacement, assertThrows(IllegalStateException.class, () -> withSupplier.accept("x")));
    }

    @Test
    void wrappedFunctionsApplyDefaultsAndReportTheOriginalNullPointer() {
        assertNull(NullSafe.NullSafeLambda.nullable(absentFunction).apply("x"));
        assertNull(NullSafe.NullSafeLambda.nullThen(absentFunction, handler).apply("x"));
        assertSame(missing, captured.get());
        assertEquals(7, NullSafe.NullSafeLambda.nullDefault(absentFunction, 7).apply("x"));
        assertEquals(8, NullSafe.NullSafeLambda.nullDefault(absentFunction, () -> 8).apply("x"));
        var withException = NullSafe.NullSafeLambda.nullThrow(absentFunction, replacement);
        var withSupplier = NullSafe.NullSafeLambda.nullThrow(absentFunction, replacementSupplier);
        assertSame(replacement, assertThrows(IllegalStateException.class, () -> withException.apply("x")));
        assertSame(replacement, assertThrows(IllegalStateException.class, () -> withSupplier.apply("x")));
    }

    @Test
    void throwingPoliciesPassThroughSuccessfulLambdasAndDoNotCreateExceptions() {
        Supplier<IllegalStateException> unexpectedException = () -> fail("evaluated an exception supplier");
        Supplier<String> value = () -> "value";
        Function<String, Integer> length = String::length;
        List<String> events = new ArrayList<>();
        Runnable action = () -> events.add("ran");
        Consumer<String> record = events::add;

        assertEquals("value", NullSafe.NullSafeLambda.nullThrow(value, replacement).get());
        assertEquals("value", NullSafe.NullSafeLambda.nullThrow(value, unexpectedException).get());
        assertEquals(3, NullSafe.NullSafeLambda.nullThrow(length, replacement).apply("abc"));
        assertEquals(3, NullSafe.NullSafeLambda.nullThrow(length, unexpectedException).apply("abc"));
        NullSafe.NullSafeLambda.nullThrow(action, replacement).run();
        NullSafe.NullSafeLambda.nullThrow(action, unexpectedException).run();
        NullSafe.NullSafeLambda.nullThrow(record, replacement).accept("fixed");
        NullSafe.NullSafeLambda.nullThrow(record, unexpectedException).accept("supplied");
        assertEquals(List.of("ran", "ran", "fixed", "supplied"), events);
    }
}
