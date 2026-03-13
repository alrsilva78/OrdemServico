/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.pmbr.ordemservico.dto.OrdemServicoDTO;
import com.pmbr.ordemservico.entity.OrdemServico;
import com.pmbr.ordemservico.repository.OrdemEmServicoRepository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrdemEmServicoService {

    private static final int STATUS = 2; // 2 = Em Serviço

    @Autowired
    private OrdemEmServicoRepository repo;

    /* ======================================================
       🔹 LISTAGEM NORMAL (todas as OS em serviço)
       ====================================================== */
    public List<OrdemServicoDTO> listarPaginado(int page, int size, String local) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Object[]> res = repo.findByStatusAndLocal(STATUS, local, pageable);

        return res.stream()
                  .map(this::convertToDTO)
                  .collect(Collectors.toList());
    }

    public int totalPaginas(int size, String local) {
        long total = repo.countByStatusAndLocal(STATUS, local);
        return total == 0 ? 1 : (int) Math.ceil((double) total / size);
    }

    /* ======================================================
       🔸 NOVO: LISTAGEM SOMENTE DE OS EXTERNAS
       ====================================================== */
    public List<OrdemServicoDTO> listarPaginadoExterno(int page, int size, String local, boolean externo) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Object[]> res = repo.findByStatusAndLocalAndExterno(STATUS, local, externo, pageable);

        return res.stream()
                  .map(this::convertToDTO)
                  .collect(Collectors.toList());
    }

    public int totalPaginasExterno(int size, String local, boolean externo) {
        long total = repo.countByStatusAndLocalAndExterno(STATUS, local, externo);
        return total == 0 ? 1 : (int) Math.ceil((double) total / size);
    }

    /* ======================================================
       🔹 Conversão de resultado da query para DTO
       ====================================================== */
    private OrdemServicoDTO convertToDTO(Object[] result) {
        // IMPORTANTE: a ordem dos índices segue o SELECT no repository
        OrdemServico ordemServico = (OrdemServico) result[0];
        String usuNome        = (String) result[1]; 
        String usuCelular     = (String) result[2];  
        String tecNome        = (String) result[3]; 
        String tecLab         = (String) result[4]; 
        String secNome        = (String) result[5]; 
        String patDescricao   = (String) result[6];
        String patTombo       = (String) result[7]; 
        String patLocNome     = (String) result[8];
        String patLocEndereco = (String) result[9];   
        String defNome        = (String) result[10];
        String tppNome        = (String) result[11];
        String odsNomeContato = (String) result[12];
        String odsContato     = (String) result[13];

        OrdemServicoDTO dto = new OrdemServicoDTO();
        dto.setOdsId(ordemServico.getOdsId());
        dto.setOdsDataAbertura(ordemServico.getOdsDataAbertura());
        dto.setUsuIdAbertura(ordemServico.getUsuIdAbertura());
        dto.setUsuNomeAbertura(formatarNome(usuNome));
        dto.setUsu_celular(usuCelular);
        dto.setPatId(ordemServico.getPatId());
        dto.setPatDescricao(patDescricao != null ? patDescricao.toUpperCase() : null);
        dto.setPatTombo(patTombo); 
        dto.setTecNome(formatarNome(tecNome));
        dto.setTecLab(tecLab);
        dto.setSecNome(secNome != null ? secNome.toUpperCase() : null);
        dto.setLocNome(patLocNome != null ? patLocNome.toUpperCase() : null);
        dto.setLocEndereco(patLocEndereco != null ? patLocEndereco.toUpperCase() : null);
        dto.setDefNome(defNome);
        dto.setTpp_nome(tppNome);
        dto.setOdsDescricaoDefeito(ordemServico.getOdsDescricaoDefeito());
        dto.setOdsDescricaoServico(ordemServico.getOdsDescricaoServico() != null ? ordemServico.getOdsDescricaoServico() : "N/A");
        dto.setOds_descricao_lab(ordemServico.getOdsDescricaoLab() != null ? ordemServico.getOdsDescricaoLab() : "N/A");
        dto.setExterno(ordemServico.isExterno());
        dto.setOdsStatus(ordemServico.getOdsStatus());
        dto.setPrioridade(ordemServico.isPrioridade());
        dto.setOds_nome_contato(odsNomeContato);
        dto.setOds_contato(odsContato);

        return dto;
    }

    /*******************************Formata os Nomes*************************************************** */
    private String formatarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            return nome;
        }

        String[] partes = nome.toLowerCase().split(" ");
        StringBuilder resultado = new StringBuilder();

        for (String parte : partes) {
            if (!parte.isBlank()) {
                resultado.append(Character.toUpperCase(parte.charAt(0)))
                         .append(parte.substring(1))
                         .append(" ");
            }
        }

        return resultado.toString().trim();
    }
}
