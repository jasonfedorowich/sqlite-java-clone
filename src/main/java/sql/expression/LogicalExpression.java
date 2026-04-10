package sql.expression;

import sql.SQLInterpreter;
import sql.tokens.Token;

public class LogicalExpression implements Expression {

    private final Expression left;
    private final Expression right;
    private final Token.Type type;

    public LogicalExpression(Expression left, Token.Type type, Expression right) {
        this.left = left;
        this.right = right;
        this.type = type;
    }

    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitLogicalExpr(this);
    }

    public Expression getLeft() {
        return left;
    }

    public Expression getRight() {
        return right;
    }

    public Token.Type getType() {
        return type;
    }
}
