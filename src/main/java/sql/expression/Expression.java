package sql.expression;

import sql.SQLInterpreter;

public interface Expression {

    Object visit(SQLInterpreter sqlInterpreter);

}
