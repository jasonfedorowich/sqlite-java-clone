package sql.tokens;

import java.util.ArrayList;
import java.util.List;

public class Tokenizer {

    private String[] strs;
    private final List<Token> tokens = new ArrayList<>();

    public Tokenizer(String sql) {
        this.strs = sql.split(" ");
    }

    public List<Token> parse(){
        for(int i = 0; i < strs.length; i++){
            tokens.add(new StringToken(strs[i]));
        }
        return tokens;
    }
}
