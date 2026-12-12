package lk.ousl.eei6369.api.web;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lk.ousl.eei6369.api.model.LabRecord;
import lk.ousl.eei6369.api.model.RecordRequest;
import lk.ousl.eei6369.api.service.LabRecordService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/records")
public class LabRecordController {
    private final LabRecordService service;

    public LabRecordController(LabRecordService service) {
        this.service = service;
    }

    @GetMapping
    public List<LabRecord> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public LabRecord get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<LabRecord> create(@Valid @RequestBody RecordRequest request) {
        LabRecord created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public LabRecord update(@PathVariable Long id, @Valid @RequestBody RecordRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
