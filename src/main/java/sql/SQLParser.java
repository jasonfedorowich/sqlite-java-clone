package sql;

import sql.expression.*;
import sql.statement.*;
import sql.tokens.Token;
import sql.tokens.Tokenizer;

import java.util.List;

public class SQLParser {

    private final List<Token> tokens;
    private int index = 0;

    public SQLParser(String sql) {
        Tokenizer tokenizer = new Tokenizer(sql);
        this.tokens = tokenizer.tokenize();
    }

    public Statement parse() {
        if(match(Token.Type.SELECT))
            return selectStatement();
        else if(match(Token.Type.INSERT)){
            return insertStatement();
        }else if(match(Token.Type.UPDATE)){
            return updateStatement();
        }else if(match(Token.Type.DELETE)){
            return deleteStatement();
        }else if(match(Token.Type.CREATE)){
            return createStatement();
        }else if(match(Token.Type.COUNT)){
            return countStatement();
        }
        else{
            return expressionStatement();
        }
    }



    private Statement expressionStatement() {
        return new ExpressionStatement(expression());
    }

    private Statement deleteStatement() {
        return null;
    }

    private Statement updateStatement() {
        return null;
    }

    private Statement insertStatement() {
        return null;
    }

    private Statement countStatement() {
        expect(Token.Type.COUNT);
        expect(Token.Type.OPEN);
        CountStatement countStatement = new CountStatement(expression());
        expect(Token.Type.CLOSE);
        return countStatement;
    }

    private Statement createStatement() {
        expect(Token.Type.CREATE);
        if(match(Token.Type.TABLE)){
            return tableStatement();
        }else if(match(Token.Type.INDEX)){
            return indexStatement();
        }else throw new UnsupportedOperationException(String.format("Unexpected token: %s", tokens.get(index)));

    }

    private Statement indexStatement() {
        expect(Token.Type.INDEX);
        CreateIndexStatement createIndexStatement = new CreateIndexStatement(expression());
        expect(Token.Type.ON);
        createIndexStatement.addTable(expression());
        expect(Token.Type.OPEN);
        while(!isAtEnd() && !match(Token.Type.CLOSE)){
            createIndexStatement.add(expression());
            if(match(Token.Type.COMMA)) expect(Token.Type.COMMA);
        }

        return createIndexStatement;
    }

    private Statement tableStatement() {
        expect(Token.Type.TABLE);
        Expression name = expression();
        if(match(Token.Type.OPEN)){
            return createTable(name);
        }else if(match(Token.Type.AS)){
            return createTableAs(name);
        }else{
            throw new RuntimeException("Invalid statement");
        }
    }

    private Statement createTableAs(Expression name) {
        return null;
    }

    private CreateTableStatement createTable(Expression name) {
        expect(Token.Type.OPEN);
        CreateTableStatement createTableStatement = new CreateTableStatement(name);
        while(!isAtEnd() && !match(Token.Type.CLOSE)){
            ColumnStatement columnStatement = new ColumnStatement(parse());
            while(!isAtEnd() && !match(Token.Type.COMMA) && !match(Token.Type.CLOSE)) {
                columnStatement.add(parse());
            }
            if(match(Token.Type.COMMA)) advance();
            createTableStatement.addColumn(columnStatement);
        }
        expect(Token.Type.CLOSE);
        return createTableStatement;
    }

    private Statement selectStatement() {
        expect(Token.Type.SELECT);
        Statement projection = projection();
        expect(Token.Type.FROM);
        Statement tables = parse();
        Statement where = where();
        return new SelectStatement(projection, tables, where);
    }

    private Statement projection() {
        ProjectionStatement projection = new ProjectionStatement(parse());
        while(!isAtEnd() && match(Token.Type.COMMA)) {
            advance();
            projection.add(parse());
        }
        return projection;
    }

    private Expression expression() {
        return or();
    }

    private Statement where() {
        if(!isAtEnd() && match(Token.Type.WHERE)) {
            advance();
            return new WhereStatement(Token.Type.WHERE, parse());
        }else return null;
    }


    private Expression or() {
        Expression expr = and();

        while(match(Token.Type.OR)) {
            advance();
            expr = new LogicalExpression(expr, Token.Type.OR, and());
        }
        return expr;
    }

    private Expression and() {
        Expression expr = equality();
        while(match(Token.Type.AND)) {
            advance();
            expr = new LogicalExpression(expr, Token.Type.AND, equality());
        }
        return expr;
    }
    private Expression equality() {
        Expression expr = comparison();
        while(match(Token.Type.NOT_EQUAL) || match(Token.Type.EQUAL)) {
            Token token = advance();
            expr = new BinaryExpression(expr, token.getType(), comparison());
        }
        return expr;
    }

    private Expression comparison() {
        Expression expr = primary();

        while(match(Token.Type.GREATER_EQUAL) || match(Token.Type.LESS_EQUAL) || match(Token.Type.LESS_THAN) || match(Token.Type.GREATER_THAN)) {
            Token token = advance();
            expr = new BinaryExpression(expr, token.getType(), primary());
        }
        return expr;
    }

    private Expression primary() {
        if(match(Token.Type.OPEN)){
            advance();
            Expression or = or();
            expect(Token.Type.CLOSE);
            advance();
            return or;
        }else if(isAtEnd()){
            return null;
        }else if(match(Token.Type.IDENTIFIER)){
            return new IdentifierExpression(advance());
        }else if(match(Token.Type.STAR)){
            return new StarExpression(advance());
        }
        else{
            return new LiteralExpression(advance());
        }
    }

    private void expect(Token.Type type) {
        Token token = tokens.get(index);
        if(token.getType() == type) {
            index++;
        }else{
            throw new InvalidSyntaxOperation(index, token);
        }
    }
    private void expect(Token.Type ... expectedTypes) {
        for(Token.Type expectedType : expectedTypes) {
            if(tokens.get(index).getType() == expectedType) {
                index++;
                return;
            }
        }
        throw new InvalidSyntaxOperation(index, tokens.get(index));
    }

    private boolean match(Token.Type type) {
        if(isAtEnd()) {
            return false;
        }
        return type == tokens.get(index).getType();
    }

    private Token advance(){
        return tokens.get(index++);
    }

    private boolean isAtEnd(){
        return index == tokens.size();
    }

}
