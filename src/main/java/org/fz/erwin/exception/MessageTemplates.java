package org.fz.erwin.exception;

import java.nio.ByteBuffer;
import java.util.Arrays;

import static java.nio.charset.StandardCharsets.UTF_8;

final class MessageTemplates {

    private MessageTemplates() {
    }

    static String format(String template, Object[] args) {
        if (args == null || args.length == 0) return template;
        int placeholder = template.indexOf("{}");
        if (placeholder < 0) return template;

        StringBuilder result = new StringBuilder(template.length());
        int start = 0;
        int argument = 0;
        while (placeholder >= 0 && argument < args.length) {
            boolean escaped = placeholder > start && template.charAt(placeholder - 1) == '\\';
            result.append(template, start, escaped ? placeholder - 1 : placeholder);
            if (escaped && (placeholder - start < 2 || template.charAt(placeholder - 2) != '\\')) {
                result.append("{}");
            } else {
                result.append(formatArgument(args[argument++]));
            }
            start = placeholder + 2;
            placeholder = template.indexOf("{}", start);
        }
        return result.append(template, start, template.length()).toString();
    }

    private static String formatArgument(Object value) {
        return switch (value) {
            case byte[] bytes -> new String(bytes, UTF_8);
            case Byte[] bytes -> decodeBytes(bytes);
            case ByteBuffer buffer -> UTF_8.decode(buffer.duplicate()).toString();
            case boolean[] array -> Arrays.toString(array);
            case char[] array -> Arrays.toString(array);
            case short[] array -> Arrays.toString(array);
            case int[] array -> Arrays.toString(array);
            case long[] array -> Arrays.toString(array);
            case float[] array -> Arrays.toString(array);
            case double[] array -> Arrays.toString(array);
            case Object[] array -> formatArray(array);
            case null -> "null";
            default -> value.toString();
        };
    }

    private static String decodeBytes(Byte[] values) {
        byte[] bytes = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            bytes[i] = values[i] == null ? (byte) -1 : values[i];
        }
        return new String(bytes, UTF_8);
    }

    private static String formatArray(Object[] array) {
        try {
            return Arrays.deepToString(array);
        } catch (RuntimeException ignored) {
            return array.toString();
        }
    }
}
