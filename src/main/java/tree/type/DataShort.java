package tree.type;

public class DataShort extends Data {
    private final Short value;
    public DataShort(short value) {
        super(DataType.SHORT);
        this.value = value;
    }

    @Override
    public Object getObject() {
        return value;
    }
}
