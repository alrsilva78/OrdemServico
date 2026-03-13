/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pmbr.ordemservico.entity.DefeitoApresentado;
import com.pmbr.ordemservico.repository.DefeitoApresentadoRepository;

@RestController

@RequestMapping("/api/defeitos")
public class DefeitoApiController {

    @Autowired
    private DefeitoApresentadoRepository defeitoRepo;

    @GetMapping
    public ResponseEntity<List<DefeitoApresentado>> listarDefeitos() {
        List<DefeitoApresentado> defeitos = defeitoRepo.findAll();
        return ResponseEntity.ok(defeitos);
    }
}
