package br.com.desafio.gestaoeventos.event.domain;

public class InvalidEventException extends RuntimeException {

    public InvalidEventException(String message) {
        super(message);
    }
}
