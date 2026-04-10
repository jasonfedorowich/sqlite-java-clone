package sql.expression;

import sql.SQLInterpreter;
import sql.tokens.Token;

public class BinaryExpression implements Expression {
    private Expression left;
    private Token.Type operator;
    private Expression right;

    public BinaryExpression(Expression left, Token.Type operator, Expression right) {
        this.left = left;
        this.operator = operator;
        this.right = right;

    }

    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitBinaryExpr(this);
    }

    public Expression getLeft() {
        return left;
    }

    public Token.Type getOperator() {
        return operator;
    }

    public Expression getRight() {
        return right;
    }
}
