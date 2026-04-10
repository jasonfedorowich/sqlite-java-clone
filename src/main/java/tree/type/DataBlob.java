package tree.type;

public class DataBlob extends Data {
    private final byte[] data;
    public DataBlob(byte[] data) {
        super(DataType.BLOB);
        this.data = data;
    }

    @Override
    public Object getObject() {
        return data;
    }
}
