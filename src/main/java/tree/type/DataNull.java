package tree.type;

public class DataNull extends Data{

    public DataNull() {
        super(DataType.NULL);
    }

    @Override
    public Object getObject() {
        return null;
    }
}
