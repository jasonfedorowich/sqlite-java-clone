package tree.type;

public class DataString extends Data {
    private final String data;
    public DataString(byte[] data) {
        super(DataType.STRING);
        StringBuilder sb = new StringBuilder();
        for (byte b : data) {
            sb.append((char) b);
        }
        this.data = sb.toString();
    }

    public String getData() {
        return data;
    }

    @Override
    public Object getObject() {
        return data;
    }
}
