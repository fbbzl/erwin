package org.fz.erwin.exception;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessageTemplatesTest {

    @Test
    void leavesTemplatesWithoutApplicableArgumentsUnchanged() {
        assertEquals("null", Throws.message(null, 1));
        assertEquals("{}", Throws.message("{}", (Object[]) null));
        assertEquals("{}", Throws.message("{}"));
        assertEquals("literal", Throws.message("literal", 1));
        assertEquals("1 + {}", Throws.message("{} + {}", 1));
        assertEquals("1", Throws.message("{}", 1, 2));
    }

    @Test
    void distinguishesEscapedPlaceholdersFromEscapedBackslashes() {
        assertEquals("{} 42", Throws.message("\\{} {}", 42));
        assertEquals("\\42", Throws.message("\\\\{}", 42));
        assertEquals("1{}", Throws.message("{}{}", 1));
        assertEquals("12", Throws.message("{}{}", 1, 2));
        assertEquals("left {} / right 42", Throws.message("left \\{} / right {}", 42));
    }

    @Test
    void rendersPrimitiveArraysNestedArraysAndNull() {
        assertEquals("[true] [x] [2] [3] [4] [1.5] [2.5] [row, [7], null] null",
                Throws.message("{} {} {} {} {} {} {} {} {}",
                        new boolean[]{true}, new char[]{'x'}, new short[]{2}, new int[]{3},
                        new long[]{4}, new float[]{1.5f}, new double[]{2.5},
                        new Object[]{"row", new int[]{7}, null}, null));
        Object[] cyclic = new Object[1];
        cyclic[0] = cyclic;
        assertEquals("[[...]]", Throws.message("{}", (Object) cyclic));
    }

    @Test
    void decodesUtf8BytesWithoutConsumingTheInputBuffer() {
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{0, (byte) 0xC3, (byte) 0xA9});
        buffer.position(1);
        assertEquals("A A\uFFFD \u00e9", Throws.message("{} {} {}",
                new byte[]{65}, new Byte[]{65, null}, buffer));
        assertEquals(1, buffer.position());
    }

    @Test
    void fallsBackToArrayIdentityWhenAnElementCannotRender() {
        Object[] data = {new Object() {
            @Override
            public String toString() {
                throw new IllegalStateException("unavailable");
            }
        }};
        String actual = Throws.message("{}", (Object) data);
        assertTrue(actual.startsWith("[Ljava.lang.Object;@"));
        assertEquals(data.toString(), actual);
    }
}
