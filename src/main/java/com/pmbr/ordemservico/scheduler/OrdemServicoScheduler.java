/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pmbr.ordemservico.repository.OrdemServicoAvaliacaoRepository;

import java.time.LocalDateTime;

@Service
public class OrdemServicoScheduler {

    private final OrdemServicoAvaliacaoRepository repository;

    public OrdemServicoScheduler(OrdemServicoAvaliacaoRepository repository) {
        this.repository = repository;
    }

    @Scheduled(cron = "0 0 2 * * *") // roda todo dia às 02:00
    @Transactional
    public void fecharOSAntigas() {
        LocalDateTime limite = LocalDateTime.now().minusDays(1);
        int qtd = repository.atualizarOSExpiradas(limite);
        System.out.println("✅ OS atualizadas automaticamente: " + qtd);
    }
}
