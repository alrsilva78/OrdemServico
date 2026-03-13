/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.service;

import com.pmbr.ordemservico.dto.UsuarioDTO;
import com.pmbr.ordemservico.entity.Usuario;
import com.pmbr.ordemservico.repository.LocalRepository;
import com.pmbr.ordemservico.security.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ContatoService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private LocalRepository localRepository;

    private final java.util.List<Integer> niveisPermitidos = java.util.Arrays.asList(1, 2, 3);

    /**
     * Lista contatos paginados (Nome, Telefones, Local, Secretaria)
     */
    public Page<UsuarioDTO> listarContatos(int page, int size, String nome) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("usuNome").ascending());
        Page<Usuario> resultado;

        if (nome != null && !nome.trim().isEmpty()) {
            resultado = usuarioRepository.findByUsuNomeContainingIgnoreCaseAndUsuNivelIn(nome, niveisPermitidos, pageable);
        } else {
            resultado = usuarioRepository.findByUsuNivelIn(niveisPermitidos, pageable);
        }

        return resultado.map(usuario -> {
            String locNome = localRepository.findById(usuario.getLocId())
                    .map(local -> local.getLocNome())
                    .orElse("Sem Local");

            return new UsuarioDTO(usuario, locNome);
        });
    }

    /**
     * Total de páginas para paginação
     */
    public int totalPaginas(int size, String nome) {
        long total;
        if (nome != null && !nome.trim().isEmpty()) {
            total = usuarioRepository.countByUsuNomeContainingIgnoreCaseAndUsuNivelIn(nome, niveisPermitidos);
        } else {
            total = usuarioRepository.countByUsuNivelIn(niveisPermitidos);
        }

        return total == 0 ? 1 : (int) Math.ceil((double) total / size);
    }

    /**
     * Lista todos os nomes para autocomplete (ordenados)
     */
    public java.util.List<String> buscarNomesContatos() {
        return usuarioRepository.findAll(Sort.by("usuNome").ascending())
                .stream()
                .filter(u -> niveisPermitidos.contains(u.getUsuNivel())) // filtra só nível 1 e 2
                .map(Usuario::getUsuNome)
                .toList();
    }
}

