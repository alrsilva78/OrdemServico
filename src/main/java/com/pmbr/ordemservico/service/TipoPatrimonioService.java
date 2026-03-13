/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.service;

import com.pmbr.ordemservico.dto.TipoPatrimonioDTO;
import com.pmbr.ordemservico.entity.TipoPatrimonio;
import com.pmbr.ordemservico.repository.TipoPatrimonioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TipoPatrimonioService {

    @Autowired
    private TipoPatrimonioRepository repo;

    /**
     * Lista paginada de TipoPatrimonio.
     */
    public List<TipoPatrimonioDTO> listarPaginado(int page, int size, String nome) {
        var pageable = PageRequest.of(page, size);

        // se nome for nulo ou vazio, trate no repository para trazer todos
        Page<TipoPatrimonio> res = repo.findByNome(nome, pageable);

        return res.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Total de páginas para paginação.
     */
    public int totalPaginas(int size, String nome) {
        long total = repo.countByNome(nome);
        return total == 0 ? 1 : (int) Math.ceil((double) total / size);
    }

    /**
     * Converte Entity -> DTO.
     */
    private TipoPatrimonioDTO convertToDTO(TipoPatrimonio tp) {
        TipoPatrimonioDTO dto = new TipoPatrimonioDTO();
        // agora usando camelCase no DTO
        dto.setTppId(tp.getTppId());
        dto.setTppNome(tp.getTppNome());
        return dto;
    }

    // Retorna apenas os nomes (para datalist do HTML)
public List<String> buscarTodosNomes() {
    return repo.findAll()
               .stream()
               .map(TipoPatrimonio::getTppNome)
               .collect(Collectors.toList());
}

}
