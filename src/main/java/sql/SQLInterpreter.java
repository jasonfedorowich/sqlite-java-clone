package sql;


import error.CountCutoffException;
import sql.data.*;
import sql.env.Cursor;
import sql.expression.*;
import sql.statement.*;
import sql.tokens.Token;

import java.util.ArrayList;
import java.util.List;


public class SQLInterpreter {

    private static final Object STAR = new Object();

    protected final Cursor cursor;
    protected Row currentRow = null;
    private List<Row> rows = null;

    public SQLInterpreter(Cursor cursor) {
        this.cursor = cursor;
        this.cursor.attach(this);
    }

    public SQLInterpreter(){
        this.cursor = null;
    }

    public Object evaluate(Expression expression) {
        if(expression == null) { return null; }
        return expression.visit(this);
    }

    public Object evaluate(Statement statement) {
        if(statement == null) { return null; }
        return statement.visit(this);
    }

    public Object visitBinaryExpr(BinaryExpression binaryExpression) {
        //todo need to expand this
        Object left = evaluate(binaryExpression.getLeft());
        Object right = evaluate(binaryExpression.getRight());
        if(binaryExpression.getOperator() == Token.Type.EQUAL){
            if(left == null && right == null){
                return true;
            }else if(left == null){
                return false;
            }
            return left.equals(right);
        }else{
            if(left == null && right == null){
                return false;
            }else if(left == null){
                return true;
            }
            return !left.equals(right);
        }
    }


    public Object visitLiteralExpr(LiteralExpression literalExpression) {
        return literalExpression.getToken().getObject();
    }

    public Object visitLogicalExpr(LogicalExpression logicalExpression) {
        Object left = evaluate(logicalExpression.getLeft());
        if(logicalExpression.getType() == Token.Type.OR) {
            if(isTrue(left)) return left;
        }else{
            if(!isTrue(left)) return left;
        }
        return evaluate(logicalExpression.getRight());
    }

    private boolean isTrue(Object object) {
        if (object == null) return false;
        if (object instanceof Boolean) return (boolean)object;
        return true;
    }

    public Object visitColStatement(ColumnStatement columnStatement) {
        Object obj = evaluate(columnStatement.getNameStatement());
        if(columnStatement.getMetadataStatements().isEmpty()){
            throw new RuntimeException("Invalid column statement");
        }
        List<Object> cols = new ArrayList<>();
        for(Statement statement : columnStatement.getMetadataStatements()){
            cols.add(evaluate(statement));
        }
        return new Column(obj, cols.get(0), cols.subList(1, cols.size()));
    }

    public Object visitCountStatement(CountStatement countStatement) {
        if(rows == null){
            throw new RuntimeException("Count outside query");
        } else{
            Object obj = evaluate(countStatement.getNested());
            if(obj == STAR){
                throw new CountCutoffException(rows.size());
            }else if(obj instanceof String s){
                long count = 0;
                for(Row row : rows){
                    if(row.get(s) != null) count++;
                }
                throw new CountCutoffException(count);
            }else throw new RuntimeException("Invalid count statement");
        }
    }

    public Object visitCreateTableStatement(CreateTableStatement createTableStatement) {
        Expression tableName = createTableStatement.getTableName();
        Object name = evaluate(tableName);
        Table table = new Table((String) name);
        for(Statement column : createTableStatement.getColumns()) {
            table.addColumn((Column)evaluate(column));
        }
        return table;
    }

    public Object visitCreateIndexStatement(CreateIndexStatement createIndexStatement) {
        Index index = new Index();
        index.setName(evaluate(createIndexStatement.getNameExpression()));
        index.setTableName(evaluate(createIndexStatement.getTableName()));
        for(Expression column : createIndexStatement.getColumns()) {
            index.setColumn(evaluate(column));
        }
        return index;
    }

    public Object visitExpressionStatement(ExpressionStatement expressionStatement) {
        return evaluate(expressionStatement.getExpression());
    }

    public Object visitProjectionStatement(ProjectionStatement projectionStatement) {
       Result result = new Result();
       for(Statement statement : projectionStatement.getStatements()){
           Object value = evaluate(statement);
           if(value == STAR){
               result.addAll(currentRow);
               return result;
           }else{
               result.add(value);
           }
       }
       return result;
    }

    public Object visitSelectStatement(SelectStatement selectStatement) {
        Object tableName = evaluate(selectStatement.getTables());
        cursor.move(tableName);
        data(selectStatement.getWhere());
        return project(selectStatement.getProjection());
    }

    private List<Result> project(Statement projection) {
        List<Result> results = new ArrayList<>();
        for(Row row : rows){
            this.currentRow = row;
            try{
                results.add((Result)evaluate(projection));
            }catch(CountCutoffException e){
                results.add(new Result().add(e.getCount()));
                return results;
            }

        }
        this.currentRow = null;
        return results;
    }

    private List<Row> data(Statement cond) {
        System.out.println("Searching for data");
        if(cond == null){
            this.rows = cursor.rows();
            return rows;
        }else{
            Index index = cursor.getMatch(cond);
            if(index != null){
                IndexInterpreter indexInterpreter = new IndexInterpreter(this.cursor, cond);
                this.rows = indexInterpreter.evaluate(index);
                return rows;
            }

            System.out.println("No matching index found going to search rows");

            List<Row> rows = new ArrayList<>();
            //todo create a lazy iterator here
            for(Row row: cursor.rows()){
                this.currentRow = row;
                Object result = evaluate(cond);
                if(result instanceof Boolean && result.equals(Boolean.TRUE)){
                    rows.add(row);
                }else if(!(result instanceof Boolean)){
                    throw new RuntimeException("Invalid result");
                }
            }
            this.rows = rows;
            this.currentRow = null;
            return rows;
        }

    }

    public Object visitWhereStatement(WhereStatement whereStatement) {
        return evaluate(whereStatement.getStatement());
    }

    public Object visitIdentifierExpression(IdentifierExpression identifierExpression) {
        if(currentRow == null){
            return identifierExpression.getToken().getObject();
        }else{
            //todo need support for test.test new expression? or reuse existing?
            return currentRow.get(identifierExpression.getToken().getObject());
        }
    }

    public Object visitStarExpression(StarExpression starExpression) {
        return STAR;
    }


}
