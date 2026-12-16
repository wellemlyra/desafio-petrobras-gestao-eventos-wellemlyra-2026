package br.com.desafio.gestaoeventos.event.application;

import br.com.desafio.gestaoeventos.event.api.EventMapper;
import br.com.desafio.gestaoeventos.event.api.dto.EventPageResponse;
import br.com.desafio.gestaoeventos.event.api.dto.EventResponse;
import br.com.desafio.gestaoeventos.event.api.dto.EventUpdateRequest;
import br.com.desafio.gestaoeventos.event.api.dto.EventWriteRequest;
import br.com.desafio.gestaoeventos.event.domain.Event;
import br.com.desafio.gestaoeventos.event.infrastructure.EventRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {

    private final EventRepository repository;
    private final Clock clock;

    public EventService(EventRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public EventPageResponse list(int page, int size) {
        PageRequest request = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Order.asc("eventDateTime"), Sort.Order.asc("id")));
        return EventPageResponse.from(repository.findAll(request));
    }

    @Transactional(readOnly = true)
    public EventResponse findById(Long id) {
        return EventMapper.toResponse(requireEvent(id));
    }

    @Transactional
    public EventResponse create(EventWriteRequest request) {
        Event event = Event.schedule(
                request.title(),
                request.description(),
                request.eventDateTime(),
                request.location());
        return EventMapper.toResponse(repository.save(event));
    }

    @Transactional
    public EventResponse update(Long id, EventUpdateRequest request) {
        Event event = requireEvent(id);
        if (!Objects.equals(event.getVersion(), request.version())) {
            throw new ObjectOptimisticLockingFailureException(Event.class, id);
        }
        event.changeDetails(
                request.title(),
                request.description(),
                request.eventDateTime(),
                request.location());
        return EventMapper.toResponse(repository.saveAndFlush(event));
    }

    @Transactional
    public void delete(Long id) {
        Event event = requireEvent(id);
        event.markDeleted(LocalDateTime.now(clock));
        repository.saveAndFlush(event);
    }

    private Event requireEvent(Long id) {
        return repository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
    }
}
