package com.show.ingressos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CompraRequestDTO {
    
    @NotNull(message = "ID do evento é obrigatório")
    private Long eventoId;
    
    @NotNull(message = "Quantidade é obrigatória")
    @Min(value = 1, message = "Quantidade mínima é 1 ingresso")
    private Integer quantidade;
    
    private String tipoLock = "REDIS"; // REDIS, OTIMISTA, PESSIMISTA
}