package com.show.ingressos.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Table(name = "eventos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Evento implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String nome;
    
    @Column(name = "ingressos_disponiveis", nullable = false)
    private Integer ingressosDisponiveis;
    
    @Version
    @Column(name = "versao")
    private Integer versao;
    
    // Construtor sem ID (para criar novo evento)
    public Evento(String nome, Integer ingressosDisponiveis) {
        this.nome = nome;
        this.ingressosDisponiveis = ingressosDisponiveis;
        this.versao = 0;
    }
}