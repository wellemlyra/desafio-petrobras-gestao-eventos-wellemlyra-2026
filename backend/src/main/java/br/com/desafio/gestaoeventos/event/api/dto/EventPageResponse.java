package br.com.desafio.gestaoeventos.event.api.dto;

import br.com.desafio.gestaoeventos.event.api.EventMapper;
import br.com.desafio.gestaoeventos.event.domain.Event;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import org.springframework.data.domain.Page;

@Schema(name = "EventPageResponse")
public record EventPageResponse(
        List<EventResponse> content,
        @Schema(example = "0") int page,
        @Schema(example = "10") int size,
        @Schema(example = "1") long totalElements,
        @Schema(example = "1") int totalPages
) {

    public static EventPageResponse from(Page<Event> page) {
        List<EventResponse> content = page.getContent().stream()
                .map(EventMapper::toResponse)
                .toList();
        return new EventPageResponse(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
