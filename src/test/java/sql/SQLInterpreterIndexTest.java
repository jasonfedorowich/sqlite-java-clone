package sql;

import org.junit.jupiter.api.*;
import sql.data.Result;
import sql.env.Cursor;
import sql.statement.Statement;
import tree.page.BTreePage;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.List;

@Disabled
class SQLInterpreterIndexTest {

    SQLInterpreter interpreter;
    Cursor cursor;
    RandomAccessFile raf;
    BTreePage root;

    @BeforeEach
    void setUp() {
        root = null;
        try {
            URL url = SQLInterpreterIndexTest.class.getClassLoader().getResource("companies.db");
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
    void testEvaluateStatementWithWhere(){
        cursor.init();
        SQLParser sqlParser = new SQLParser("SELECT id, name FROM companies WHERE country = 'eritrea'");
        Statement statement = sqlParser.parse();
        Object rows = interpreter.evaluate(statement);
        Assertions.assertNotNull(rows);
        Assertions.assertInstanceOf(List.class, rows);
        List<Result> results = (List<Result>) rows;
        Assertions.assertFalse(results.isEmpty());
        Assertions.assertEquals(4, results.size());
    }

    @Test
    void testEvaluateStatementWithWhere2(){
        cursor.init();
        SQLParser sqlParser = new SQLParser("SELECT id, name FROM companies WHERE country = 'republic of the congo'");
        Statement statement = sqlParser.parse();
        Object rows = interpreter.evaluate(statement);
        Assertions.assertNotNull(rows);
        Assertions.assertInstanceOf(List.class, rows);
        List<Result> results = (List<Result>) rows;
        Assertions.assertFalse(results.isEmpty());
        Assertions.assertEquals(4, results.size());
    }
}