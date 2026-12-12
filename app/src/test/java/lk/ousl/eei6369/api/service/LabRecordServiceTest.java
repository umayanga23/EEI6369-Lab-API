package lk.ousl.eei6369.api.service;

import java.util.List;
import java.util.Optional;
import lk.ousl.eei6369.api.model.LabRecord;
import lk.ousl.eei6369.api.model.RecordRequest;
import lk.ousl.eei6369.api.repository.LabRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LabRecordServiceTest {
    @Mock
    private LabRecordRepository repository;

    private LabRecordService service;

    @BeforeEach
    void setUp() {
        service = new LabRecordService(repository);
    }

    @Test
    void findAllReturnsRepositoryResults() {
        List<LabRecord> records = List.of(new LabRecord("Title", "Description"));
        when(repository.findAll()).thenReturn(records);

        assertSame(records, service.findAll());
    }

    @Test
    void findByIdReturnsMatchingRecord() {
        LabRecord record = new LabRecord("Title", "Description");
        when(repository.findById(7L)).thenReturn(Optional.of(record));

        assertSame(record, service.findById(7L));
    }

    @Test
    void findByIdThrowsForMissingRecord() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        RecordNotFoundException exception = assertThrows(RecordNotFoundException.class,
                () -> service.findById(7L));
        assertEquals("Record 7 was not found", exception.getMessage());
    }

    @Test
    void createTrimsValuesBeforeSaving() {
        when(repository.save(any(LabRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LabRecord created = service.create(new RecordRequest("  Title  ", "  Description  "));

        assertEquals("Title", created.getTitle());
        assertEquals("Description", created.getDescription());
    }

    @Test
    void updateTrimsValuesAndSavesExistingRecord() {
        LabRecord existing = new LabRecord("Before", "Before description");
        when(repository.findById(7L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        LabRecord updated = service.update(7L, new RecordRequest("  After  ", "  New description  "));

        assertSame(existing, updated);
        assertEquals("After", updated.getTitle());
        assertEquals("New description", updated.getDescription());
    }

    @Test
    void updateThrowsForMissingRecord() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(RecordNotFoundException.class,
                () -> service.update(7L, new RecordRequest("Title", "Description")));
    }

    @Test
    void deleteRemovesMatchingRecord() {
        LabRecord existing = new LabRecord("Title", "Description");
        when(repository.findById(7L)).thenReturn(Optional.of(existing));

        service.delete(7L);

        verify(repository).delete(existing);
    }

    @Test
    void deleteThrowsForMissingRecord() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(RecordNotFoundException.class, () -> service.delete(7L));
    }
}
