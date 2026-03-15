package tree.cell;

import tree.page.BTreePage;

public class IndexInteriorCell extends Cell{

    public IndexInteriorCell(long offset, BTreePage bTreePage) {
        super(CellType.INDEX_INTERIOR, bTreePage, offset);
    }
}
