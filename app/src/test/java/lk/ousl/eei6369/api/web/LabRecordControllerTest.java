package lk.ousl.eei6369.api.web;

import java.lang.reflect.Field;
import java.util.List;
import lk.ousl.eei6369.api.model.LabRecord;
import lk.ousl.eei6369.api.service.LabRecordService;
import lk.ousl.eei6369.api.service.RecordNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LabRecordControllerTest {
    private LabRecordService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(LabRecordService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new LabRecordController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void listReturnsAllRecords() throws Exception {
        when(service.findAll()).thenReturn(List.of(record(12L, "Title", "Description")));

        mockMvc.perform(get("/api/records"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(12))
                .andExpect(jsonPath("$[0].title").value("Title"));
    }

    @Test
    void getReturnsRecord() throws Exception {
        when(service.findById(12L)).thenReturn(record(12L, "Title", "Description"));

        mockMvc.perform(get("/api/records/12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Description"));
    }

    @Test
    void missingRecordReturnsProblemDetail() throws Exception {
        when(service.findById(12L)).thenThrow(new RecordNotFoundException(12L));

        mockMvc.perform(get("/api/records/12"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Record 12 was not found"));
    }

    @Test
    void createReturnsCreatedResourceAndLocation() throws Exception {
        when(service.create(any())).thenReturn(record(12L, "Title", "Description"));

        mockMvc.perform(post("/api/records")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Title\",\"description\":\"Description\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/records/12"))
                .andExpect(jsonPath("$.id").value(12));
    }

    @Test
    void invalidCreateReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/records")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\" \",\"description\":\"Description\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").exists());

        verify(service, never()).create(any());
    }

    @Test
    void updateReturnsUpdatedRecord() throws Exception {
        when(service.update(org.mockito.ArgumentMatchers.eq(12L), any()))
                .thenReturn(record(12L, "Updated", "New description"));

        mockMvc.perform(put("/api/records/12")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated\",\"description\":\"New description\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/records/12"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(service).delete(12L);
    }

    private static LabRecord record(Long id, String title, String description) throws Exception {
        LabRecord record = new LabRecord(title, description);
        Field idField = LabRecord.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(record, id);
        return record;
    }
}
