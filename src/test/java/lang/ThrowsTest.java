package lang;

import org.fz.erwin.exception.Throws;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ThrowsTest {

    @Test
    void formatsMessagesForExceptions() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> Throws.ifTrue(true, "limit is {}", 100));
        assertEquals("limit is 100", exception.getMessage());
        assertEquals("{} \\x {}", Throws.message("\\{} \\\\{} {}", "x"));
        assertEquals("null", Throws.message(null, 100));
        assertEquals("x", Throws.message("{}", "x", "unused"));
        assertEquals("{} \\{}", Throws.message("{} \\{}", (Object[]) null));
    }

    @Test
    void formatsArrayAndByteBufferArguments() {
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{'x', 'y'});
        buffer.position(1);
        assertEquals("[1, 2] x \ufffd y", Throws.message("{} {} {} {}",
                new int[]{1, 2}, new byte[]{'x'}, new Byte[]{null}, buffer));
        assertEquals(1, buffer.position());
    }

    @Test
    void treatsMessageCodesAsLiteralText() {
        assertEquals("{message.code}", Throws.message("{message.code}", 100));
        assertEquals("{message.code} 100", Throws.message("{message.code} {}", 100));
    }
}
