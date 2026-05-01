package tree.cell;

import tree.page.BTreePage;
import utils.VarInt;

import java.io.IOException;

public class IndexLeafCell extends Cell{

    private long sizeOfRecord;
    private Record record;

    public IndexLeafCell(long l, BTreePage bTreePage) {
        super(CellType.INDEX_LEAF, bTreePage, l);
        try {
            long fp = this.thisBTreePage.getRaf().getFilePointer();
            readIndexLeadCellMeta();
            record = new Record(this.thisBTreePage.getRaf().getFilePointer(), this.thisBTreePage, sizeOfRecord);
            this.thisBTreePage.getRaf().seek(fp);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private void readIndexLeadCellMeta() {
        try{
            this.thisBTreePage.getRaf().seek(this.offset);
            sizeOfRecord = VarInt.readLong(this.thisBTreePage.getRaf()).getKey();
        }catch(Exception e){
            throw new RuntimeException(e);
        }

    }

    public Record getRecord() {
        return record;
    }
}
