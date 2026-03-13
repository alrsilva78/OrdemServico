/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import jakarta.annotation.PostConstruct;

@EnableScheduling  // 🔹 habilita agendamento de tarefas
@SpringBootApplication
public class OrdemservicoApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrdemservicoApplication.class, args);
    }

     @PostConstruct
    public void init() {
        // 🔹 Força a JVM inteira a trabalhar no timezone de São Paulo
        TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
        System.out.println("✅ Timezone definido para: " + TimeZone.getDefault().getID());
    }
}

