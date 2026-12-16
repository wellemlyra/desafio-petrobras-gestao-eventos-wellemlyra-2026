package br.com.desafio.gestaoeventos.event.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.desafio.gestaoeventos.event.api.dto.EventPageResponse;
import br.com.desafio.gestaoeventos.event.api.dto.EventResponse;
import br.com.desafio.gestaoeventos.event.api.dto.EventWriteRequest;
import br.com.desafio.gestaoeventos.event.domain.Event;
import br.com.desafio.gestaoeventos.event.infrastructure.EventRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private static final LocalDateTime WHEN = LocalDateTime.of(2026, 12, 20, 14, 30);

    @Mock
    private EventRepository repository;

    private EventService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-15T15:00:00Z"), ZONE);
        service = new EventService(repository, clock);
    }

    @Test
    void createPersistsANormalizedEvent() {
        when(repository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));
        EventWriteRequest request = new EventWriteRequest("  Oficina  ", "  ", WHEN, "  Sala  ");

        EventResponse response = service.create(request);

        ArgumentCaptor<Event> captor = ArgumentCaptor.forClass(Event.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("Oficina");
        assertThat(captor.getValue().getDescription()).isNull();
        assertThat(captor.getValue().getLocation()).isEqualTo("Sala");
        assertThat(response.title()).isEqualTo("Oficina");
    }

    @Test
    void findByIdFailsWhenTheEventIsMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(9L))
                .isInstanceOf(EventNotFoundException.class)
                .hasMessage("Evento 9 não encontrado.");
    }

    @Test
    void deleteMarksTheEventWithoutRemovingTheRow() {
        Event event = Event.schedule("Oficina", "Descrição", WHEN, "Sala");
        when(repository.findById(4L)).thenReturn(Optional.of(event));
        when(repository.saveAndFlush(event)).thenReturn(event);

        service.delete(4L);

        assertThat(event.isDeleted()).isTrue();
        assertThat(event.getDeletedAt()).isEqualTo(LocalDateTime.of(2026, 12, 15, 12, 0));
        verify(repository, never()).delete(any());
        verify(repository, never()).deleteById(any());
    }

    @Test
    void listReturnsTheRepositoryPage() {
        Event event = Event.schedule("Oficina", "Descrição", WHEN, "Sala");
        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(event)));

        EventPageResponse page = service.list(0, 10);

        assertThat(page.content()).hasSize(1);
        assertThat(page.content().getFirst().title()).isEqualTo("Oficina");
        assertThat(page.totalElements()).isEqualTo(1);
        assertThat(page.page()).isZero();
    }
}
