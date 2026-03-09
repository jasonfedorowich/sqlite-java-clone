import reader.DatabaseFileReader;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

public class Main {
  public static void main(String[] args){
    if (args.length < 2) {
      System.out.println("Missing <database path> and <command>");
      return;
    }

    String databaseFilePath = args[0];
    String command = args[1];

    switch (command) {
      case ".dbinfo" -> readDbInfo(databaseFilePath);
      default -> System.out.println("Missing or invalid command passed: " + command);
    }
  }

    private static void readDbInfo(String databaseFilePath) {
        DatabaseFileReader databaseFileReader = new DatabaseFileReader(databaseFilePath);
        DatabaseFileReader.Header header = databaseFileReader.getHeader();
        DatabaseFileReader.Schema schema = databaseFileReader.getSchema();
        System.out.printf("database page size: %d\n", header.getPageSize());
        System.out.printf("number of tables: %d\n", schema.getNumberOfCells());
    }
}
