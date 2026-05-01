package tree.page;

import tree.cell.*;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.util.LinkedList;
import java.util.List;

import static utils.BufferHelper.readString;

public class BTreePage {

    public static class DatabaseHeader{
        private final byte[] header;
        private final int pageSize;
        public DatabaseHeader(byte[] bytes) {
            this.header = bytes;
            ByteBuffer byteBuffer = ByteBuffer.wrap(header);
            validateFormat(readString(byteBuffer, 16));
            this.pageSize = Short.toUnsignedInt(byteBuffer.getShort());
        }

        private void validateFormat(String sqlFormatString) {
            if(!sqlFormatString.startsWith("SQLite format 3")) throw new IllegalArgumentException("sql format is not supported");
        }

        public long getPageSize() {
            return pageSize;
        }
    }


    public class Header {

        public static DatabaseHeader DATABASE_HEADER;

        private final long offset;
        private final long endOffset;
        private final int index;
        private final int flag;
        private final int freeBlockStart;
        private final int numberOfCells;
        private final int startOfCellContent;
        private final int numberOfFragmentedFreeBytes;
        private Long rightMost = null;

        Header(long offset, int index) throws IOException {
            BTreePage.this.raf.seek(offset);
            if(DATABASE_HEADER == null || index == 0){
                byte[] bytes = new byte[100];
                raf.readFully(bytes, 0, bytes.length);
                DATABASE_HEADER = new DatabaseHeader(bytes);
            }
            this.offset = offset;
            this.index = index;
            this.flag = Byte.toUnsignedInt(raf.readByte());
            this.freeBlockStart = Short.toUnsignedInt(raf.readShort());
            this.numberOfCells = Short.toUnsignedInt(raf.readShort());
            this.startOfCellContent = Short.toUnsignedInt(raf.readShort());
            this.numberOfFragmentedFreeBytes = Byte.toUnsignedInt(raf.readByte());
           //
            if (flag == 0x02 || flag == 0x05) {
                rightMost = Integer.toUnsignedLong(raf.readInt());
            }
            this.endOffset = raf.getFilePointer();
           // raf.seek(offset);
        }


        public long getOffset() {
            return offset;
        }

        public long getEndOffset() {
            return endOffset;
        }

        public int getIndex() {
            return index;
        }

        public int getFlag() {
            return flag;
        }

        public int getFreeBlockStart() {
            return freeBlockStart;
        }

        public int getNumberOfCells() {
            return numberOfCells;
        }

        public int getStartOfCellContent() {
            return startOfCellContent;
        }

        public int getNumberOfFragmentedFreeBytes() {
            return numberOfFragmentedFreeBytes;
        }

        public Long getRightMost() {
            return rightMost;
        }

        @Override
        public String toString() {
            return "Header{" +
                    "offset=" + offset +
                    ", endOffset=" + endOffset +
                    ", index=" + index +
                    ", flag=" + flag +
                    ", freeBlockStart=" + freeBlockStart +
                    ", numberOfCells=" + numberOfCells +
                    ", startOfCellContent=" + startOfCellContent +
                    ", numberOfFragmentedFreeBytes=" + numberOfFragmentedFreeBytes +
                    ", rightMost=" + rightMost +
                    '}';
        }
    }

    private final long offset;
    private final Header header;
    private final List<Cell> cells = new LinkedList<>();
    private final BTreePage rightMost;
    private final RandomAccessFile raf;
    private final BTreePage parent;
    private final int index;

    //todo this needs to factor in the first page
    public BTreePage(long offset, int index, RandomAccessFile file, BTreePage parent) {
        this.index = index;
        this.parent = parent;
        this.offset = offset;
        this.raf = file;
        try {
            this.raf.seek(offset);
            this.header = new Header(offset, index);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        if(header.rightMost != null){
            long rightMostOffset = (header.rightMost - 1) * BTreePage.Header.DATABASE_HEADER.getPageSize();
            this.rightMost = new BTreePage(rightMostOffset, index + 1, file, this);
        }else{
            this.rightMost = null;
        }

        try {
            initializeCells();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    public boolean isLeaf() {
        return this.rightMost == null;
    }

    public BTreePage(String databaseFilePath) throws FileNotFoundException {
        this(0, 0, new RandomAccessFile(databaseFilePath, "rw"), null);
    }

    public BTreePage(RandomAccessFile raf){
        this(0, 0, raf, null);
    }

    public long getOffset() {
        return offset;
    }

    public Header getHeader() {
        return header;
    }

    public List<Cell> getCells() {
        return cells;
    }

    public BTreePage getRightMost() {
        return rightMost;
    }

    public RandomAccessFile getRaf() {
        return raf;
    }

    public BTreePage getParent() {
        return parent;
    }

    public int getIndex() {
        return index;
    }

    private void initializeCells() throws IOException {
        raf.seek(header.endOffset);
        switch (header.flag) {
            case 0x02:
                initializeInteriorIndexCells();
                break;
            case 0x05:
                initializeInteriorCells();
                break;
            case 0x0a:
                initializeLeafIndexCells();
                break;
            case 0x0d:
                initializeLeafCells();
                break;
        }
    }

    private void initializeLeafCells() throws IOException {
        for(int i = 0; i < header.numberOfCells; i++){
            long offset = Short.toUnsignedLong(raf.readShort());
            cells.add(new LeafCell(offset + this.offset, this));
        }
    }

    private void initializeLeafIndexCells() throws IOException {
        for(int i = 0; i < header.numberOfCells; i++){
            long cellOffset = Short.toUnsignedLong(raf.readShort());
            cells.add(new IndexLeafCell(cellOffset + offset, this));
        }
    }

    private void initializeInteriorCells() throws IOException {
        for(int i = 0; i < header.numberOfCells; i++){
            long cellOffset = Short.toUnsignedLong(raf.readShort());
            cells.add(new InteriorCell(cellOffset + offset, this));
        }
    }

    private void initializeInteriorIndexCells() throws IOException {
        for(int i = 0; i < header.numberOfCells; i++){
            long cellOffset = Short.toUnsignedLong(raf.readShort());
            cells.add(new IndexInteriorCell(cellOffset + offset, this));
        }
    }


}
