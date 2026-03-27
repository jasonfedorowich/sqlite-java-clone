package sql.tokens;

public class StringToken extends Token {

    private final String value;

    public StringToken(String value){
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
