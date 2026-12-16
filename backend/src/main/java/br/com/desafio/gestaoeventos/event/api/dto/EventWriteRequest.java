package br.com.desafio.gestaoeventos.event.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Schema(name = "EventWriteRequest", description = "Dados para criar um evento")
public record EventWriteRequest(
        @Schema(example = "Oficina de arquitetura", maxLength = 100)
        @NotBlank(message = "Informe o título.")
        @Size(max = 100, message = "O título pode ter no máximo 100 caracteres.")
        String title,

        @Schema(example = "Encontro para revisar o desenho da API.", maxLength = 1000)
        @Size(max = 1000, message = "A descrição pode ter no máximo 1000 caracteres.")
        String description,

        @Schema(example = "2026-12-20T14:30:00", description = "Horário civil de America/Sao_Paulo, sem fuso")
        @NotNull(message = "Informe a data e a hora.")
        @FutureOrPresent(message = "A data do evento não pode estar no passado.")
        LocalDateTime eventDateTime,

        @Schema(example = "Edifício sede, auditório 2", maxLength = 200)
        @NotBlank(message = "Informe o local.")
        @Size(max = 200, message = "O local pode ter no máximo 200 caracteres.")
        String location
) {
}
