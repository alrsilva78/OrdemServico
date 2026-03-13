/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.service;

import com.pmbr.ordemservico.dto.SecretariaDTO;
import com.pmbr.ordemservico.entity.Secretaria;
import com.pmbr.ordemservico.repository.SecretariaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SecretariaService {

    @Autowired
    private SecretariaRepository secretariaRepository;

    public List<SecretariaDTO> listarPaginado(int page, int size, String nome) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Secretaria> resultado;

        if (nome != null && !nome.trim().isEmpty()) {
            resultado = secretariaRepository.findBySecNomeContainingIgnoreCase(nome, pageable);
        } else {
            resultado = secretariaRepository.findAll(pageable);
        }

        return resultado.stream()
                        .map(this::toDTO)
                        .collect(Collectors.toList());
    }

    public int totalPaginas(int size, String nome) {
        long total;
        if (nome != null && !nome.trim().isEmpty()) {
            total = secretariaRepository.countBySecNomeContainingIgnoreCase(nome);
        } else {
            total = secretariaRepository.count();
        }

        return total == 0 ? 1 : (int) Math.ceil((double) total / size);
    }

    public List<String> buscarNomesSecretarias() {
        return secretariaRepository.findAll()
                                   .stream()
                                   .map(Secretaria::getSecNome)
                                   .collect(Collectors.toList());
    }

    private SecretariaDTO toDTO(Secretaria secretaria) {
        return new SecretariaDTO(secretaria);
    }
}
