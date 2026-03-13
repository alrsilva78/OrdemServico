/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.service;

import com.pmbr.ordemservico.dto.PatrimonioDTO;
import com.pmbr.ordemservico.entity.Patrimonio;
import com.pmbr.ordemservico.entity.Local;
import com.pmbr.ordemservico.repository.PatrimonioRepository;
import com.pmbr.ordemservico.repository.LocalRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PatrimonioService {

    private static final int PAGE_SIZE = 10;

    @Autowired
    private PatrimonioRepository repo;

    @Autowired
    private LocalRepository localRepo;

    // Listagem paginada filtrando por descrição
    public List<PatrimonioDTO> listarPaginado(int page, int size, String descricao) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Object[]> res = repo.findPatrimoniosComDetalhes(descricao, pageable);

        return res.stream()
                  .map(this::convertToDTO)
                  .collect(Collectors.toList());
    }

    public int totalPaginas(int size, String descricao) {
        long total = repo.countByDescricao(descricao);
        return total == 0 ? 1 : (int) Math.ceil((double) total / size);
    }

    // Listagem paginada filtrando por nome do local
    public List<PatrimonioDTO> listarPaginadoPorLocal(int page, int size, String local) {
        Pageable pageable = PageRequest.of(page, size);
        String localFiltro = (local == null) ? null : local.trim(); // remove espaços do parâmetro
        Page<Object[]> res = repo.findPatrimoniosPorLocal(localFiltro, pageable);

        return res.stream()
                  .map(this::convertToDTO)
                  .collect(Collectors.toList());
    }

    public int totalPaginasPorLocal(int size, String local) {
        String localFiltro = (local == null) ? null : local.trim(); // remove espaços do parâmetro
        long total = repo.countByLocal(localFiltro);
        return total == 0 ? 1 : (int) Math.ceil((double) total / size);
    }

    // Conversão para DTO (preenche todos os campos do DTO, incluindo nome do usuário de inserção)
    private PatrimonioDTO convertToDTO(Object[] result) {
        Patrimonio patrimonio = (Patrimonio) result[0];
        String locNome = (String) result[1];
        String secNome = (String) result[2];
        String usuarioInsercaoNome = (String) result[3]; // capturando o nome do usuário de inserção

        return new PatrimonioDTO(
            patrimonio.getPatId(),
            patrimonio.getPatTombo(),
            patrimonio.getPatDescricao(),
            patrimonio.getPatSituacao(),
            patrimonio.getPatUsuarioInsercao(),
            usuarioInsercaoNome, // nome do usuário de inserção
            patrimonio.getPatDataInsercao(),
            patrimonio.getPatUsuarioAlteracao(),
            null, // opcional: nome do usuário de alteração
            patrimonio.getPatDataAlteracao(),
            patrimonio.getTppId(),
            patrimonio.getLocId(),
            locNome,
            patrimonio.getSecId(),
            secNome
        );
    }

    // Lista de descrições de patrimônios (para autocomplete de busca)
    public List<String> buscarDescricoesPatrimonios() {
        return repo.findAllPatrimonios();
    }

    // Lista de nomes de locais (para autocomplete de busca)
    public List<String> buscarTodosLocais() {
        return localRepo.findAll()
                        .stream()
                        .map(Local::getLocNome)
                        .sorted()
                        .collect(Collectors.toList());
    }
}
