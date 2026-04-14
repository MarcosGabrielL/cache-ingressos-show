package com.show.ingressos.service;

import com.show.ingressos.dto.CompraResponseDTO;
import com.show.ingressos.exception.EventoNaoEncontradoException;
import com.show.ingressos.exception.LockAcquisitionException;
import com.show.ingressos.exception.SemEstoqueException;
import com.show.ingressos.model.Evento;
import com.show.ingressos.repository.EventoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompraService {
    
    private final EventoRepository eventoRepository;
    private final RedissonClient redissonClient;
    private final EventoService eventoService;
    
    /**
     * Método principal que escolhe qual tipo de lock usar
     */
    public CompraResponseDTO comprarIngresso(Long eventoId, Integer quantidade, String tipoLock) {
        long inicio = System.currentTimeMillis();
        
        try {
            switch (tipoLock.toUpperCase()) {
                case "REDIS":
                    return comprarComLockRedis(eventoId, quantidade);
                case "OTIMISTA":
                    return comprarComLockOtimista(eventoId, quantidade);
                case "PESSIMISTA":
                    return comprarComLockPessimista(eventoId, quantidade);
                default:
                    return comprarComLockRedis(eventoId, quantidade);
            }
        } catch (Exception e) {
            log.error("Erro na compra: {}", e.getMessage());
            long tempo = System.currentTimeMillis() - inicio;
            return new CompraResponseDTO(false, "Erro: " + e.getMessage(), null, tipoLock, tempo);
        }
    }
    
    /**
     * 1. LOCK DISTRIBUÍDO COM REDISSON (Recomendado para sistemas distribuídos)
     */
    public CompraResponseDTO comprarComLockRedis(Long eventoId, Integer quantidade) {
        long inicio = System.currentTimeMillis();
        RLock lock = redissonClient.getLock("lock:evento:" + eventoId);
        
        log.info("🔒 Tentando adquirir lock Redis para evento {}", eventoId);
        
        try {
            // Tenta adquirir o lock com timeout de 5 segundos
            boolean lockAdquirido = lock.tryLock(5, 10, TimeUnit.SECONDS);
            
            if (!lockAdquirido) {
                throw new LockAcquisitionException("Não foi possível adquirir o lock para o evento " + eventoId);
            }
            
            log.info("✅ Lock Redis adquirido com sucesso!");
            
            // Processar a compra
            Evento evento = eventoService.buscarEventoEntity(eventoId);
            
            if (evento.getIngressosDisponiveis() >= quantidade) {
                evento.setIngressosDisponiveis(evento.getIngressosDisponiveis() - quantidade);
                eventoRepository.save(evento);
                
                // Limpar cache após compra
                eventoService.limparCacheEvento(eventoId);
                
                long tempo = System.currentTimeMillis() - inicio;
                log.info("✅ Compra realizada com REDIS LOCK! Ingressos restantes: {}", evento.getIngressosDisponiveis());
                
                return new CompraResponseDTO(
                    true, 
                    "Compra realizada com sucesso!", 
                    evento.getIngressosDisponiveis(),
                    "REDIS",
                    tempo
                );
            } else {
                throw new SemEstoqueException(eventoId, quantidade, evento.getIngressosDisponiveis());
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LockAcquisitionException("Erro ao aguardar lock: " + e.getMessage());
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("🔓 Lock Redis liberado");
            }
        }
    }
    
    /**
     * 2. LOCK OTIMISTA (Usando @Version do JPA)
     */
    @Transactional
    public CompraResponseDTO comprarComLockOtimista(Long eventoId, Integer quantidade) {
        long inicio = System.currentTimeMillis();
        
        log.info("🔒 Tentando compra com LOCK OTIMISTA para evento {}", eventoId);
        
        try {
            // Buscar com lock otimista
            Evento evento = eventoRepository.findByIdWithOptimisticLock(eventoId)
                .orElseThrow(() -> new EventoNaoEncontradoException(eventoId));
            
            if (evento.getIngressosDisponiveis() >= quantidade) {
                evento.setIngressosDisponiveis(evento.getIngressosDisponiveis() - quantidade);
                eventoRepository.save(evento);
                
                eventoService.limparCacheEvento(eventoId);
                
                long tempo = System.currentTimeMillis() - inicio;
                log.info("✅ Compra realizada com LOCK OTIMISTA! Versão: {}", evento.getVersao());
                
                return new CompraResponseDTO(
                    true,
                    "Compra realizada com Lock Otimista!",
                    evento.getIngressosDisponiveis(),
                    "OTIMISTA",
                    tempo
                );
            } else {
                throw new SemEstoqueException(eventoId, quantidade, evento.getIngressosDisponiveis());
            }
            
        } catch (ObjectOptimisticLockingFailureException e) {
            long tempo = System.currentTimeMillis() - inicio;
            log.warn("⚠️ Conflito no Lock Otimista! Outra transação modificou o registro.");
            return new CompraResponseDTO(
                false,
                "Falha no Lock Otimista: Conflito de concorrência. Tente novamente!",
                null,
                "OTIMISTA",
                tempo
            );
        }
    }
    
    /**
     * 3. LOCK PESSIMISTA (Bloqueia o registro no banco)
     */
    @Transactional
    public CompraResponseDTO comprarComLockPessimista(Long eventoId, Integer quantidade) {
        long inicio = System.currentTimeMillis();
        
        log.info("🔒 Tentando compra com LOCK PESSIMISTA para evento {}", eventoId);
        
        try {
            // Buscar com lock pessimista (SELECT FOR UPDATE)
            Evento evento = eventoRepository.findByIdWithPessimisticLock(eventoId)
                .orElseThrow(() -> new EventoNaoEncontradoException(eventoId));
            
            if (evento.getIngressosDisponiveis() >= quantidade) {
                evento.setIngressosDisponiveis(evento.getIngressosDisponiveis() - quantidade);
                eventoRepository.save(evento);
                
                eventoService.limparCacheEvento(eventoId);
                
                long tempo = System.currentTimeMillis() - inicio;
                log.info("✅ Compra realizada com LOCK PESSIMISTA! Ingressos restantes: {}", 
                         evento.getIngressosDisponiveis());
                
                return new CompraResponseDTO(
                    true,
                    "Compra realizada com Lock Pessimista!",
                    evento.getIngressosDisponiveis(),
                    "PESSIMISTA",
                    tempo
                );
            } else {
                throw new SemEstoqueException(eventoId, quantidade, evento.getIngressosDisponiveis());
            }
            
        } catch (Exception e) {
            long tempo = System.currentTimeMillis() - inicio;
            log.error("Erro no Lock Pessimista: {}", e.getMessage());
            return new CompraResponseDTO(
                false,
                "Erro no Lock Pessimista: " + e.getMessage(),
                null,
                "PESSIMISTA",
                tempo
            );
        }
    }
}