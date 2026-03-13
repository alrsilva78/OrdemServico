/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.security.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pmbr.ordemservico.entity.Local;
import com.pmbr.ordemservico.repository.LocalRepository;

@RestController
public class LocalController {

    @Autowired
    private LocalRepository localRepository;

    @GetMapping("/api/locais")
    public List<Local> listarLocais() {
        return localRepository.findAllByOrderByLocNomeAsc();
    }
}
