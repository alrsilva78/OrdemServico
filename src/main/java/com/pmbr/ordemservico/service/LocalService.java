/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.pmbr.ordemservico.dto.LocalDTO;
import com.pmbr.ordemservico.entity.Local;
import com.pmbr.ordemservico.repository.LocalRepository;
import org.springframework.data.domain.Pageable;



    @Service
public class LocalService {

    private static final int PAGE_SIZE = 10;

    @Autowired
    private LocalRepository repo;

    public List<LocalDTO> listarPaginado(int page, int size, String local) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Object[]> result = repo.findLocaisComDetalhes(local, pageable);

        return result.stream()
                     .map(this::toDTO)
                     .collect(Collectors.toList());
    }

    public int totalPaginas(int size, String local) {
        long total = repo.countByLocal(local);
        return total == 0 ? 1 : (int) Math.ceil((double) total / size);
    }

    private LocalDTO toDTO(Object[] obj) {
        Local local = (Local) obj[0];
        String secNome = (String) obj[1];
        String tplNome = (String) obj[2];

        LocalDTO dto = new LocalDTO();
        dto.setLoc_id(local.getLocId());
        dto.setLoc_nome(local.getLocNome());
        dto.setLoc_diretoria(local.getLocDiretoria());
        dto.setLoc_endereco(local.getLocEndereco());
        dto.setLoc_telefone(local.getLocTelefone());
        dto.setLoc_celular(local.getLocCelular());
        dto.setSecNome(secNome);
        dto.setTplNome(tplNome);

        return dto;
    }

    public List<String> buscarNomesLocais() {
    return repo.findAllLocais();
}
}



