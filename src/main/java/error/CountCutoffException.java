package error;

public class CountCutoffException extends RuntimeException {
    private final long count;
    public CountCutoffException(long count) {
        this.count = count;
    }
    public long getCount() {
        return count;
    }
}
