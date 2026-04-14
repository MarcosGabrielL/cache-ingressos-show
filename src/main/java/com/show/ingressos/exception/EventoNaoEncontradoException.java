package com.show.ingressos.exception;

public class EventoNaoEncontradoException extends RuntimeException {
    
    public EventoNaoEncontradoException(Long id) {
        super("Evento com ID " + id + " não encontrado");
    }
}