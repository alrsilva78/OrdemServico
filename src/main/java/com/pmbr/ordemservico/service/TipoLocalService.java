/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.service;

import com.pmbr.ordemservico.dto.TipoLocalDTO;
import com.pmbr.ordemservico.entity.TipoLocal;
import com.pmbr.ordemservico.repository.TipoLocalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TipoLocalService {

    @Autowired
    private TipoLocalRepository tipoLocalRepository;

    public List<TipoLocalDTO> listarPaginado(int page, int size, String nome) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TipoLocal> resultado;

        if (nome != null && !nome.trim().isEmpty()) {
            resultado = tipoLocalRepository.findByTplNomeContainingIgnoreCase(nome, pageable);
        } else {
            resultado = tipoLocalRepository.findAll(pageable);
        }

        return resultado.stream()
                        .map(this::toDTO)
                        .collect(Collectors.toList());
    }

    public int totalPaginas(int size, String nome) {
        long total;
        if (nome != null && !nome.trim().isEmpty()) {
            total = tipoLocalRepository.countByTplNomeContainingIgnoreCase(nome);
        } else {
            total = tipoLocalRepository.count();
        }

        return total == 0 ? 1 : (int) Math.ceil((double) total / size);
    }

    public List<String> buscarNomesTipos() {
        return tipoLocalRepository.findAll()
                                  .stream()
                                  .map(TipoLocal::getTplNome)
                                  .collect(Collectors.toList());
    }

    private TipoLocalDTO toDTO(TipoLocal tipoLocal) {
        TipoLocalDTO dto = new TipoLocalDTO();
        dto.setTpl_id(tipoLocal.getTplId());
        dto.setTpl_nome(tipoLocal.getTplNome());
        return dto;
    }
}
