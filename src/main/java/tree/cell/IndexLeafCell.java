package tree.cell;

import tree.page.BTreePage;

public class IndexLeafCell extends Cell{
    public IndexLeafCell(long l, BTreePage bTreePage) {
        super(CellType.INDEX_LEAF, bTreePage, l);
    }
}
