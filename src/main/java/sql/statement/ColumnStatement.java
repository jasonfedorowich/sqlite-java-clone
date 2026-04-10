package sql.statement;

import sql.SQLInterpreter;

import java.util.ArrayList;
import java.util.List;

public class ColumnStatement implements Statement {

    private final Statement nameStatement;

    private final List<Statement> metadataStatements = new ArrayList<>();

    public ColumnStatement(Statement statement) {
        this.nameStatement = statement;
    }

    public void add(Statement statement) {
        metadataStatements.add(statement);
    }

    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitColStatement(this);
    }

    public Statement getNameStatement() {
        return nameStatement;
    }

    public List<Statement> getMetadataStatements() {
        return metadataStatements;
    }
}
