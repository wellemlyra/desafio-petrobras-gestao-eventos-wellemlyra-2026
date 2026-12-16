package br.com.desafio.gestaoeventos.event.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Schema(name = "EventUpdateRequest", description = "Substituição dos dados de um evento, com controle de versão")
public record EventUpdateRequest(
        @Schema(example = "Oficina de arquitetura", maxLength = 100)
        @NotBlank(message = "Informe o título.")
        @Size(max = 100, message = "O título pode ter no máximo 100 caracteres.")
        String title,

        @Schema(example = "Encontro para revisar o desenho da API.", maxLength = 1000)
        @Size(max = 1000, message = "A descrição pode ter no máximo 1000 caracteres.")
        String description,

        @Schema(example = "2026-12-20T14:30:00")
        @NotNull(message = "Informe a data e a hora.")
        @FutureOrPresent(message = "A data do evento não pode estar no passado.")
        LocalDateTime eventDateTime,

        @Schema(example = "Edifício sede, auditório 2", maxLength = 200)
        @NotBlank(message = "Informe o local.")
        @Size(max = 200, message = "O local pode ter no máximo 200 caracteres.")
        String location,

        @Schema(example = "0", description = "Versão recebida na última leitura. Evita sobrescrever uma alteração concorrente.")
        @NotNull(message = "Informe a versão do evento.")
        @PositiveOrZero(message = "A versão do evento é inválida.")
        Long version
) {
}
