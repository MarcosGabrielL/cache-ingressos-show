package com.show.ingressos.controller;

import com.show.ingressos.dto.CompraRequestDTO;
import com.show.ingressos.dto.CompraResponseDTO;
import com.show.ingressos.service.CompraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/compras")
@RequiredArgsConstructor
@Slf4j
public class CompraController {
    
    private final CompraService compraService;
    
    /**
     * Endpoint para comprar ingresso
     * POST http://localhost:8080/api/compras
     * Body: {
     *   "eventoId": 1,
     *   "quantidade": 1,
     *   "tipoLock": "REDIS"
     * }
     */
    @PostMapping
    public ResponseEntity<CompraResponseDTO> comprar(@Valid @RequestBody CompraRequestDTO request) {
        log.info("📦 Requisição de compra: Evento={}, Quantidade={}, Lock={}", 
                 request.getEventoId(), request.getQuantidade(), request.getTipoLock());
        
        CompraResponseDTO response = compraService.comprarIngresso(
            request.getEventoId(),
            request.getQuantidade(),
            request.getTipoLock()
        );
        
        return ResponseEntity.ok(response);
    }
}