package sql.expression;

import sql.SQLInterpreter;
import sql.tokens.Token;

public class IdentifierExpression implements Expression {
    private final Token token;
    public IdentifierExpression(Token token) {
        this.token = token;
    }

    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitIdentifierExpression(this);
    }

    public Token getToken() {
        return token;
    }
}
