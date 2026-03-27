package sql;

import sql.statement.CountStatement;
import sql.statement.Statement;
import sql.tokens.Token;
import sql.tokens.Tokenizer;

import java.util.List;

public class SQLParser {

    private final List<Token> tokens;

    public SQLParser(String sql) {
        Tokenizer tokenizer = new Tokenizer(sql);
        this.tokens = tokenizer.parse();
    }

    public Statement parse() {
        return new CountStatement(tokens.getLast());
    }
    private void select() {

    }
}
