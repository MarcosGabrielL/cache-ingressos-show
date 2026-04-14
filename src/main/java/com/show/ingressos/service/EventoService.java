package com.show.ingressos.service;

import com.show.ingressos.dto.EventoResponseDTO;
import com.show.ingressos.exception.EventoNaoEncontradoException;
import com.show.ingressos.model.Evento;
import com.show.ingressos.repository.EventoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventoService {
    
    private final EventoRepository eventoRepository;
    
    /**
     * Busca evento por ID com CACHE
     * @Cacheable: Armazena o resultado no Redis
     * A primeira chamada demora, as próximas são instantâneas
     */
    @Cacheable(value = "evento", key = "#id", unless = "#result == null")
    public EventoResponseDTO buscarEventoComCache(Long id) {
        log.info("🔍 BUSCANDO NO BANCO DE DADOS (CACHE MISS) - Evento ID: {}", id);
        
        // Simulando uma operação demorada (2 segundos)
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new EventoNaoEncontradoException(id));
        
        log.info("✅ Evento encontrado: {} - Ingressos: {}", 
                 evento.getNome(), evento.getIngressosDisponiveis());
        
        return new EventoResponseDTO(
            evento.getId(),
            evento.getNome(),
            evento.getIngressosDisponiveis(),
            evento.getVersao()
        );
    }
    
    /**
     * Busca evento SEM cache (para comparação)
     */
    public EventoResponseDTO buscarEventoSemCache(Long id) {
        log.info("🔍 BUSCANDO NO BANCO (SEM CACHE) - Evento ID: {}", id);
        
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new EventoNaoEncontradoException(id));
        
        return new EventoResponseDTO(
            evento.getId(),
            evento.getNome(),
            evento.getIngressosDisponiveis(),
            evento.getVersao()
        );
    }
    
    /**
     * Limpa o cache do evento específico
     * Deve ser chamado após uma compra
     */
    @CacheEvict(value = "evento", key = "#id")
    public void limparCacheEvento(Long id) {
        log.info("🗑️ Cache removido para o evento ID: {}", id);
    }
    
    /**
     * Limpa todo o cache de eventos
     */
    @CacheEvict(value = "evento", allEntries = true)
    public void limparTodosCaches() {
        log.info("🗑️ Todos os caches de evento foram removidos");
    }
    
    /**
     * Busca evento direto do banco (sem cache) para operações internas
     */
    @Transactional(readOnly = true)
    public Evento buscarEventoEntity(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new EventoNaoEncontradoException(id));
    }
    
    /**
     * Verifica estoque disponível
     */
    public Integer verificarEstoque(Long id) {
        return eventoRepository.checkEstoque(id)
                .orElseThrow(() -> new EventoNaoEncontradoException(id));
    }
}