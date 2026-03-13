/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.pmbr.ordemservico.dto.DefeitoApresentadoDto;
import com.pmbr.ordemservico.entity.DefeitoApresentado;
import com.pmbr.ordemservico.repository.DefeitoApresentadoRepository;

@Service
public class DefeitoApresentadoService {

    @Autowired
    private DefeitoApresentadoRepository repo;

    // Retorna Page<DTO> para facilitar paginação
    public Page<DefeitoApresentadoDto> listarPaginado(int page, int size, String nome) {
        var pageable = PageRequest.of(page, size);
        Page<DefeitoApresentado> res = repo.findByNome(nome, pageable);

        return res.map(DefeitoApresentadoDto::new);
    }

    // Calcula total de páginas
    public int totalPaginas(int size, String nome) {
        long total = repo.countByNome(nome);
        return total == 0 ? 1 : (int) Math.ceil((double) total / size);
    }

    // Retorna todos os nomes para datalist
    public List<String> buscarTodosNomes() {
        return repo.findAllNomes();
    }
}
