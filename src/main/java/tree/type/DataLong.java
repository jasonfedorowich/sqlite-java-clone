package tree.type;

public class DataLong extends Data {
    private final long value;
    public DataLong(long value) {
        super(DataType.LONG);
        this.value = value;
    }
}
