package sql.statement;

import sql.SQLInterpreter;
import sql.expression.Expression;

public class CountStatement implements Statement {
    private Expression nested;
    public CountStatement(Expression nested) {
        this.nested = nested;
    }

    public Expression getNested() {
        return nested;
    }

    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitCountStatement(this);
    }
}
