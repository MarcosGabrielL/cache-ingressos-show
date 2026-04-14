package com.show.ingressos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompraResponseDTO {
    private boolean sucesso;
    private String mensagem;
    private Integer ingressosRestantes;
    private String lockUtilizado;
    private Long tempoExecucaoMs;
}