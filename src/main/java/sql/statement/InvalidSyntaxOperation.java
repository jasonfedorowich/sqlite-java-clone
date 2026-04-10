package sql.statement;

import sql.tokens.Token;

public class InvalidSyntaxOperation extends RuntimeException {

    public InvalidSyntaxOperation(int index, Token token) {
        super("Invalid syntax operation at index " + index + ": " + token);
    }
}
