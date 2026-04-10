package tree.type;

public class DataDouble extends Data {
    private final Double value;
    public DataDouble(double v) {
        super(DataType.DOUBLE);
        this.value = v;
    }

    @Override
    public Object getObject() {
        return value;
    }
}
