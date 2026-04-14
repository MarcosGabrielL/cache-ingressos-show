package com.show.ingressos.loader;

import com.show.ingressos.model.Evento;
import com.show.ingressos.repository.EventoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {
    
    private final EventoRepository eventoRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Verificar se já existem eventos
        if (eventoRepository.count() == 0) {
            log.info("=== Carregando dados iniciais ===");
            
            // Criar evento com 10 ingressos
            Evento evento = new Evento("Rock in Rio 2024", 10);
            eventoRepository.save(evento);
            
            log.info("Evento criado: {} - Ingressos disponíveis: {}", 
                     evento.getNome(), evento.getIngressosDisponiveis());
            
            // Opcional: Criar mais eventos para teste
            Evento evento2 = new Evento("Lollapalooza 2024", 5);
            eventoRepository.save(evento2);
            
            log.info("Evento criado: {} - Ingressos disponíveis: {}", 
                     evento2.getNome(), evento2.getIngressosDisponiveis());
            
            log.info("=== Total de eventos: {} ===", eventoRepository.count());
        } else {
            log.info("Dados já existem no banco. Total de eventos: {}", 
                     eventoRepository.count());
        }
    }
}