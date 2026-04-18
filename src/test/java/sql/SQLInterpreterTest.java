package sql;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sql.env.Cursor;
import sql.statement.Statement;
import tree.page.BTreePage;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URISyntaxException;
import java.net.URL;

class SQLInterpreterTest {

    SQLInterpreter interpreter;
    Cursor cursor;
    RandomAccessFile raf;
    BTreePage root;

    @BeforeEach
    void setUp() {
        root = null;
        try {
            URL url = SQLInterpreterTest.class.getClassLoader().getResource("sample.db");
            raf = new RandomAccessFile(new File(url.toURI()), "rw");
            root = new BTreePage(raf);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        cursor = new Cursor(root);
        interpreter = new SQLInterpreter(cursor);
    }

    @AfterEach
    void tearDown() throws IOException {
        raf.close();
    }

    @Test
    void testEvaluateStatementWithCreateTable() {
        Assertions.assertDoesNotThrow(() -> {
            cursor.init();
        });
    }

    @Test
    void testEvaluateStatementWithSelect(){
        cursor.init();
        SQLParser sqlParser = new SQLParser("SELECT name FROM apples");
        Statement statement = sqlParser.parse();
        Object rows = interpreter.evaluate(statement);
        Assertions.assertNotNull(rows);
    }

    @Test
    void testEvaluateStatementWithSelectCount(){
        cursor.init();
        SQLParser sqlParser = new SQLParser("SELECT COUNT(*) FROM apples");
        Statement statement = sqlParser.parse();
        Object rows = interpreter.evaluate(statement);
        Assertions.assertNotNull(rows);
    }

    @Test
    void testEvaluateStatementWithWhere(){
        cursor.init();
        SQLParser sqlParser = new SQLParser("SELECT * FROM apples WHERE color = 'Yellow'");
        Statement statement = sqlParser.parse();
        Object rows = interpreter.evaluate(statement);
        Assertions.assertNotNull(rows);
    }
}