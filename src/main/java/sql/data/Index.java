package sql.data;

import tree.page.BTreePage;
import tree.type.Data;
import tree.type.DataByte;

import java.util.ArrayList;
import java.util.List;

public class Index {
    private Long rootPage;
    private Object tableName;
    private Object indexName;
    private List<Object> columns = new ArrayList<>();
    private BTreePage btree;

    public void setPage(Long rootPage) {
        this.rootPage = rootPage;
    }

    public void setName(Object name) {
        this.indexName = name;
    }

    public void setTableName(Object tableName) {
        this.tableName = tableName;
    }

    public void setColumn(Object column) {
        columns.add(column);
    }

    public Long getRootPage() {
        return rootPage;
    }

    public Object getTableName() {
        return tableName;
    }

    public Object getIndexName() {
        return indexName;
    }

    public List<Object> getColumns() {
        return columns;
    }

    public BTreePage getBtree() {
        return btree;
    }

    public void setBtree(BTreePage btree) {
        this.btree = btree;
    }
}
