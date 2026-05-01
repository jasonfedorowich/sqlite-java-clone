package sql;

import sql.data.Index;
import sql.data.Row;
import sql.env.Cursor;
import sql.expression.BinaryExpression;
import sql.expression.IdentifierExpression;
import sql.statement.Statement;
import sql.tokens.Token;
import tree.cell.*;
import tree.page.BTreePage;
import tree.type.Data;
import utils.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class IndexInterpreter extends SQLInterpreter {



    private final Statement cond;
    private List<Data.IndexKey> keys = new ArrayList<>();
    private List<Data.RowKey> rows = new ArrayList<>();
    private Data.IndexKey currentIndexKey = null;

    public IndexInterpreter(Cursor cursor, Statement cond) {
        super(cursor);
        this.cond = cond;
    }


    public Object visitBinaryExpr(BinaryExpression binaryExpression) {
        //todo need to expand this
        Object left = evaluate(binaryExpression.getLeft());
        Object right = evaluate(binaryExpression.getRight());
        if(binaryExpression.getOperator() == Token.Type.EQUAL){
            if(left == null || right == null){
                return 0;
            }
            return compare(left, right);
        }else{
            if(left == null || right == null){
                return 0;
            }
            return invCompare(left, right);
        }
    }

    public Object visitIdentifierExpression(IdentifierExpression identifierExpression) {
        return currentIndexKey.getValue();
    }

    private Object invCompare(Object left, Object right) {
        if(left instanceof Number n && right instanceof Number k){
            return Double.compare(k.doubleValue(), n.doubleValue());
        }else if(left instanceof String n && right instanceof String k){
            return k.compareToIgnoreCase(n);
        }else{
            throw new UnsupportedOperationException("Cannot support operators " + right.getClass() + " and " + left.getClass());
        }
    }

    private Object compare(Object left, Object right) {
        if(left instanceof Number n && right instanceof Number k){
            return Double.compare(n.doubleValue(), k.doubleValue());
        }else if(left instanceof String n && right instanceof String k){
            return n.compareToIgnoreCase(k);
        }else{
            throw new UnsupportedOperationException("Cannot support operators " + right.getClass() + " and " + left.getClass());
        }
    }


    public List<Row> evaluate(Index index) {
        BTreePage tree = index.getBtree();
        System.out.println("Starting index evaluation");
        searchIndex(tree);
        System.out.println("Searching for index " + index.getIndexName());
        this.currentIndexKey = null;
        System.out.println("Searching for rows " + index.getIndexName());
        searchRows(cursor.getPage());
        return resolveRows();
    }

    private List<Row> resolveRows() {
        List<Row> rows = new ArrayList<>();
        for(Data.RowKey r : this.rows){
            if(r.getCell() instanceof InteriorCell) continue;
            LeafCell leafCell = (LeafCell) r.getCell();
            rows.add(new Row(leafCell.getRecord().read(), (Long)r.getRowId(), cursor.getSchema()));
        }
        return rows;
    }


    private void searchRows(BTreePage rowTree) {
        for(Data.IndexKey key : keys){
            searchTree(rowTree, (Long)key.getRowId());
        }
    }

    private void searchTree(BTreePage rowTree, Long rowId) {
        int i;
        int result;
        Pair<Integer, Integer> p = findPosition(rowTree, (cell)->{
            if(cell instanceof LeafCell leafCell){
                Long integer = leafCell.getRowId();
                return integer.compareTo(rowId);
            }else if(cell instanceof InteriorCell interiorCell){
                Long integer = interiorCell.getRowId();
                return integer.compareTo(rowId);
            }else{
                return -1;
            }
        });

        i = p.getKey();
        result = p.getValue();

        if(result == 0){
            this.rows.add(new Data.RowKey(rowId, rowTree.getCells().get(i)));
            return;
        }
        if(rowTree.isLeaf()) return;
        searchTree(get(i, rowTree), rowId);

    }

    private void searchIndex(BTreePage index){
        if(index == null) return;
        int i;
        int result;

        Pair<Integer, Integer> p = findPosition(index, (ignored)->{
            return (Integer) this.evaluate(cond);
        });
        result = p.getValue();
        i = p.getKey();

        while(i < index.getCells().size() && result == 0){
            if(index.getCells().get(i) instanceof IndexLeafCell indexLeafCell){
                this.currentIndexKey = new Data.IndexKey(indexLeafCell.getRecord());
            }else if(index.getCells().get(i) instanceof IndexInteriorCell indexInteriorCell){
                this.currentIndexKey = new Data.IndexKey(indexInteriorCell.getRecord());
            }

            result = (Integer) this.evaluate(cond);
            if(result != 0) break;
            this.keys.add(this.currentIndexKey);
            if(!index.isLeaf()){
                searchIndex(get(i, index));
            }
            i++;

        }

        if(index.isLeaf()) return;
        searchIndex(get(i, index));

    }

    private Pair<Integer, Integer> findPosition(BTreePage page, Function<Cell, Integer> function){
        int low = 0;
        int high = page.getCells().size() - 1;
        int result = -1;
        while(low <= high){
            int mid = (low + high) >>> 1;
            if(page.getCells().get(mid) instanceof IndexLeafCell indexLeafCell){
                this.currentIndexKey = new Data.IndexKey(indexLeafCell.getRecord());
            }else if(page.getCells().get(mid) instanceof IndexInteriorCell indexInteriorCell){
                this.currentIndexKey = new Data.IndexKey(indexInteriorCell.getRecord());
            }
            result = function.apply(page.getCells().get(mid));
            if(result < 0) low = mid + 1;
            else high = mid - 1;
        }

        if(low >= page.getCells().size()){
            return new Pair<>(low, result);
        }

        if(page.getCells().get(low) instanceof IndexLeafCell indexLeafCell){
            this.currentIndexKey = new Data.IndexKey(indexLeafCell.getRecord());
        }else if(page.getCells().get(low) instanceof IndexInteriorCell indexInteriorCell){
            this.currentIndexKey = new Data.IndexKey(indexInteriorCell.getRecord());
        }
        result = function.apply(page.getCells().get(low));

        return new Pair<>(low, result);
    }

    BTreePage get(int i, BTreePage parent){
        if(i >= parent.getCells().size()){
            return parent.getRightMost();
        }else{
           if(parent.getCells().get(i) instanceof IndexInteriorCell indexInteriorCell){
               return indexInteriorCell.getLeftChild();
           }else if(parent.getCells().get(i) instanceof InteriorCell interiorCell){
               return interiorCell.getLeftChild();
           }
        }
        return null;
    }
}
