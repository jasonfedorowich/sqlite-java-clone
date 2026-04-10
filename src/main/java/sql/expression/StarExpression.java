package sql.expression;

import sql.SQLInterpreter;
import sql.tokens.Token;

public class StarExpression implements Expression {
    public StarExpression(Token token) {
    }

    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitStarExpression(this);
    }
}
