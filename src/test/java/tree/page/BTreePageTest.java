package tree.page;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tree.cell.Cell;
import tree.cell.LeafCell;
import tree.type.Data;
import tree.type.DataByte;
import tree.type.DataInteger;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

class BTreePageTest {
    RandomAccessFile raf;
    @BeforeEach
    void setUp() throws URISyntaxException, FileNotFoundException {
        URL url = BTreePageTest.class.getClassLoader().getResource("sample.db");
        raf = new RandomAccessFile(new File(url.toURI()), "rw");
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void testGetCells() {
        BTreePage bTreePage = new BTreePage(0, 0, raf, null);
        List<Cell> cells = bTreePage.getCells();
        for(Cell cell : cells) {
            Assertions.assertInstanceOf(LeafCell.class, cell);
            LeafCell leafCell = Cell.castLeaf(cell);
            Cell.Record record = leafCell.getRecord();
            List<Data> data = record.read();
            assertFalse(data.isEmpty());
        }
    }

    @Test
    void testGetCellTable() throws IOException {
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

            assertFalse(data.isEmpty());
            DataByte rootPage = Data.getByte(data.get(3));
            BTreePage child = new BTreePage(databaseHeader.getPageSize() * (rootPage.getValue() - 1), 1, raf, null);
            List<Cell> cells1 = child.getCells();
            for(Cell cell1 : cells1) {
                Assertions.assertInstanceOf(LeafCell.class, cell1);
                LeafCell leafCell1 = Cell.castLeaf(cell1);
                Cell.Record record1 = leafCell1.getRecord();
                List<Data> data1 = record1.read();
                assertFalse(data1.isEmpty());
            }
        }

    }

    @Test
    void testGetCellTable1() throws IOException {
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

            assertFalse(data.isEmpty());
            DataByte rootPage = Data.getByte(data.get(3));
            BTreePage child = new BTreePage(databaseHeader.getPageSize() * (rootPage.getValue() - 1), 1, raf, null);
            List<Cell> cells1 = child.getCells();
            for(Cell cell1 : cells1) {
                Assertions.assertInstanceOf(LeafCell.class, cell1);
                LeafCell leafCell1 = Cell.castLeaf(cell1);
                Cell.Record record1 = leafCell1.getRecord();
                List<Data> data1 = record1.read();
                assertFalse(data1.isEmpty());
            }
        }

    }
}