package sql;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sql.statement.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SQLParserTest {

    @BeforeEach
    void setUp() {
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void testBasicSelectParse() {
        SQLParser sqlParser = new SQLParser("SELECT * FROM test");
        Statement statement = sqlParser.parse();
        assertInstanceOf(SelectStatement.class, statement);
    }

    @Test
    void testSelectWithCount(){
        SQLParser sqlParser = new SQLParser("SELECT COUNT(*) FROM test");
        Statement statement = sqlParser.parse();
        assertInstanceOf(SelectStatement.class, statement);
        SelectStatement selectStatement = (SelectStatement) statement;
        ProjectionStatement projectionStatement = (ProjectionStatement) selectStatement.getProjection();
        List<Statement> statements = projectionStatement.getStatements();
        assertInstanceOf(CountStatement.class, statements.get(0));
    }

    @Test
    void testSelectWithWhere(){
        SQLParser sqlParser = new SQLParser("SELECT * FROM test WHERE id = 1");
        Statement statement = sqlParser.parse();
        assertInstanceOf(SelectStatement.class, statement);
        SelectStatement selectStatement = (SelectStatement) statement;
        Statement whereStatement = selectStatement.getWhere();
        assertInstanceOf(WhereStatement.class, whereStatement);
    }

    @Test
    void testSelectWithWhereAndAnd(){
        SQLParser sqlParser = new SQLParser("SELECT * FROM test WHERE id = 1 and name = 'a'");
        Statement statement = sqlParser.parse();
        assertInstanceOf(SelectStatement.class, statement);
        SelectStatement selectStatement = (SelectStatement) statement;
        Statement whereStatement = selectStatement.getWhere();
        assertInstanceOf(WhereStatement.class, whereStatement);
    }

    @Test
    void testCreateTable(){
        SQLParser sqlParser = new SQLParser("CREATE TABLE apples\n" +
                "(\n" +
                "\tid integer primary key autoincrement,\n" +
                "\tname text,\n" +
                "\tcolor text\n" +
                ")");
        Statement statement = sqlParser.parse();
        assertInstanceOf(CreateTableStatement.class, statement);
    }
}