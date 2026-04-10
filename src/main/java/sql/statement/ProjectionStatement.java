package sql.statement;

import sql.SQLInterpreter;

import java.util.ArrayList;
import java.util.List;

public class ProjectionStatement implements Statement {
    private final List<Statement> statements = new ArrayList<>();

    public ProjectionStatement(Statement statement) {
        statements.add(statement);
    }

    public void add(Statement statement) {
        this.statements.add(statement);
    }

    public List<Statement> getStatements() {
        return statements;
    }

    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitProjectionStatement(this);
    }
}
