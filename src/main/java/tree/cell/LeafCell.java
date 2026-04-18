package tree.cell;

import utils.VarInt;
import tree.page.BTreePage;

import java.io.IOException;

public class LeafCell extends Cell {

    private long sizeOfRecord;
    private long rowId;
    private final Record record;
    public LeafCell(long l, BTreePage bTreePage) {
        super(CellType.LEAF, bTreePage, l);
        try {
            long fp = this.thisBTreePage.getRaf().getFilePointer();
            readLeafCellMeta();
            record = new Record(this.thisBTreePage.getRaf().getFilePointer(), this.thisBTreePage, sizeOfRecord, rowId);
            this.thisBTreePage.getRaf().seek(fp);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void readLeafCellMeta() {
        try{
            this.thisBTreePage.getRaf().seek(this.offset);
            sizeOfRecord = VarInt.readLong(this.thisBTreePage.getRaf()).getKey();
            rowId = VarInt.readLong(this.thisBTreePage.getRaf()).getKey();
        }catch(Exception e){
            throw new RuntimeException(e);
        }

    }

    public Record getRecord() {
        return record;
    }

    public long getRowId() {
        return rowId;
    }

    public long getSizeOfRecord() {
        return sizeOfRecord;
    }
}
