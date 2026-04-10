package sql.data;

import tree.type.Data;

import java.util.List;

public class Row {

    private final List<Data> data;
    private final Schema schema;
    public Row(List<Data> data, Schema schema) {
        this.data = data;
        this.schema = schema;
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
