package sql.tokens;

public class Token {

    public enum Type {
        AND, OR, NOT, AS,
        WHERE,
        FROM,
        SELECT,
        INSERT,
        UPDATE,
        DELETE,
        TRUE,
        FALSE,
        STAR,
        LESS_THAN,
        GREATER_THAN,
        LESS_EQUAL,
        GREATER_EQUAL,
        EQUAL,
        NOT_EQUAL,
        BOOLEAN,
        INTEGER,
        STRING, VAR, OPEN, CLOSE, COUNT, COMMA, TABLE, CREATE, NULL, VARCHAR,
        IDENTIFIER, INDEX, ON,
    }

    private final Type type;
    private final Object object;

    public Token(Type type, Object object){
        this.type = type;
        this.object = object;
    }
    public Token(Type type){
        this.type = type;
        this.object = null;
    }


    public Type getType() {
        return type;
    }

    public Object getObject() {
        return object;
    }

    @Override
    public String toString() {
        return "Token{" +
                "type=" + type +
                ", object=" + object +
                '}';
    }
}
