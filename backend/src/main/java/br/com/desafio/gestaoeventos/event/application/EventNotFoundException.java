package br.com.desafio.gestaoeventos.event.application;

public class EventNotFoundException extends RuntimeException {

    private final Long id;

    public EventNotFoundException(Long id) {
        super("Evento %d não encontrado.".formatted(id));
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
