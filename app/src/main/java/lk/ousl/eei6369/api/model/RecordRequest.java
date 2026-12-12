package lk.ousl.eei6369.api.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecordRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 2000) String description) { }
