package reader;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseFileReaderTest {
    DatabaseFileReader reader;
    @BeforeEach
    void setUp() {
        reader = new DatabaseFileReader(DatabaseFileReaderTest.class.getClassLoader().getResourceAsStream("sample.db"));
    }

    @Test
    void getHeader() {
        Assertions.assertNotNull(reader.getHeader());
        Assertions.assertEquals(4096, reader.getHeader().getPageSize());
    }

    @Test
    void getSchema() {
        Assertions.assertNotNull(reader.getSchema());
        Assertions.assertEquals(3, reader.getSchema().getNumberOfCells());
    }
}