package sql.data;

import tree.type.Data;
import tree.type.DataLong;

import java.util.List;

public class Row {

    private final List<Data> data;
    private final Schema schema;
    public Row(List<Data> data, long rowId, Schema schema) {
        this.data = data;
        this.schema = schema;
        if(schema.containsKey("id")){
            data.set(schema.toIndex("id"), new DataLong(rowId));
        }
    }

    public Object get(Object object) {
        return data.get(schema.toIndex(object)).getObject();
    }

    public List<Data> getData() {
        return data;
    }
    public Schema getSchema() {
        return schema;
    }
}
