package utils;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;

public class VarInt {


    public static Pair<Long, Long> readLong(RandomAccessFile file, long offset){
        try {
            file.seek(offset);
            return readLong(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Pair<Long, Long> readLong(RandomAccessFile file){
        long value = 0;
        int i = 0;
        for(; i < 9; i++){
            try {
                byte b = file.readByte();
                if(i == 8){
                    value = (value << 8) | b;
                    break;
                }
                value = (value << 7) | (b & 0x7F);
                if((b & 0x80) == 0) break;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }

        return new Pair<>(value, (long)i + 1);
    }

    public static Pair<Long, Long> readLong(ByteBuffer buffer){
        long value = 0;
        int i = 0;
        for(; i < 9; i++){
            try {
                byte b = buffer.get();
                if(i == 8){
                    value = (value << 8) | b;
                    break;
                }
                value = (value << 7) | (b & 0x7F);
                if((b & 0x80) == 0) break;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }

        return new Pair<>(value, (long)i + 1);
    }


}
