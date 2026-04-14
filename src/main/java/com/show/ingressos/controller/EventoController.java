package com.show.ingressos.controller;

import com.show.ingressos.dto.EventoResponseDTO;
import com.show.ingressos.service.EventoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/eventos")
@RequiredArgsConstructor
@Slf4j
public class EventoController {
    
    private final EventoService eventoService;
    
    /**
     * Endpoint com CACHE - Primeira vez demora, depois é rápido
     * GET http://localhost:8080/api/eventos/1/com-cache
     */
    @GetMapping("/{id}/com-cache")
    public ResponseEntity<EventoResponseDTO> buscarComCache(@PathVariable Long id) {
        long inicio = System.currentTimeMillis();
        
        EventoResponseDTO evento = eventoService.buscarEventoComCache(id);
        
        long tempo = System.currentTimeMillis() - inicio;
        log.info("⏱️ Requisição com cache levou {} ms", tempo);
        
        return ResponseEntity.ok(evento);
    }
    
    /**
     * Endpoint SEM CACHE - Sempre demora
     * GET http://localhost:8080/api/eventos/1/sem-cache
     */
    @GetMapping("/{id}/sem-cache")
    public ResponseEntity<EventoResponseDTO> buscarSemCache(@PathVariable Long id) {
        long inicio = System.currentTimeMillis();
        
        EventoResponseDTO evento = eventoService.buscarEventoSemCache(id);
        
        long tempo = System.currentTimeMillis() - inicio;
        log.info("⏱️ Requisição sem cache levou {} ms", tempo);
        
        return ResponseEntity.ok(evento);
    }
    
    /**
     * Limpar cache de um evento específico
     * DELETE http://localhost:8080/api/eventos/1/cache
     */
    @DeleteMapping("/{id}/cache")
    public ResponseEntity<String> limparCache(@PathVariable Long id) {
        eventoService.limparCacheEvento(id);
        return ResponseEntity.ok("Cache do evento " + id + " foi removido!");
    }
    
    /**
     * Limpar todos os caches
     * DELETE http://localhost:8080/api/eventos/cache/limpar-todos
     */
    @DeleteMapping("/cache/limpar-todos")
    public ResponseEntity<String> limparTodosCaches() {
        eventoService.limparTodosCaches();
        return ResponseEntity.ok("Todos os caches foram removidos!");
    }
    
    /**
     * Verificar estoque
     * GET http://localhost:8080/api/eventos/1/estoque
     */
    @GetMapping("/{id}/estoque")
    public ResponseEntity<String> verificarEstoque(@PathVariable Long id) {
        Integer estoque = eventoService.verificarEstoque(id);
        return ResponseEntity.ok("Estoque disponível: " + estoque + " ingressos");
    }
    
    @GetMapping("/comparar/{id}")
    public ResponseEntity<String> compararPerformance(@PathVariable Long id) {
        StringBuilder sb = new StringBuilder();
        
        // Teste com cache
        long inicio1 = System.currentTimeMillis();
        eventoService.buscarEventoComCache(id);
        long tempo1 = System.currentTimeMillis() - inicio1;
        
        // Teste sem cache
        long inicio2 = System.currentTimeMillis();
        eventoService.buscarEventoSemCache(id);
        long tempo2 = System.currentTimeMillis() - inicio2;
         
        sb.append("=== COMPARAÇÃO DE PERFORMANCE ===\n");
        sb.append("Com cache: ").append(tempo1).append("ms\n");
        sb.append("Sem cache: ").append(tempo2).append("ms\n");
        sb.append("Ganho: ").append(tempo2 - tempo1).append("ms mais rápido com cache!\n");
        
        return ResponseEntity.ok(sb.toString());
    }
}