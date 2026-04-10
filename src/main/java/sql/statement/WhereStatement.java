package sql.statement;

import sql.SQLInterpreter;
import sql.tokens.Token;

public class WhereStatement implements Statement {
    private final Token.Type type;
    private final Statement statement;
    public WhereStatement(Token.Type type, Statement statement) {
        this.type = type;
        this.statement = statement;
    }

    @Override
    public Object visit(SQLInterpreter sqlInterpreter) {
        return sqlInterpreter.visitWhereStatement(this);
    }

    public Statement getStatement() {
        return statement;
    }
}
