package br.com.desafio.gestaoeventos.event.api;

import br.com.desafio.gestaoeventos.event.api.dto.EventResponse;
import br.com.desafio.gestaoeventos.event.domain.Event;

public final class EventMapper {

    private EventMapper() {
    }

    public static EventResponse toResponse(Event event) {
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getEventDateTime(),
                event.getLocation(),
                event.getCreatedAt(),
                event.getUpdatedAt(),
                event.getVersion());
    }
}
