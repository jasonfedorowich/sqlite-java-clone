package sql.statement;

import sql.SQLInterpreter;
import sql.expression.Expression;

import java.util.ArrayList;
import java.util.List;

public class CreateIndexStatement implements Statement {

    private final Expression nameExpression;
    private final List<Expression> columns = new ArrayList<>();
    private Expression tableName;
    public CreateIndexStatement(Expression name) {
        this.nameExpression = name;
    }

    public void add(Expression column) {
        columns.add(column);
    }


    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitCreateIndexStatement(this);
    }

    public void addTable(Expression expression) {
        this.tableName = expression;
    }

    public Expression getNameExpression() {
        return nameExpression;
    }

    public List<Expression> getColumns() {
        return columns;
    }

    public Expression getTableName() {
        return tableName;
    }
}
