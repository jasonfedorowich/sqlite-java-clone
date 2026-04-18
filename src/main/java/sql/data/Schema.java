package sql.data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Schema {
    private final Map<Object, Integer> columnNameToIndex = new HashMap<>();
    public Schema(List<Column> columns) {
        for (int i = 0; i < columns.size(); i++) {
            columnNameToIndex.put(columns.get(i).getName(), i);
        }
    }

    public int toIndex(Object object) {
        return columnNameToIndex.get(object);
    }

    public boolean containsKey(String key) {
        return columnNameToIndex.containsKey(key);
    }
}
