package tree.type;

public class DataShort extends Data {
    private final short value;
    public DataShort(short value) {
        super(DataType.SHORT);
        this.value = value;
    }
}
