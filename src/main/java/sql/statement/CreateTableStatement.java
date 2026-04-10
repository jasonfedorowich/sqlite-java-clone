package sql.statement;

import sql.SQLInterpreter;
import sql.expression.Expression;

import java.util.ArrayList;
import java.util.List;

public class CreateTableStatement implements Statement {

    private final Expression tableName;
    private final List<Statement> columns = new ArrayList<>();

    public CreateTableStatement(Expression tableName) {
        this.tableName = tableName;
    }

    public void addColumn(Statement column){
        columns.add(column);
    }

    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitCreateTableStatement(this);
    }

    public Expression getTableName() {
        return tableName;
    }

    public List<Statement> getColumns() {
        return columns;
    }
}
