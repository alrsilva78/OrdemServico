/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pmbr.ordemservico.entity.Secretaria;
import com.pmbr.ordemservico.repository.LocalRepository;
import com.pmbr.ordemservico.repository.SecretariaRepository;
import com.pmbr.ordemservico.entity.Local;


@RestController
@RequestMapping("/api/locais")

public class LocalApiController {


    @Autowired
    private LocalRepository localRepository;

    @Autowired
    private SecretariaRepository secretariaRepository;

    @GetMapping("/secretaria")
    public ResponseEntity<?> secretariaPorLocal(@RequestParam String local) {
        Optional<Local> localOpt = localRepository.findByLocNome(local);
        if (localOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Local não encontrado");
        }

        Long secId = localOpt.get().getSecId();
        Optional<Secretaria> secOpt = secretariaRepository.findById(secId);

        if (secOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Secretaria não encontrada para o local");
        }

        return ResponseEntity.ok(secOpt.get());
    }

}
