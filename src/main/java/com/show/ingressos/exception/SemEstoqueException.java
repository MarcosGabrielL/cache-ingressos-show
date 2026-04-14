package com.show.ingressos.exception;

public class SemEstoqueException extends RuntimeException {
    
    public SemEstoqueException(String message) {
        super(message);
    }
    
    public SemEstoqueException(Long eventoId, Integer solicitado, Integer disponivel) {
        super(String.format("Evento %d: Estoque insuficiente! Solicitado: %d, Disponível: %d", 
              eventoId, solicitado, disponivel));
    }
}