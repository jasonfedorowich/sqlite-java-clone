package sql;

import sql.data.Index;
import sql.data.Row;
import sql.env.Cursor;
import sql.expression.BinaryExpression;
import sql.expression.IdentifierExpression;
import sql.statement.Statement;
import sql.tokens.Token;
import tree.cell.IndexInteriorCell;
import tree.cell.IndexLeafCell;
import tree.cell.LeafCell;
import tree.page.BTreePage;
import tree.type.Data;
import utils.Pair;

import java.util.ArrayList;
import java.util.List;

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
        Data.BTree<Data.RowKey> rowTree = Data.readRowTree(cursor.getPage());
        System.out.println("Searching for rows " + index.getIndexName());
        searchRows(rowTree);
        return resolveRows();
    }

    private List<Row> resolveRows() {
        List<Row> rows = new ArrayList<>();
        for(Data.RowKey r : this.rows){
            LeafCell leafCell = (LeafCell) r.getCell();
            rows.add(new Row(leafCell.getRecord().read(), (Long)r.getRowId(), cursor.getSchema()));
        }
        return rows;
    }


    private void searchRows(Data.BTree<Data.RowKey> rowTree) {
        for(Data.IndexKey key : keys){
            searchTree(rowTree, (Long)key.getRowId());
        }
    }

    private void searchTree(Data.BTree<Data.RowKey> rowTree, Long rowId) {
        int i = 0;
        int result = -1;
        while(i < rowTree.getKeys().size()){
            Long integer = (Long)rowTree.getKeys().get(i).getRowId();
            result = integer.compareTo(rowId);
            if(result >= 0){
                break;
            }
            i++;
        }
        if(result == 0){
            this.rows.add(rowTree.getKeys().get(i));
        }
        if(rowTree.isLeaf()) return;
        searchTree(rowTree.getChildren().get(i), rowId);

    }

    private void searchIndex(Data.BTree<Data.IndexKey> tree){
        int i = 0;
        int result = -1;
        while(i < tree.getKeys().size()){
            this.currentIndexKey = tree.getKeys().get(i);
            result = (Integer) this.evaluate(cond);
            if(result >= 0) break;
            i++;
        }
        while(i < tree.getKeys().size() && result == 0){
            this.currentIndexKey = tree.getKeys().get(i);
            result = (Integer) this.evaluate(cond);
            if(result != 0) break;
            this.keys.add(this.currentIndexKey);
            if(!tree.isLeaf())
                searchIndex(tree.getChildren().get(i));
            i++;
        }
        if(tree.isLeaf()) return;
        searchIndex(tree.getChildren().get(i));
    }

    private void searchIndex(BTreePage index){
        if(index == null) return;
        int i;
        int result;

        Pair<Integer, Integer> p = findPosition(index);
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

    private Pair<Integer, Integer> findPosition(BTreePage page){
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
            result = (Integer) this.evaluate(cond);
            if(result < 0) low = mid + 1;
            else high = mid - 1;
        }

        if(page.getCells().get(low) instanceof IndexLeafCell indexLeafCell){
            this.currentIndexKey = new Data.IndexKey(indexLeafCell.getRecord());
        }else if(page.getCells().get(low) instanceof IndexInteriorCell indexInteriorCell){
            this.currentIndexKey = new Data.IndexKey(indexInteriorCell.getRecord());
        }
        result = (Integer) this.evaluate(cond);

        return new Pair<>(low, result);
    }

    BTreePage get(int i, BTreePage parent){
        if(i >= parent.getCells().size()){
            return parent.getRightMost();
        }else{
           if(parent.getCells().get(i) instanceof IndexInteriorCell indexInteriorCell){
               return indexInteriorCell.getLeftChild();
           }
        }
        return null;
    }
}
