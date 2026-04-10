package tree.type;

public class DataInteger extends Data {

    private Integer value;

    public DataInteger(int value) {
        super(DataType.INTEGER);
        this.value = value;
    }

    @Override
    public Object getObject() {
        return value;
    }
}
