package sql.env;

import sql.SQLInterpreter;
import sql.SQLParser;
import sql.data.DatabaseMeta;
import sql.data.Row;
import sql.data.Schema;
import sql.data.Table;
import sql.statement.Statement;
import sql.tokens.Token;
import tree.cell.Cell;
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

    public Object get(Token token) {
        return null;
    }

    public void move(Object tableName) {
        String name = (String) tableName;
        if(!metaMap.containsKey(name)) throw new RuntimeException("Table " + name + " not found");
        DatabaseMeta meta = metaMap.get(name);
        page = meta.getPage();
        schema = meta.getTable().makeSchema();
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
        });
    }
}
