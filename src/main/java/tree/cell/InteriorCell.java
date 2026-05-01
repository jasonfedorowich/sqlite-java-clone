package tree.cell;

import tree.page.BTreePage;
import utils.VarInt;

import java.io.IOException;

public class InteriorCell extends Cell {
    private long leftChild;
    private long rowId;
    public InteriorCell(long l, BTreePage bTreePage) {
        super(CellType.INTERIOR, bTreePage, l);
        try {
            long fp = this.thisBTreePage.getRaf().getFilePointer();
            readInteriorCellMeta();
            this.thisBTreePage.getRaf().seek(fp);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private void readInteriorCellMeta() {
        try{
            this.thisBTreePage.getRaf().seek(this.offset);
            leftChild = Integer.toUnsignedLong(this.thisBTreePage.getRaf().readInt());
            rowId = VarInt.readLong(this.thisBTreePage.getRaf()).getKey();
        }catch(Exception e){
            throw new RuntimeException(e);
        }

    }

    public BTreePage getLeftChild() {
        long leftMost = (leftChild - 1) * BTreePage.Header.DATABASE_HEADER.getPageSize();
        return new BTreePage(leftMost, index + 1, this.thisBTreePage.getRaf(), this.thisBTreePage);
    }

    public long getRowId() {
        return rowId;
    }
}
