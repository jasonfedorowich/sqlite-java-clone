package reader;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;

import static utils.BufferHelper.readString;


public class DatabaseFileReader {
    public static class Header{

        private final ByteBuffer byteBuffer;
        private final int pageSize;

        Header(byte[] header){
            byteBuffer = ByteBuffer.wrap(header);
            validateFormat(readString(byteBuffer, 16));
            this.pageSize = Short.toUnsignedInt(byteBuffer.getShort());
        }

        private void validateFormat(String sqlFormatString) {
            if(!sqlFormatString.startsWith("SQLite format 3")) throw new IllegalArgumentException("sql format is not supported");
        }

        public int getPageSize() {
            return pageSize;
        }
    }
    public static class Schema{
        private final ByteBuffer byteBuffer;
        private final int numberOfCells;
        public Schema(byte[] pageHeader, DataInputStream dataInputStream) throws IOException {
            byteBuffer = ByteBuffer.wrap(pageHeader);
            byte flag = byteBuffer.get();
            if(flag == 2 || flag == 5) dataInputStream.readInt();
            //todo validate flag
            short firstFreeBlock = byteBuffer.getShort();
            numberOfCells = Short.toUnsignedInt(byteBuffer.getShort());
        }

        public int getNumberOfCells() {
            return numberOfCells;
        }
    }
    private final DataInputStream dataInputStream;
    private final Header header;
    private final Schema schema;

    public DatabaseFileReader(String filePath) {
        try {
            this.dataInputStream = new DataInputStream(Files.newInputStream(Path.of(filePath)));
            byte[] header = new byte[100];
            dataInputStream.readFully(header);
            this.header = parseHeader(header);
            byte[] pageHeader = new byte[8];
            dataInputStream.readFully(pageHeader);
            this.schema = parseSchema(pageHeader, dataInputStream);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public DatabaseFileReader(InputStream inputStream) {
        this.dataInputStream = new DataInputStream(inputStream);
        try {
            byte[] header = new byte[100];
            dataInputStream.readFully(header);
            this.header = parseHeader(header);
            byte[] pageHeader = new byte[8];
            dataInputStream.readFully(pageHeader);
            this.schema = parseSchema(pageHeader, dataInputStream);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Schema parseSchema(byte[] pageHeader, DataInputStream dataInputStream) throws IOException {
        return new Schema(pageHeader, dataInputStream);
    }

    private Header parseHeader(byte[] header) {
        return new Header(header);
    }

    public Header getHeader() {
        return header;
    }

    public Schema getSchema() {
        return schema;
    }
}
