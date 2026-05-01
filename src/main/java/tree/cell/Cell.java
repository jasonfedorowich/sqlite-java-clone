package tree.cell;

import tree.page.BTreePage;
import tree.type.Data;

import java.io.IOException;
import java.util.List;

public abstract class Cell {

    public static class Record {
        private final BTreePage thisBTreePage;
        private final long offset;
        private final long size;

        private List<Data> data = null;

        Record(long offset, BTreePage thisBTreePage, long size) {
            this.offset = offset;
            this.thisBTreePage = thisBTreePage;
            this.size = size;
        }

        public List<Data> read(){
            if(data == null){
                try {
                    this.thisBTreePage.getRaf().seek(offset);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                data = new Data.DataParser().parse(this.thisBTreePage.getRaf(), size);
            }
            return data;

        }


    }

   public enum CellType{
        INDEX_INTERIOR,
        INDEX_LEAF,
        LEAF,
        INTERIOR
    }

    protected final CellType type;
    protected final BTreePage thisBTreePage;
    protected final long offset;
    protected final int index;
    protected BTreePage leftMostBTreePage = null;

    Cell(CellType cellType, BTreePage thisBTreePage, long offset) {
        this.type = cellType;
        this.thisBTreePage = thisBTreePage;
        this.offset = offset;
        this.index = thisBTreePage.getIndex();
    }

    public static LeafCell castLeaf(Cell cell) {
        assert cell.type == CellType.LEAF;
        return (LeafCell) cell;
    }

    public static IndexInteriorCell castIndex(Cell cell){
        assert cell.type == CellType.INDEX_INTERIOR;
        return (IndexInteriorCell) cell;
    }

    public static IndexLeafCell castIndexLeaf(Cell cell){
        assert cell.type == CellType.INDEX_LEAF;
        return (IndexLeafCell) cell;
    }

    public static InteriorCell castInterior(Cell cell){
        assert cell.type == CellType.INTERIOR;
        return (InteriorCell) cell;
    }



}
