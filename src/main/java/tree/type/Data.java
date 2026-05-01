package tree.type;

import tree.cell.*;
import tree.page.BTreePage;
import utils.Pair;
import utils.VarInt;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;

public abstract class Data {

    public static class DataParser{

        public List<Data> parse(RandomAccessFile raf, long size) {
            List<Long> serials = new ArrayList<>();
            Pair<Long, Long> sizeHeader = VarInt.readLong(raf);
            long remaining = sizeHeader.getKey() - sizeHeader.getValue();
            while(remaining > 0) {
                Pair<Long, Long> serial = VarInt.readLong(raf);
                serials.add(serial.getKey());
                remaining -= serial.getValue();
            }
            return readSerials(serials, raf);
        }

        private List<Data> readSerials(List<Long> serials, RandomAccessFile raf) {
            List<Data> data = new ArrayList<>();
            for(Long serial : serials) {
                switch(serial.intValue()) {
                    case 0:
                        data.add(new DataNull());
                        break;
                    case 1:
                        data.add(readByte(raf));
                        break;
                    case 2:
                        data.add(readShort(raf));
                        break;
                    case 3:
                        data.add(read24Bit(raf));
                        break;
                    case 4:
                        data.add(readInt(raf));
                        break;
                    case 5:
                        data.add(read48Bit(raf));
                        break;
                    case 6:
                        data.add(readLong(raf));
                        break;
                    case 7:
                        data.add(readDouble(raf));
                        break;
                    case 8:
                        data.add(new DataInteger(0));
                        break;
                    case 9:
                        data.add(new DataInteger(1));
                        break;
                    case 10, 11:
                        break;
                    default:
                        if(serial.intValue() >= 12 && serial.intValue() % 2 == 0) {
                            data.add(readBlob(raf, serial.intValue()));
                        }else if(serial.intValue() % 2 != 0 && serial.intValue() >= 13) {
                            data.add(readString(raf, serial.intValue()));
                        }
                        break;
                }

            }

            return data;
        }

