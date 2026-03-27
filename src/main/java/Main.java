import reader.DatabaseFileReader;
import sql.SQLParser;
import sql.statement.CountStatement;
import sql.statement.Statement;
import tree.cell.Cell;
import tree.cell.LeafCell;
import tree.page.BTreePage;
import tree.type.Data;
import tree.type.DataByte;
import tree.type.DataString;

import java.io.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;


public class Main {


  public static void main(String[] args){
    if (args.length < 2) {
      System.out.println("Missing <database path> and <command>");
      return;
    }

    String databaseFilePath = args[0];
    String command = args[1];
    BTreePage btreePage = null;
      try {
          btreePage = new BTreePage(databaseFilePath);
      } catch (FileNotFoundException e) {
          throw new RuntimeException(e);
      }

      switch (command) {
      case ".dbinfo" -> readDbInfo(btreePage);
      case ".tables" -> readTables(btreePage);
      default -> executeSql(btreePage, command);
    }
  }

    private static void executeSql(BTreePage parent, String sql) {
        final Map<String, BTreePage> trees = new HashMap<>();
        System.out.println("Executing sql: " + sql);
        System.out.println("Header " + parent.getHeader());
        parent.getCells().forEach(cell -> {
            System.out.println("In leaf cell: " + cell);
            LeafCell leafCell = LeafCell.castLeaf(cell);
            List<Data> data = leafCell.getRecord().read();
            DataString dataString = Data.getString(data.get(0));
            if(dataString.getData().equals("table")){
                DataString name = Data.getString(data.get(1));
                DataByte rootPage = Data.getByte(data.get(3));
                if(!name.getData().contains("sqlite_")){
                    trees.put(name.getData(), new BTreePage(BTreePage.Header.DATABASE_HEADER.getPageSize() * (rootPage.getValue() - 1), 1, parent.getRaf(), null));
                }
            }
        });
        System.out.println("Size of tables: " + trees.size());

        SQLParser sqlParser = new SQLParser(sql);
        CountStatement statement = (CountStatement) sqlParser.parse();
        int count = trees.get(statement.getTable()).getHeader().getNumberOfCells();
        System.out.println(count);

    }

    private static void readTables(BTreePage btreePage) {
      StringJoiner joiner = new StringJoiner(" ");
        btreePage.getCells().forEach(cell -> {
            LeafCell leafCell = LeafCell.castLeaf(cell);
            List<Data> data = leafCell.getRecord().read();
            DataString dataString = Data.getString(data.get(0));
            if(dataString.getData().equals("table")){
                DataString name = Data.getString(data.get(1));
                if(!name.getData().contains("sqlite_")){
                    joiner.add(name.getData());
                }
            }
        });
        System.out.println(joiner);
    }

    private static void readDbInfo(BTreePage databaseFilePath) {
        BTreePage.Header header = databaseFilePath.getHeader();
        BTreePage.DatabaseHeader databaseHeader = header.DATABASE_HEADER;

        System.out.printf("database page size: %d\n", databaseHeader.getPageSize());
        System.out.printf("number of tables: %d\n", header.getNumberOfCells());
    }
}
