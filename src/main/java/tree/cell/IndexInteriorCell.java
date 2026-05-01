package tree.cell;

import tree.page.BTreePage;
import utils.VarInt;

public class IndexInteriorCell extends Cell{

    private long leftChild;
    private long sizeOfRecord;
    private Record record;
    public IndexInteriorCell(long offset, BTreePage bTreePage) {
        super(CellType.INDEX_INTERIOR, bTreePage, offset);
        try{
            long fp = this.thisBTreePage.getRaf().getFilePointer();
            readInteriorCellMeta();
            record = new Record(this.thisBTreePage.getRaf().getFilePointer(), this.thisBTreePage, sizeOfRecord);
            this.thisBTreePage.getRaf().seek(fp);
        }catch (Exception e){
            throw new RuntimeException(e);
        }

    }

    private void readInteriorCellMeta() {
        try{
            this.thisBTreePage.getRaf().seek(this.offset);
            leftChild = Integer.toUnsignedLong(this.thisBTreePage.getRaf().readInt());
            sizeOfRecord = VarInt.readLong(this.thisBTreePage.getRaf()).getKey();
        }catch(Exception e){
            throw new RuntimeException(e);
        }

    }

    public Record getRecord() {
        return record;
    }

    public BTreePage getLeftChild() {
        long leftMost = (leftChild - 1) * BTreePage.Header.DATABASE_HEADER.getPageSize();
        return new BTreePage(leftMost, index + 1, this.thisBTreePage.getRaf(), this.thisBTreePage);
    }
}
