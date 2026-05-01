package sql.env;

import sql.SQLInterpreter;
import sql.SQLParser;
import sql.data.*;
import sql.expression.BinaryExpression;
import sql.expression.IdentifierExpression;
import sql.expression.LiteralExpression;
import sql.statement.Statement;
import sql.tokens.Token;
import tree.cell.LeafCell;
import tree.page.BTreePage;
import tree.type.Data;
import tree.type.DataByte;
import tree.type.DataString;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Cursor {

    private final Map<String, DatabaseMeta> metaMap;
    private final BTreePage root;
    private SQLInterpreter sqlInterpreter;
    private BTreePage page;
    private Schema schema;
    private DatabaseMeta tableMeta;


    public Cursor(BTreePage root) {
        metaMap = new HashMap<>();
        root.getCells().forEach(cell -> {
            LeafCell leafCell = LeafCell.castLeaf(cell);
            List<Data> data = leafCell.getRecord().read();
            DataString dataString = Data.getString(data.get(0));
            if(dataString.getData().equals("table")){
                DataString name = Data.getString(data.get(1));
                DataByte rootPage = Data.getByte(data.get(3));
                if(!name.getData().contains("sqlite_")){
                    metaMap.put(name.getData(),
                            new DatabaseMeta(new BTreePage(BTreePage.Header.DATABASE_HEADER.getPageSize() * (rootPage.getValue() - 1), 1, root.getRaf(), null), data));
                }
            }
        });
        this.root = root;
    }

    public void attach(SQLInterpreter sqlInterpreter) {
        this.sqlInterpreter = sqlInterpreter;
    }

    public void put(String name, Table table) {
        if(metaMap.containsKey(name)) {
            metaMap.get(name).setTable(table);
        }else throw new RuntimeException("Table " + name + " not found");
    }

    private void put(String tableName, Index index) {
        if(metaMap.containsKey(tableName)) {
            metaMap.get(tableName).setIndex(index);
        }else throw new RuntimeException("Table " + tableName + " not found");
    }

    public Index getMatch(Statement cond) {
        if(this.tableMeta != null && this.tableMeta.getIndex() != null) {
            IndexChecker indexChecker = new IndexChecker();
            indexChecker.evaluate(cond);
            List<Object> statementColumns = indexChecker.columns;
            if(isMatch(statementColumns, this.tableMeta.getIndex())){
                return this.tableMeta.getIndex();
            }
        }
        return null;
    }

    private boolean isMatch(List<Object> statementColumns, Index index) {
        for(int i = 0; i < statementColumns.size(); i++) {
            if(!statementColumns.get(i).equals(index.getColumns().get(i))){
                return false;
            }
        }
        return true;
    }

    public void move(Object tableName) {
        String name = (String) tableName;
        if(!metaMap.containsKey(name)) throw new RuntimeException("Table " + name + " not found");
        this.tableMeta = metaMap.get(name);
        page = tableMeta.getPage();
        schema = tableMeta.getTable().makeSchema();
    }

    public List<Row> rows() {
        List<Data.DataElement> data = Data.getAllData(page);
        List<Row> rows = new ArrayList<>();
        for(Data.DataElement de : data) {
            rows.add(new Row(de.getData(), de.getRowId(), schema));
        }
        return rows;
    }

    public void init() {
        root.getCells().forEach(cell -> {
            LeafCell leafCell = LeafCell.castLeaf(cell);
            List<Data> data = leafCell.getRecord().read();
            DataString dataString = Data.getString(data.get(0));
            if(dataString.getData().equals("table")){
                DataString name = Data.getString(data.get(1));
                if(!name.getData().contains("sqlite_")){
                    DataString sql = Data.getString(data.get(4));
                    SQLParser parser = new SQLParser(sql.getData());
                    Statement statement = parser.parse();
                    Table table = (Table) sqlInterpreter.evaluate(statement);
                    this.put(name.getData(), table);
                }
            }

            if(dataString.getData().equals("index")){
                DataString name = Data.getString(data.get(1));
                DataString tableName = Data.getString(data.get(2));
                System.out.println("Index found!");
                if(!name.getData().contains("sqlite_")){
                    System.out.println("Building index for table: " + tableName.getData());
                    DataString sql = Data.getString(data.get(4));
                    SQLParser parser = new SQLParser(sql.getData());
                    Statement statement = parser.parse();
                    Index index = (Index)sqlInterpreter.evaluate(statement);
                    Long rootPage = Data.getAsLong(data.get(3));
                    index.setPage(rootPage);
                    System.out.println("Getting page for index");
                    BTreePage child = new BTreePage(BTreePage.Header.DATABASE_HEADER.getPageSize() * (rootPage - 1), 1, root.getRaf(), null);
                    System.out.println("Building btree for table: " + tableName.getObject());
                 //   Data.BTree<Data.IndexKey> tree = Data.readTree(child);
                    System.out.println("Finished building btree for table: " + tableName.getObject());
                    index.setBtree(child);
                    this.put(tableName.getData(), index);
                }
            }
        });


    }

    public BTreePage getPage() {
        return page;
    }

    public Schema getSchema() {
        return schema;
    }

    static class IndexChecker extends SQLInterpreter {
        private List<Object> columns = new ArrayList<>();

        public IndexChecker() {

        }

        public Object evaluate(Statement statement){
            return statement.visit(this);
        }

        @Override
        public Object visitBinaryExpr(BinaryExpression binaryExpression) {
            //todo need to expand this
            Object left = evaluate(binaryExpression.getLeft());
            Object right = evaluate(binaryExpression.getRight());
            return left;
        }

        @Override
        public Object visitIdentifierExpression(IdentifierExpression identifierExpression) {
            columns.add(identifierExpression.getToken().getObject());
            return identifierExpression.getToken().getObject();
        }
    }



}
