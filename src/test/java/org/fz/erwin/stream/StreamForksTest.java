package org.fz.erwin.stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(5)
class StreamForksTest {

    @Test
    void eachForkConsumesTheSameSourceInOrder() {
        AtomicInteger consumed = new AtomicInteger();
        StreamForks.ForkResult result = new StreamForks<>(List.of(3, 1, 2).parallelStream()
                .peek(value -> consumed.incrementAndGet()))
                .fork("sum", stream -> stream.mapToInt(Integer::intValue).sum())
                .fork("order", stream -> stream.toList())
                .done();

        assertEquals(6, result.<Integer>get("sum"));
        assertEquals(List.of(3, 1, 2), result.<List<Integer>>get("order"));
        assertEquals(3, consumed.get());
    }

    @Test
    void emptyAndArraySourcesFinishEachFork() {
        StreamForks.ForkResult empty = StreamForks.<String>of(List.of()).fork("count", stream -> stream.count()).done();
        assertEquals(0L, empty.<Long>get("count"));
        StreamForks.ForkResult array = StreamForks.of(new String[]{"first", "second"})
                .fork("order", stream -> stream.toList()).done();
        assertEquals(List.of("first", "second"), array.<List<String>>get("order"));
    }

    @Test
    void reportsMissingForksAndPreservesFailuresFromForks() {
        IllegalStateException failure = new IllegalStateException("fork failed");
        StreamForks.ForkResult result = StreamForks.of(List.of("input"))
                .fork("failed", stream -> { throw failure; }).done();
        assertEquals("No fork registered for key: missing",
                assertThrows(IllegalArgumentException.class, () -> result.get("missing")).getMessage());
        RuntimeException wrapped = assertThrows(RuntimeException.class, () -> result.get("failed"));
        assertEquals("Fork execution failed for key: failed", wrapped.getMessage());
        assertSame(failure, wrapped.getCause());
    }

    @Test
    void anInterruptedWaitForAResultRestoresTheInterruptFlag() {
        StreamForks.ForkResult result = new StreamForks.ForkingStreamConsumer<Object>(
                List.of(), Map.of("pending", new CompletableFuture<>()));
        Thread.currentThread().interrupt();
        try {
            RuntimeException failure = assertThrows(RuntimeException.class, () -> result.get("pending"));
            assertEquals("Interrupted while getting fork result for key: pending", failure.getMessage());
            assertInstanceOf(InterruptedException.class, failure.getCause());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void queueTraversalStopsAtTheSentinelAndCannotSplit() {
        var queue = new LinkedBlockingQueue<>();
        queue.add("value");
        queue.add(StreamForks.ForkingStreamConsumer.END_OF_STREAM);
        var source = new StreamForks.BlockingQueueSpliterator<>(queue);
        var values = new ArrayList<>();

        assertNull(source.trySplit());
        assertEquals(0L, source.estimateSize());
        assertEquals(0, source.characteristics());
        assertTrue(source.tryAdvance(values::add));
        assertFalse(source.tryAdvance(values::add));
        assertEquals(List.of("value"), values);
    }

    @Test
    void interruptingAnEmptyQueueWaitPreservesTheCauseAndInterruptFlag() {
        var source = new StreamForks.BlockingQueueSpliterator<>(new LinkedBlockingQueue<>());
        Thread.currentThread().interrupt();
        try {
            RuntimeException failure = assertThrows(RuntimeException.class,
                    () -> source.tryAdvance(value -> fail("no value was available")));
            assertInstanceOf(InterruptedException.class, failure.getCause());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }
}
