package sql.data;

import tree.page.BTreePage;
import tree.type.Data;

import java.util.List;

public class DatabaseMeta {

    private final BTreePage page;
    private final List<Data> data;
    private Table table;
    private Index index;

    public DatabaseMeta(BTreePage page, List<Data> data) {
        this.page = page;
        this.data = data;
    }

    public BTreePage getPage() {
        return page;
    }

    public List<Data> getData() {
        return data;
    }

    public Table getTable() {
        return table;
    }

    public void setTable(Table table) {
        this.table = table;
    }

    public void setIndex(Index index) {
        this.index = index;
    }

    public Index getIndex() {
        return index;
    }
}
