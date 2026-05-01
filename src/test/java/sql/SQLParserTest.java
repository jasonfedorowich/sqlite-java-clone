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

    @Test
    void testCreateTableWithQuotes(){
        String tableSql = "CREATE TABLE \"superheroes\" (id integer primary key autoincrement, name text not null, eye_color text, hair_color text, appearance_count integer, first_appearance text, first_appearance_year text)";
        SQLParser sqlParser = new SQLParser(tableSql);
        Statement statement = sqlParser.parse();
        assertInstanceOf(CreateTableStatement.class, statement);
    }
    @Test
    void testCreateIndex(){
        //todo
        String tableSql = "CREATE INDEX idx_companies_country\n" +
                "\ton companies (country)";
        SQLParser sqlParser = new SQLParser(tableSql);
        Statement statement = sqlParser.parse();
        assertInstanceOf(CreateIndexStatement.class, statement);
    }
}