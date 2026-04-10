package tree.type;

public class DataByte extends Data {
    private final byte value;
    public DataByte(byte b) {
        super(DataType.BYTE);
        this.value = b;
    }

    public byte getValue() {
        return value;
    }

    @Override
    public Object getObject() {
        return value;
    }
}
