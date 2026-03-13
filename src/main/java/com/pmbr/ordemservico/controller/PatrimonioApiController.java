/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pmbr.ordemservico.entity.Local;
import com.pmbr.ordemservico.entity.Patrimonio;
import com.pmbr.ordemservico.entity.TipoPatrimonio;
import com.pmbr.ordemservico.repository.LocalRepository;
import com.pmbr.ordemservico.repository.PatrimonioRepository;
import com.pmbr.ordemservico.repository.TipoPatrimonioRepository;

@RestController
@RequestMapping("/api/patrimonios")
public class PatrimonioApiController {

    @Autowired
    private PatrimonioRepository patrimonioRepository;

    @Autowired
    private LocalRepository localRepository;
    
    @Autowired
    private TipoPatrimonioRepository tipoPatrimonioRepository;

    @GetMapping("/por-local")
public ResponseEntity<?> buscarPorLocal(@RequestParam String local) {
    Optional<Local> localOpt = localRepository.findByLocNome(local);

    if (localOpt.isEmpty()) {
        return ResponseEntity.status(404).body("Local não encontrado");
    }

    Local localSelecionado = localOpt.get();
    Long locId = localSelecionado.getLocId();
    Long secId = localSelecionado.getSecId(); 

    // Novo método de repositório, filtrando por locId E secId
    List<Patrimonio> lista = patrimonioRepository.findByLocIdAndSecIdOrderByPatDescricaoAsc(locId, secId);

    if (lista.isEmpty()) {
        return ResponseEntity.ok().body(List.of());
    }

    return ResponseEntity.ok(lista);
}

    
    @GetMapping("/dados")
public ResponseEntity<?> getDadosPatrimonio(@RequestParam String tombo) {
    // Remove qualquer descrição adicional do tombo (parte antes do '-')
    String numeroTombo = tombo.split("-")[0].trim();
    
    Optional<Patrimonio> patrimonioOpt = patrimonioRepository.findByPatTombo(numeroTombo);
    
    if (patrimonioOpt.isEmpty()) {
        return ResponseEntity.notFound().build();
    }
    
    Patrimonio patrimonio = patrimonioOpt.get();
    TipoPatrimonio tipoPatrimonio = tipoPatrimonioRepository.findById(patrimonio.getTppId())
        .orElse(null);
    
    PatrimonioResponse response = new PatrimonioResponse();
    response.setNumeroPatrimonio(patrimonio.getPatTombo());
    response.setTipoPatrimonio(tipoPatrimonio != null ? tipoPatrimonio.getTppNome() : "Desconhecido");
    response.setDescricao(patrimonio.getPatDescricao());
    
    return ResponseEntity.ok(response);
}
    
    // Classe DTO para a resposta
    public static class PatrimonioResponse {
        private String numeroPatrimonio;
        private String tipoPatrimonio;
        private String descricao;
        
        // Getters e Setters
        public String getNumeroPatrimonio() {
            return numeroPatrimonio;
        }
        public void setNumeroPatrimonio(String numeroPatrimonio) {
            this.numeroPatrimonio = numeroPatrimonio;
        }
        public String getTipoPatrimonio() {
            return tipoPatrimonio;
        }
        public void setTipoPatrimonio(String tipoPatrimonio) {
            this.tipoPatrimonio = tipoPatrimonio;
        }
        public String getDescricao() {
            return descricao;
        }
        public void setDescricao(String descricao) {
            this.descricao = descricao;
        }
    }

    @GetMapping("/dados/{patId}")
public ResponseEntity<?> getDadosPatrimonioPorId(@PathVariable Long patId) {
    Optional<Patrimonio> patrimonioOpt = patrimonioRepository.findById(patId);

    if (patrimonioOpt.isEmpty()) {
        return ResponseEntity.notFound().build();
    }

    Patrimonio patrimonio = patrimonioOpt.get();
    TipoPatrimonio tipoPatrimonio = tipoPatrimonioRepository.findById(patrimonio.getTppId())
            .orElse(null);

    PatrimonioResponse response = new PatrimonioResponse();
    response.setNumeroPatrimonio(patrimonio.getPatTombo());
    response.setTipoPatrimonio(tipoPatrimonio != null ? tipoPatrimonio.getTppNome() : "Desconhecido");
    response.setDescricao(patrimonio.getPatDescricao());

    return ResponseEntity.ok(response);
}

}