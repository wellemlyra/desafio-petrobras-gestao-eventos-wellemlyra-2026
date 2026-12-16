package br.com.desafio.gestaoeventos.event.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(name = "EventResponse")
public record EventResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Oficina de arquitetura") String title,
        @Schema(example = "Encontro para revisar o desenho da API.") String description,
        @Schema(example = "2026-12-20T14:30:00") LocalDateTime eventDateTime,
        @Schema(example = "Edifício sede, auditório 2") String location,
        @Schema(example = "2026-12-15T11:00:00") LocalDateTime createdAt,
        @Schema(example = "2026-12-15T11:00:00") LocalDateTime updatedAt,
        @Schema(example = "0") Long version
) {
}
