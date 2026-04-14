package com.show.ingressos.controller;

import com.show.ingressos.dto.CompraResponseDTO;
import com.show.ingressos.service.CompraService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/teste")
@RequiredArgsConstructor
@Slf4j
public class TestConcorrenciaController {
    
    private final CompraService compraService;
    
    /**
     * Testa Race Condition com múltiplas threads simultâneas
     * POST http://localhost:8080/api/teste/race/{eventoId}?quantidadeThreads=15&tipoLock=REDIS
     */
    @PostMapping("/race/{eventoId}")
    public ResponseEntity<String> testarRaceCondition(
            @PathVariable Long eventoId,
            @RequestParam(defaultValue = "15") int quantidadeThreads,
            @RequestParam(defaultValue = "REDIS") String tipoLock) {
        
        log.info("========================================");
        log.info("🎯 INICIANDO TESTE DE RACE CONDITION");
        log.info("Evento ID: {}", eventoId);
        log.info("Threads: {}", quantidadeThreads);
        log.info("Tipo Lock: {}", tipoLock);
        log.info("========================================");
        
        ExecutorService executor = Executors.newFixedThreadPool(quantidadeThreads);
        List<CompletableFuture<CompraResponseDTO>> futures = new ArrayList<>();
        AtomicInteger sucessos = new AtomicInteger(0);
        AtomicInteger falhas = new AtomicInteger(0);
        
        long inicioTeste = System.currentTimeMillis();
        
        // Disparar várias compras simultâneas
        for (int i = 0; i < quantidadeThreads; i++) {
            final int threadNum = i;
            CompletableFuture<CompraResponseDTO> future = CompletableFuture.supplyAsync(() -> {
                log.info("Thread {} iniciando compra...", threadNum);
                CompraResponseDTO response = compraService.comprarIngresso(eventoId, 1, tipoLock);
                if (response.isSucesso()) {
                    sucessos.incrementAndGet();
                    log.info("✅ Thread {} - SUCESSO! Ingressos restantes: {}", 
                             threadNum, response.getIngressosRestantes());
                } else {
                    falhas.incrementAndGet();
                    log.warn("❌ Thread {} - FALHA: {}", threadNum, response.getMensagem());
                }
                return response;
            }, executor);
            futures.add(future);
        }
        
        // Aguardar todas as threads terminarem
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        executor.shutdown();
        
        long tempoTotal = System.currentTimeMillis() - inicioTeste;
        
        // Gerar relatório
        StringBuilder relatorio = new StringBuilder();
        relatorio.append("\n========================================\n");
        relatorio.append("📊 RELATÓRIO DO TESTE DE CONCORRÊNCIA\n");
        relatorio.append("========================================\n");
        relatorio.append("Lock utilizado: ").append(tipoLock).append("\n");
        relatorio.append("Total de requisições: ").append(quantidadeThreads).append("\n");
        relatorio.append("✅ Compras bem-sucedidas: ").append(sucessos.get()).append("\n");
        relatorio.append("❌ Compras falhas: ").append(falhas.get()).append("\n");
        relatorio.append("⏱️ Tempo total: ").append(tempoTotal).append("ms\n");
        relatorio.append("========================================\n");
        
        log.info(relatorio.toString());
        
        return ResponseEntity.ok(relatorio.toString());
    }
    
    /**
     * Testa os 3 tipos de lock para comparar
     * POST http://localhost:8080/api/teste/comparar-locks/1?threads=15
     */
    @PostMapping("/comparar-locks/{eventoId}")
    public ResponseEntity<String> compararLocks(
            @PathVariable Long eventoId,
            @RequestParam(defaultValue = "15") int threads) {
        
        StringBuilder resultado = new StringBuilder();
        resultado.append("\n🔬 COMPARAÇÃO ENTRE TIPOS DE LOCK\n");
        resultado.append("================================\n\n");
        
        String[] locks = {"REDIS", "OTIMISTA", "PESSIMISTA"};
        
        for (String lock : locks) {
            resultado.append("Testando LOCK ").append(lock).append(":\n");
            
            long inicio = System.currentTimeMillis();
            
            ExecutorService executor = Executors.newFixedThreadPool(threads);
            AtomicInteger sucessos = new AtomicInteger(0);
            
            for (int i = 0; i < threads; i++) {
                executor.submit(() -> {
                    CompraResponseDTO response = compraService.comprarIngresso(eventoId, 1, lock);
                    if (response.isSucesso()) {
                        sucessos.incrementAndGet();
                    }
                });
            }
            
            executor.shutdown();
            try {
                executor.awaitTermination(30, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            long tempo = System.currentTimeMillis() - inicio;
            resultado.append("  ✅ Sucessos: ").append(sucessos.get()).append("/").append(threads).append("\n");
            resultado.append("  ⏱️ Tempo: ").append(tempo).append("ms\n\n");
        }
        
        return ResponseEntity.ok(resultado.toString());
    }
}