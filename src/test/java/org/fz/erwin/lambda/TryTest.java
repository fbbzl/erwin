package org.fz.erwin.lambda;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TryTest {

    @Test
    void adaptsCheckedLambdasAndForwardsTheirInputsAndResults() {
        List<String> events = new ArrayList<>();
        Runnable run = Try.run(() -> events.add("ran"));
        assertTrue(events.isEmpty());
        run.run();
        Try.<String>accept(events::add).accept("consumed");
        Try.<String, Integer>accept((key, value) -> events.add(key + value)).accept("count=", 2);
        assertEquals(List.of("ran", "consumed", "count=2"), events);
        assertEquals(3, Try.<String, Integer>apply(String::length).apply("abc"));
        assertEquals("a2", Try.<String, Integer, String>apply((a, b) -> a + b).apply("a", 2));
        assertEquals("result", Try.get(() -> "result").get());
        var predicate = Try.<String>test(String::isEmpty);
        assertTrue(predicate.test(""));
        assertFalse(predicate.test("value"));
    }

    @Test
    void wrapsCheckedExceptionsAndPreservesTheirCause() {
        var cause = new IOException("original");
        List<Executable> calls = List.of(
                Try.run(() -> { throw cause; })::run,
                () -> Try.apply(value -> { throw cause; }).apply("x"),
                () -> Try.apply((left, right) -> { throw cause; }).apply("x", "y"),
                () -> Try.accept(value -> { throw cause; }).accept("x"),
                () -> Try.accept((left, right) -> { throw cause; }).accept("x", "y"),
                Try.get(() -> { throw cause; })::get,
                () -> Try.test(value -> { throw cause; }).test("x"));
        for (Executable call : calls) {
            assertSame(cause, assertThrows(Try.LambdasException.class, call).getCause());
        }
    }

    @Test
    void suppressesCheckedExceptionsButPropagatesRuntimeExceptions() {
        List<String> events = new ArrayList<>();
        Try.suppress(() -> events.add("ran")).run();
        Try.<String>suppress(events::add).accept("consumed");
        assertEquals(List.of("ran", "consumed"), events);
        assertDoesNotThrow(Try.suppress(() -> { throw new IOException("ignored"); })::run);
        assertDoesNotThrow(() -> Try.suppress(value -> { throw new IOException("ignored"); }).accept("x"));

        var failure = new IllegalStateException("preserved");
        assertSame(failure, assertThrows(IllegalStateException.class,
                Try.suppress(() -> { throw failure; })::run));
        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> Try.suppress(value -> { throw failure; }).accept("x")));
    }

    @Test
    void exceptionConstructorsExposeTheSuppliedMessageAndCause() {
        var cause = new IOException("cause");
        var messageOnly = new Try.LambdasException("message");
        assertEquals("message", messageOnly.getMessage());
        assertNull(messageOnly.getCause());
        var contextual = new Try.LambdasException("context", cause);
        assertEquals("context", contextual.getMessage());
        assertSame(cause, contextual.getCause());

        var withoutStack = new Try.LambdasException("context", cause, false, false);
        withoutStack.addSuppressed(new IOException("ignored"));
        assertSame(cause, withoutStack.getCause());
        assertEquals("context", withoutStack.getMessage());
        assertEquals(0, withoutStack.getSuppressed().length);
        assertEquals(0, withoutStack.getStackTrace().length);
    }
}
