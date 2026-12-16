package br.com.desafio.gestaoeventos.event.infrastructure;

import br.com.desafio.gestaoeventos.event.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}
