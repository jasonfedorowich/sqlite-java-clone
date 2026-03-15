import reader.DatabaseFileReader;
import tree.cell.LeafCell;
import tree.page.BTreePage;
import tree.type.Data;
import tree.type.DataString;

import java.io.*;
import java.util.List;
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
      default -> System.out.println("Missing or invalid command passed: " + command);
    }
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
