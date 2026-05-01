package sql.tokens;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Tokenizer {


    private static final Map<String, Token.Type> KEYWORDS = new HashMap<>() {{
        put("SELECT", Token.Type.SELECT);
        put("UPDATE", Token.Type.UPDATE);
        put("INSERT", Token.Type.INSERT);
        put("DELETE", Token.Type.DELETE);
        put("FROM", Token.Type.FROM);
        put("WHERE", Token.Type.WHERE);
        put("AND", Token.Type.AND);
        put("OR", Token.Type.OR);
        put("COUNT", Token.Type.COUNT);
        put("CREATE", Token.Type.CREATE);
        put("TABLE", Token.Type.TABLE);
        put("NULL", Token.Type.NULL);
        put("TRUE", Token.Type.TRUE);
        put("FALSE", Token.Type.FALSE);
        put("*", Token.Type.STAR);
        put("VARCHAR", Token.Type.VARCHAR);
        put("AS", Token.Type.AS);
        put("INDEX", Token.Type.INDEX);
        put("ON", Token.Type.ON);
    }};

    private final List<Token> tokens = new ArrayList<>();
    private final String sql;
    private int index;

    public Tokenizer(String sql) {
        this.sql = sql;
    }

    private boolean isEnd() {
        return index >= sql.length();
    }

    private char peek() {
        return sql.charAt(index);
    }

    private char poll() {
        return sql.charAt(index++);
    }


    public List<Token> tokenize() {
        while (!isEnd()) {
            char c = peek();
            switch (c) {
                case ' ', '\n', '\t':
                    poll();
                    break;
                case '(':
                    poll();
                    addToken(Token.Type.OPEN);
                    break;
                case ')':
                    poll();
                    addToken(Token.Type.CLOSE);
                    break;
                case ',':
                    poll();
                    addToken(Token.Type.COMMA);
                    break;
                case '*':
                    poll();
                    addToken(Token.Type.STAR);
                    break;
                case '<':
                    poll();
                    addToken(match('=') ? Token.Type.LESS_EQUAL : Token.Type.LESS_THAN);
                    break;
                case '>':
                    poll();
                    addToken(match('=') ? Token.Type.GREATER_EQUAL : Token.Type.GREATER_THAN);
                    break;
                case '!':
                    poll();
                    expect('=');
                    addToken(Token.Type.NOT_EQUAL);
                    break;
                case '=':
                    poll();
                    addToken(Token.Type.EQUAL);
                    break;
                default:
                    if(match('\'')) {
                        addString();
                    }else if(match('"')) {
                        addIdentifier();
                        match('"');
                    }
                    else if(isNumber()){
                        addNumber();
                    }else{
                        tryKeyWord();
                    }
            }
        }

        return tokens;
    }

    private void addIdentifier() {
        StringBuilder identifier = new StringBuilder();
        while (!isEnd() && Character.isLetterOrDigit(peek())) {
            identifier.append(poll());
        }
        tokens.add(new Token(Token.Type.IDENTIFIER, identifier.toString()));
    }

    private void expect(char c) {
        if(peek() != c) throw new RuntimeException("Expected " + c);
    }

    private void tryKeyWord() {
        StringBuilder keyWord = new StringBuilder();
        while (!isEnd() && (
                Character.isLetterOrDigit(peek())
                || peek() == '_')) {
            keyWord.append(poll());
        }
        String key = keyWord.toString().toUpperCase();
        if(!KEYWORDS.containsKey(key)){
            tokens.add(new Token(Token.Type.IDENTIFIER, keyWord.toString()));
        }else{
            tokens.add(new Token(KEYWORDS.get(key)));
        }
    }

    private void addNumber() {
        StringBuilder str = new StringBuilder();
        while (!isEnd() && Character.isDigit(peek())) {
            str.append(poll());
        }
        tokens.add(new Token(Token.Type.INTEGER, Integer.parseInt(str.toString())));
    }

    private boolean isNumber() {
        return Character.isDigit(peek());
    }

    private void addString() {
        StringBuilder str = new StringBuilder();
        while (!isEnd() && peek() != '\'') {
            str.append(poll());
        }
        if(isEnd()) throw new RuntimeException("Invalid expression");
        if(!match('\'')) throw new RuntimeException("Invalid expression");
        tokens.add(new Token(Token.Type.STRING, str.toString()));
    }

    private boolean match(char expected) {
        if (isEnd()) return false;
        if(peek() != expected) return false;
        else{
            index++;
            return true;
        }
    }

    private void addToken(Token.Type type) {
        tokens.add(new Token(type));
    }

}
