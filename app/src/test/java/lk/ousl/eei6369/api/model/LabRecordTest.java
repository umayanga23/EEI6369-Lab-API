package lk.ousl.eei6369.api.model;

import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class LabRecordTest {
    @Test
    void constructorAndSettersExposeRecordValues() {
        LabRecord record = new LabRecord("Title", "Description");
        record.setTitle("Updated title");
        record.setDescription("Updated description");

        assertEquals("Updated title", record.getTitle());
        assertEquals("Updated description", record.getDescription());
        assertNull(record.getId());
        assertNull(record.getCreatedAt());
    }

    @Test
    void prePersistSetsCreationTimeOnlyWhenMissing() {
        LabRecord record = new LabRecord("Title", "Description");
        record.setCreatedAt();
        assertNotNull(record.getCreatedAt());

        Instant original = record.getCreatedAt();
        record.setCreatedAt();
        assertEquals(original, record.getCreatedAt());
    }
}
