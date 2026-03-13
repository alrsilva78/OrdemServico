/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.security.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.pmbr.ordemservico.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Usuario findByUsuId(long usuId);

    Usuario findByUsuEmail(String usuEmail);

    Optional<Usuario> findOptionalByUsuEmail(String usuEmail);

    Page<Usuario> findByUsuNomeContainingIgnoreCase(String nome, Pageable pageable);

    long countByUsuNomeContainingIgnoreCase(String nome);

    List<Usuario> findByUsuNivel(Integer usuNivel);

    List<Usuario> findByUsuNivelOrderByUsuNomeAsc(Integer usuNivel);

    /**************************Filtro Contatos******************************* */

        // Exibe só nível 1 e 2 paginado
    Page<Usuario> findByUsuNivelIn(java.util.List<Integer> niveis, Pageable pageable);

    // Busca por nome só nível 1 e 2
    Page<Usuario> findByUsuNomeContainingIgnoreCaseAndUsuNivelIn(String nome, java.util.List<Integer> niveis, Pageable pageable);

    // Para contagem só nível 1 e 2
    long countByUsuNomeContainingIgnoreCaseAndUsuNivelIn(String nome, java.util.List<Integer> niveis);

    long countByUsuNivelIn(java.util.List<Integer> niveis);


    /****************Lista de Tecnicos e Admins de Por em Serviço************************ */
    List<Usuario> findByUsuNivelOrUsuNivelOrderByUsuNomeAsc(int nivel1, int nivel2);

}
