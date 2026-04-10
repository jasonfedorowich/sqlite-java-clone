package sql.data;

import java.util.ArrayList;
import java.util.List;

public class Table {
    private final String name;
    private final List<Column> columns = new ArrayList<>();
    public Table(String name) {
        this.name = name;
    }

    public void addColumn(Column column) {
        columns.add(column);
    }

    public Schema makeSchema() {
        return new Schema(columns);
    }
}
