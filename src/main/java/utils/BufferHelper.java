package utils;

import java.nio.ByteBuffer;

public class BufferHelper {

    public static String readString(ByteBuffer buffer, int length) {
        StringBuilder sb = new StringBuilder();
        while (buffer.hasRemaining() && length > 0) {
            sb.append((char) buffer.get());
            length--;
        }
        return sb.toString();
    }
}
