package tree.page;

import org.junit.jupiter.api.*;
import sql.SQLParser;
import sql.data.Table;
import sql.statement.Statement;
import tree.cell.IndexInteriorCell;
import tree.cell.Cell;
import tree.cell.LeafCell;
import tree.type.Data;
import tree.type.DataByte;
import tree.type.DataString;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertFalse;

@Disabled
class BTreePageIndexTest {
    RandomAccessFile raf;
    @BeforeEach
    void setUp() throws URISyntaxException, FileNotFoundException {
        URL url = BTreePageIndexTest.class.getClassLoader().getResource("companies.db");
        raf = new RandomAccessFile(new File(url.toURI()), "rw");
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void testReadIndex() throws IOException {
        TreeMap<Integer, Integer> tm = new TreeMap<>();
        Map.Entry<Integer, Integer> e = tm.firstEntry();
        BTreePage bTreePage = new BTreePage(0, 0, raf, null);
        BTreePage.DatabaseHeader databaseHeader = BTreePage.Header.DATABASE_HEADER;
        List<Cell> cells = bTreePage.getCells();
        for(Cell cell : cells) {
            Assertions.assertInstanceOf(LeafCell.class, cell);
            LeafCell leafCell = Cell.castLeaf(cell);
            Cell.Record record = leafCell.getRecord();
            List<Data> data = record.read();
            DataString dataString = Data.getString(data.get(0));
            DataString name = Data.getString(data.get(1));
            System.out.println(name.getData());
            System.out.println(dataString.getData());
            if(dataString.getData().equals("index")){
                DataByte rootPage = Data.getByte(data.get(3));
                BTreePage child = new BTreePage(databaseHeader.getPageSize() * (rootPage.getValue() - 1), 1, raf, null);
                Data.BTree tree = Data.readTree(child);
                Assertions.assertNotNull(tree);
            }


        }

    }
}