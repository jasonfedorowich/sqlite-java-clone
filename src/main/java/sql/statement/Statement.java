package sql.statement;

import sql.SQLInterpreter;

public interface Statement {

    Object visit(SQLInterpreter sqlInterpreter);

}
