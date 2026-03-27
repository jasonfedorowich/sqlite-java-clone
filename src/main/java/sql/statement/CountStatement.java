package sql.statement;

import sql.tokens.StringToken;
import sql.tokens.Token;

public class CountStatement implements Statement {

    private Token token;
    public CountStatement(Token token) {
        this.token = token;
    }
    public String getTable(){
        return ((StringToken)token).getValue();
    }
}
