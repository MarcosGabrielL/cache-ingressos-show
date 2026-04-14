package com.show.ingressos.repository;

import com.show.ingressos.model.Evento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EventoRepository extends JpaRepository<Evento, Long> {
    
    // Lock Otimista (usando @Version)
    @Lock(LockModeType.OPTIMISTIC)
    @Query("SELECT e FROM Evento e WHERE e.id = :id")
    Optional<Evento> findByIdWithOptimisticLock(@Param("id") Long id);
    
    // Lock Pessimista (alternativa para comparação)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Evento e WHERE e.id = :id")
    Optional<Evento> findByIdWithPessimisticLock(@Param("id") Long id);
    
    // Verificar se tem estoque
    @Query("SELECT e.ingressosDisponiveis FROM Evento e WHERE e.id = :id")
    Optional<Integer> checkEstoque(@Param("id") Long id);
}