package sql.tokens.type;

import sql.tokens.Token;

public class StringToken extends Token {

    private final String value;

    public StringToken(String value){
        super(Type.STRING);
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
