/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.service;

import com.pmbr.ordemservico.dto.OrdemServicoDTO;
import com.pmbr.ordemservico.entity.OrdemServico;
import com.pmbr.ordemservico.repository.OrdemServicoAnaliticoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrdemServicoAnaliticoService {

    @Autowired
    private OrdemServicoAnaliticoRepository repo;

    // ======== LISTAR PAGINADO ========
    public List<OrdemServicoDTO> listarPaginado(int page, int size, Long numero) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Object[]> res = (numero != null)
                             ? repo.findByNumero(numero, pageable)
                             : repo.findAllWithDetails(pageable);

        return res.stream()
                  .map(this::convertToDTO)
                  .collect(Collectors.toList());
    }

    // ======== TOTAL PÁGINAS ========
    public int totalPaginas(int size, Long numero) {
        long total = (numero != null)
                     ? repo.countByNumero(numero)
                     : repo.countAll();
        return total == 0 ? 1 : (int) Math.ceil((double) total / size);
    }

    // ======== CONVERSÃO PARA DTO ========
    private OrdemServicoDTO convertToDTO(Object[] result) {
        OrdemServico ordemServico = (OrdemServico) result[0];
        String usuNome   = (String) result[1];
        String tecNome   = (String) result[2];
        String tecLab    = (String) result[3];
        String secNome   = (String) result[4];
        String patDescricao = (String) result[5];
        String patLocNome   = (String) result[6];
        String defNome      = (String) result[7];
        String tppNome      = (String) result[8];
        // Novos campos - você precisará ajustar os índices conforme sua query
        String usuCelular   = result.length > 9 ? (String) result[9] : null;
        String patTombo     = result.length > 10 ? (String) result[10] : null;
        String locEndereco  = result.length > 11 ? (String) result[11] : null;

        OrdemServicoDTO dto = new OrdemServicoDTO();
        
        // Dados da Ordem de Serviço
        dto.setOdsId(ordemServico.getOdsId());
        dto.setOdsDataAbertura(ordemServico.getOdsDataAbertura());
        dto.setUsuIdAbertura(ordemServico.getUsuIdAbertura());
        dto.setUsuNomeAbertura(usuNome);
        dto.setUsu_celular(usuCelular != null ? usuCelular : "N/A");
        
        // Patrimônio
        dto.setPatId(ordemServico.getPatId());
        dto.setPatDescricao(patDescricao != null ? patDescricao : "N/A");
        dto.setPatTombo(patTombo != null ? patTombo : "N/A");
        dto.setTpp_nome(tppNome != null ? tppNome : "N/A");
        
        // Localização
        dto.setLocNome(patLocNome != null ? patLocNome : "N/A");
        dto.setLocEndereco(locEndereco != null ? locEndereco : "N/A");
        dto.setSecNome(secNome != null ? secNome : "N/A");
        
        // Defeito
        dto.setDefId(ordemServico.getDefId());
        dto.setDefNome(defNome != null ? defNome : "N/A");
        dto.setOdsDescricaoDefeito(ordemServico.getOdsDescricaoDefeito() != null ? 
                                   ordemServico.getOdsDescricaoDefeito() : "N/A");
        
        // Responsáveis
        dto.setUsuIdTecResp(ordemServico.getUsuIdTecResp());
        dto.setTecNome(tecNome != null ? tecNome : "N/A");
        dto.setUsu_id_laboratorio(ordemServico.getUsuIdLaboratorio());
        dto.setTecLab(tecLab != null ? tecLab : "N/A");
        
        // Serviço
        dto.setOdsDescricaoServico(
                ordemServico.getOdsDescricaoServico() != null ? 
                ordemServico.getOdsDescricaoServico() : "N/A");
        dto.setOdsSolucionada(ordemServico.getOdsSolucionada());
        dto.setOdsAvaliacaoServico(ordemServico.getOdsAvaliacaoServico());
        
        // Laboratório
        dto.setOds_data_ent_lab(ordemServico.getOdsDataEntLab());
        dto.setOds_data_saida_lab(ordemServico.getOdsDataSaidaLab());
        dto.setOds_descricao_lab(
                ordemServico.getOdsDescricaoLab() != null ? 
                ordemServico.getOdsDescricaoLab() : "N/A");
        
        // Datas
        dto.setOdsDataFechamento(ordemServico.getOdsDataFechamento());
        dto.setUsuIdFechamento(ordemServico.getUsuIdFechamento());
        dto.setOds_data_aval(ordemServico.getOdsDataAval());
        
        // Contato
        dto.setOds_nome_contato(
                ordemServico.getOdsNomeContato() != null ? 
                ordemServico.getOdsNomeContato() : "N/A");
        dto.setOds_contato(
                ordemServico.getOdsContato() != null ? 
                ordemServico.getOdsContato() : "N/A");
        
        // Status e Flags
        dto.setExterno(ordemServico.isExterno());
        dto.setOdsStatus(ordemServico.getOdsStatus());
        dto.setPrioridade(ordemServico.isPrioridade());

        return dto;
    }

    // ======== NOVO MÉTODO BUSCAR POR ID ========
    public OrdemServicoDTO buscarPorId(Long id) {
        // Buscar com todos os detalhes (igual ao findAllWithDetails mas filtrado por ID)
        Pageable pageable = PageRequest.of(0, 1);
        Page<Object[]> resultPage = repo.findByNumero(id, pageable);
        
        if (resultPage.isEmpty()) {
            throw new RuntimeException("Ordem de Serviço não encontrada");
        }
        
        Object[] result = resultPage.getContent().get(0);
        return convertToDTO(result);
    }
}