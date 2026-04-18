package sql.data;

import tree.type.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class Result {
    private final List<Object> data = new ArrayList<>();
    public void addAll(Row currentRow) {
        for(Data rowData: currentRow.getData()){
            data.add(rowData.getObject());
        }
    }

    public Result add(Object value) {
        data.add(value);
        return this;
    }

    public String toString(){
        StringJoiner joiner = new StringJoiner("|");
        for(Object value: data){
            if(value == null){
                joiner.add("null");
            }else
                joiner.add(value.toString());
        }
        return joiner.toString();
    }
}
