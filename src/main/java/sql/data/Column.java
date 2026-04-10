package sql.data;

import java.util.List;

public class Column {
    private final Object name;
    private final Object type;
    private final List<Object> options;
    public Column(Object name, Object type, List<Object> options) {
        this.name = name;
        this.type = type;
        this.options = options;
    }

    public Object getName() {
        return name;
    }
    public Object getType() {
        return type;
    }
}