        private Data readString(RandomAccessFile raf, int n) {
            int length = (n - 13) / 2;
            byte[] data = new byte[length];
            try {
                raf.readFully(data, 0, length);
                return new DataString(data);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        private Data readBlob(RandomAccessFile raf, int n) {
            int length = (n - 12) / 12;
            byte[] data = new byte[length];
            try {
                raf.readFully(data, 0, length);
                return new DataBlob(data);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }

        private Data readDouble(RandomAccessFile raf) {
            try {
                return new DataDouble(raf.readDouble());
            }catch(IOException e) {
                throw new RuntimeException(e);
            }
        }

        private Data readLong(RandomAccessFile raf) {
            try {
                return new DataLong(raf.readLong());
            }catch(IOException e) {
                throw new RuntimeException(e);
            }
        }

        private Data read48Bit(RandomAccessFile raf) {
            byte[] bytes = new byte[6];
            try{
                raf.readFully(bytes, 0, 6);
                long value = bytes[0] & 0xFF;
                value = (value << 8) + (bytes[1] & 0xFF);
                value = (value << 8) + (bytes[2] & 0xFF);
                value = (value << 8) + (bytes[3] & 0xFF);
                value = (value << 8) + (bytes[4] & 0xFF);
                value = (value << 8) + (bytes[5] & 0xFF);
                return new DataLong(value);
            }catch (IOException e){
                throw new RuntimeException(e);
            }
        }

        private Data readInt(RandomAccessFile raf) {
            try {
                return new DataInteger(raf.readInt());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        private Data read24Bit(RandomAccessFile raf) {
            byte[] bytes = new byte[3];
            try {
                raf.readFully(bytes, 0, 3);
                int value = bytes[0] & 0xFF;
                value = (value << 8) + (bytes[1] & 0xFF);
                value = (value << 8) + (bytes[2] & 0xFF);
                return new DataInteger(value);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }

        private Data readShort(RandomAccessFile raf) {
            try {
                return new DataShort(raf.readShort());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }


        private Data readByte(RandomAccessFile raf) {
            try {
                return new DataByte(raf.readByte());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }




    public enum DataType{
        STRING,
        DOUBLE,
        INTEGER,
        LONG,
        NULL,
        BYTE,
        BLOB,
        SHORT
    }
    private final DataType type;

    Data(DataType type){
        this.type = type;
    }

    public abstract Object getObject();


    public static DataString getString(Data data){
        assert data.type == DataType.STRING;
        return (DataString)data;
    }
    public static DataDouble getDouble(Data data){
        assert data.type == DataType.DOUBLE;
        return (DataDouble)data;
    }
    public static DataInteger getInteger(Data data){
        assert data.type == DataType.INTEGER;
        return (DataInteger)data;
    }
    public static DataLong getLong(Data data){
        assert data.type == DataType.LONG;
        return (DataLong)data;
    }
    public static DataByte getByte(Data data){
        assert data.type == DataType.BYTE;
        return (DataByte)data;
    }

    public static Long getAsLong(Data data){
        if(data.type == DataType.LONG){
            return (Long)data.getObject();
        }else if(data.type == DataType.SHORT){
            return Long.valueOf((short)data.getObject());
        }
        else if(data.type == DataType.BYTE){
            return Long.valueOf((byte)data.getObject());
        }else{
            return Long.valueOf((int)data.getObject());
        }
    }
    public static DataBlob getBlob(Data data){
        assert data.type == DataType.BLOB;
        return (DataBlob)data;
    }
    public static DataShort getShort(Data data){
        assert data.type == DataType.SHORT;
        return (DataShort)data;
    }

    public static class DataElement{
        private final List<Data> data;
        private final long rowId;
        public DataElement(List<Data> data, long rowId) {
            this.data = data;
            this.rowId = rowId;
        }
        public List<Data> getData() {
            return data;
        }
        public long getRowId() {
            return rowId;
        }
    }

    public static class IndexKey {
        private List<Data> data = null;
        private Object rowId = null;
        private Cell.Record record;
        public IndexKey(Cell.Record record) {
            this.record = record;
        }

        public Object getValue(){
            if(data == null){
                read();
            }
            return data.getFirst().getObject();
        }

        public Object getRowId(){
            if(data == null){
                read();
            }
            return rowId;
        }

        private void read(){
            data = record.read();
            Number number = (Number)data.getLast().getObject();
            rowId = number.longValue();
        }

//        @Override
//        public String toString() {
//            return "IndexKey{" +
//                    "data=" + data.getFirst().getObject() +
//                    ", rowId=" + rowId +
//                    '}';
//        }
    }

    public static class RowKey{
        private Object rowId;
        private Cell cell;
        public RowKey(Object rowId, Cell cell) {
            this.cell = cell;
            this.rowId = rowId;
        }

        public RowKey(Object rowId) {
            this.rowId = rowId;
        }

        public Object getRowId() {
            return rowId;
        }
        public Cell getCell() {
            return cell;
        }

    }

    public static class BTree<T>{
        private List<T> keys;
        private List<BTree<T>> children;
        private boolean isLeaf;

        public BTree(BTree<T> right, List<T> keys, List<BTree<T>> children) {
            if(right == null){
                isLeaf = true;
            }else {
                isLeaf = false;
            }
            this.keys = keys;
            this.children = children;
            this.children.add(right);
        }

        public List<T> getKeys() {
            return keys;
        }

        public List<BTree<T>> getChildren() {
            return children;
        }

        public boolean isLeaf() {
            return isLeaf;
        }
    }


    public static List<DataElement> getAllData(BTreePage page){
        List<DataElement> list = new ArrayList<>();
        if(page.getRightMost() != null){
            list.addAll(getAllData(page.getRightMost()));
        }
        for(Cell cell : page.getCells()){
            if(cell instanceof InteriorCell interiorCell){
                list.addAll(getAllData(interiorCell.getLeftChild()));
            }else if(cell instanceof LeafCell leafCell){
                List<Data> data = leafCell.getRecord().read();
                list.add(new DataElement(data, leafCell.getRowId()));
            }
        }
        return list;
    }


    public static BTree<IndexKey> readTree(BTreePage page){
        BTree<IndexKey> right = null;

        if(page.getRightMost() != null){
            right = readTree(page.getRightMost());
        }
        List<BTree<IndexKey>> children = new ArrayList<>(page.getCells().size() + 1);
        List<IndexKey> keys = new ArrayList<>(page.getCells().size() + 1);
        for(Cell cell : page.getCells()){
            if(cell instanceof IndexInteriorCell indexInteriorCell){
                keys.add(new IndexKey(indexInteriorCell.getRecord()));
                children.add(readTree(indexInteriorCell.getLeftChild()));
            }else if(cell instanceof IndexLeafCell indexLeafCell){
                keys.add(new IndexKey(indexLeafCell.getRecord()));
            }
        }

        return new BTree<>(right, keys, children);
    }

    //todo combine functions
    public static BTree<RowKey> readRowTree(BTreePage page){
        BTree<RowKey> right = null;
        if(page.getRightMost() != null){
            right = readRowTree(page.getRightMost());
        }
        List<BTree<RowKey>> children = new ArrayList<>(page.getCells().size() + 1);
        List<RowKey> keys = new ArrayList<>(page.getCells().size() + 1);
        for(Cell cell : page.getCells()){
            if(cell instanceof InteriorCell interiorCell){
                keys.add(new RowKey(interiorCell.getRowId()));
                children.add(readRowTree(interiorCell.getLeftChild()));
            }else if(cell instanceof LeafCell leafCell){
                keys.add(new RowKey(leafCell.getRowId(), leafCell));
            }
        }

        return new BTree<>(right, keys, children);
    }



}
