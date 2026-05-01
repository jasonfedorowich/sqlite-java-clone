package sql.data;

import tree.page.BTreePage;
import tree.type.Data;
import tree.type.DataByte;

import java.util.ArrayList;
import java.util.List;

public class Index {
    private DataByte rootPage;
    private Object tableName;
    private Object indexName;
    private List<Object> columns = new ArrayList<>();
    private Data.BTree<Data.IndexKey> btree;

    public void setPage(DataByte rootPage) {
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

    public DataByte getRootPage() {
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

    public Data.BTree<Data.IndexKey> getBtree() {
        return btree;
    }

    public void setBtree(Data.BTree<Data.IndexKey> btree) {
        this.btree = btree;
    }
}
