package tree.type;

public class DataLong extends Data {
    private final Long value;
    public DataLong(long value) {
        super(DataType.LONG);
        this.value = value;
    }

    @Override
    public Object getObject() {
        return value;
    }
}
