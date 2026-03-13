/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.repository;

import com.pmbr.ordemservico.entity.Patrimonio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatrimonioRepository extends JpaRepository<Patrimonio, Long> {

    // Busca por descrição com nome do usuário de inserção, ordenada por ID
    @Query("""
        SELECT p, l.locNome, s.secNome, u.usuNome
        FROM Patrimonio p
        LEFT JOIN Local l ON p.locId = l.locId
        LEFT JOIN Secretaria s ON p.secId = s.secId
        LEFT JOIN Usuario u ON p.patUsuarioInsercao = u.usuId
        WHERE (:descricao IS NULL OR :descricao = '' OR p.patDescricao LIKE %:descricao%)
        ORDER BY p.patId
    """)
    Page<Object[]> findPatrimoniosComDetalhes(@Param("descricao") String descricao, Pageable pageable);

    @Query("""
        SELECT COUNT(p)
        FROM Patrimonio p
        WHERE (:descricao IS NULL OR :descricao = '' OR p.patDescricao LIKE %:descricao%)
    """)
    long countByDescricao(@Param("descricao") String descricao);

    @Query("SELECT DISTINCT p.patDescricao FROM Patrimonio p ORDER BY p.patDescricao")
    List<String> findAllPatrimonios();

    // Busca por nome do local com nome do usuário de inserção, ordenada por ID
   @Query("""
    SELECT p, l.locNome, s.secNome, u.usuNome
    FROM Patrimonio p
    LEFT JOIN Local l ON p.locId = l.locId
    LEFT JOIN Secretaria s ON p.secId = s.secId
    LEFT JOIN Usuario u ON p.patUsuarioInsercao = u.usuId
    WHERE (:local IS NULL OR :local = '' OR UPPER(TRIM(l.locNome)) LIKE UPPER(CONCAT('%', :local, '%')))
    ORDER BY p.patId
""")
Page<Object[]> findPatrimoniosPorLocal(@Param("local") String local, Pageable pageable);


    // Contagem para paginação por local
    @Query("""
    SELECT COUNT(p)
    FROM Patrimonio p
    LEFT JOIN Local l ON p.locId = l.locId
    WHERE (:local IS NULL OR :local = '' OR UPPER(TRIM(l.locNome)) LIKE UPPER(CONCAT('%', :local, '%')))
""")
long countByLocal(@Param("local") String local);


    Optional<Patrimonio> findByPatTombo(String patTombo);

    List<Patrimonio> findByLocIdOrderByPatDescricaoAsc(Long locId);


/********************************Lista do Abrir OS de Patrimonios*********************************** */

List<Patrimonio> findByLocIdAndSecIdOrderByPatDescricaoAsc(Long locId, Long secId);

/*****************Verifica duplicidade de Patrimônio no mesmo Local**************************************** */
boolean existsByLocIdAndPatTombo(Long locId, String patTombo);
}

