package lk.ousl.eei6369.api.service;

import java.util.List;
import lk.ousl.eei6369.api.model.LabRecord;
import lk.ousl.eei6369.api.model.RecordRequest;
import lk.ousl.eei6369.api.repository.LabRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LabRecordService {
    private final LabRecordRepository repository;

    public LabRecordService(LabRecordRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<LabRecord> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public LabRecord findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }

    public LabRecord create(RecordRequest request) {
        return repository.save(new LabRecord(request.title().trim(), request.description().trim()));
    }

    public LabRecord update(Long id, RecordRequest request) {
        LabRecord existing = findById(id);
        existing.setTitle(request.title().trim());
        existing.setDescription(request.description().trim());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
