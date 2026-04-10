package sql.statement;


import sql.SQLInterpreter;
import sql.expression.Expression;

public class ExpressionStatement implements Statement {
    private Expression expression;

    public ExpressionStatement(Expression expression) {
        this.expression = expression;
    }

    public Expression getExpression() {
        return expression;
    }

    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitExpressionStatement(this);
    }
}
