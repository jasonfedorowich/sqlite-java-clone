package tree.cell;

import tree.page.BTreePage;

public class InteriorCell extends Cell {
    public InteriorCell(long l, BTreePage bTreePage) {
        super(CellType.INTERIOR, bTreePage, l);
    }
}
