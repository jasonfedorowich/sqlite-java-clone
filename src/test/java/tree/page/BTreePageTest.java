package tree.page;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tree.cell.Cell;
import tree.cell.LeafCell;
import tree.type.Data;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.RandomAccessFile;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.List;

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
}