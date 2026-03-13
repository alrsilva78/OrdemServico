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
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.pmbr.ordemservico.dto.UsuarioDTO;
import com.pmbr.ordemservico.entity.Usuario;
import com.pmbr.ordemservico.repository.LocalRepository;
import com.pmbr.ordemservico.security.repository.UsuarioRepository;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private LocalRepository localRepository;

    public List<UsuarioDTO> listarPaginado(int page, int size, String nome) {
        // 🔹 adicionando ordenação por nome
        Pageable pageable = PageRequest.of(page, size, Sort.by("usuNome").ascending());
        Page<Usuario> resultado;

        if (nome != null && !nome.trim().isEmpty()) {
            resultado = usuarioRepository.findByUsuNomeContainingIgnoreCase(nome, pageable);
        } else {
            resultado = usuarioRepository.findAll(pageable);
        }

        return resultado.stream()
                .map(usuario -> {
                    String locNome = localRepository.findById(usuario.getLocId())
                            .map(local -> local.getLocNome())
                            .orElse("Sem Local");
                    return new UsuarioDTO(usuario, locNome);
                })
                .collect(Collectors.toList());
    }

    public int totalPaginas(int size, String nome) {
        long total;
        if (nome != null && !nome.trim().isEmpty()) {
            total = usuarioRepository.countByUsuNomeContainingIgnoreCase(nome);
        } else {
            total = usuarioRepository.count();
        }

        return total == 0 ? 1 : (int) Math.ceil((double) total / size);
    }

    public List<String> buscarNomesUsuarios() {
        // 🔹 também ordenar lista de nomes
        return usuarioRepository.findAll(Sort.by("usuNome").ascending())
                .stream()
                .map(Usuario::getUsuNome)
                .collect(Collectors.toList());
    }
}
