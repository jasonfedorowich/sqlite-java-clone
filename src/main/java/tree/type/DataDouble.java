package tree.type;

public class DataDouble extends Data {
    private final double value;
    public DataDouble(double v) {
        super(DataType.DOUBLE);
        this.value = v;
    }
}
