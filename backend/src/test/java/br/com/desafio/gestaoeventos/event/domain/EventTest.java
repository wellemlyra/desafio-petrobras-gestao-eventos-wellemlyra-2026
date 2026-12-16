package br.com.desafio.gestaoeventos.event.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class EventTest {

    private final LocalDateTime when = LocalDateTime.of(2026, 12, 20, 14, 30);

    @Test
    void scheduleTrimsTextAndDropsBlankDescription() {
        Event event = Event.schedule("  Oficina  ", "   ", when, "  Auditório  ");

        assertThat(event.getTitle()).isEqualTo("Oficina");
        assertThat(event.getDescription()).isNull();
        assertThat(event.getLocation()).isEqualTo("Auditório");
        assertThat(event.getEventDateTime()).isEqualTo(when);
        assertThat(event.isDeleted()).isFalse();
    }

    @Test
    void scheduleRejectsBlankTitle() {
        assertThatThrownBy(() -> Event.schedule("  ", "Descrição", when, "Sala"))
                .isInstanceOf(InvalidEventException.class)
                .hasMessage("Informe o título.");
    }

    @Test
    void changeDetailsReplacesTheSchedule() {
        Event event = Event.schedule("Oficina", "Roteiro", when, "Sala 1");

        event.changeDetails("Palestra", null, when.plusDays(1), "Sala 2");

        assertThat(event.getTitle()).isEqualTo("Palestra");
        assertThat(event.getDescription()).isNull();
        assertThat(event.getEventDateTime()).isEqualTo(when.plusDays(1));
        assertThat(event.getLocation()).isEqualTo("Sala 2");
    }

    @Test
    void markDeletedIsIdempotent() {
        Event event = Event.schedule("Oficina", null, when, "Sala");
        LocalDateTime deletedAt = when.minusDays(1);

        event.markDeleted(deletedAt);
        event.markDeleted(deletedAt.plusHours(2));

        assertThat(event.isDeleted()).isTrue();
        assertThat(event.getDeletedAt()).isEqualTo(deletedAt);
    }
}
