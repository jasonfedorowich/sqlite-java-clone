package sql.statement;

import sql.SQLInterpreter;

public class SelectStatement implements Statement {

    private final Statement projection;
    private final Statement tables;
    private final Statement where;

    public SelectStatement(Statement projection, Statement tables, Statement where) {
        this.projection = projection;
        this.tables = tables;
        this.where = where;
    }

    public Statement getWhere() {
        return where;
    }

    public Statement getTables() {
        return tables;
    }

    public Statement getProjection() {
        return projection;
    }

    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitSelectStatement(this);
    }
}
