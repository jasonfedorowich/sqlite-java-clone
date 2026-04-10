package sql.expression;

import sql.SQLInterpreter;
import sql.tokens.Token;

public class LiteralExpression implements Expression {

    private final Token token;
    public LiteralExpression(Token token) {
        this.token = token;
    }

    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitLiteralExpr(this);
    }


    public Token getToken() {
        return token;
    }
}
