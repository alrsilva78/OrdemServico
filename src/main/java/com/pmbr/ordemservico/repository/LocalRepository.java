/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pmbr.ordemservico.entity.Local;

public interface LocalRepository extends JpaRepository<Local, Long> {

    List<Local> findAllByOrderByLocNomeAsc();

    // Ajustado para considerar letras maiúsculas/minúsculas e espaços
    @Query("""
        SELECT l FROM Local l
        WHERE LOWER(TRIM(l.locNome)) = LOWER(TRIM(:locNome))
    """)
    Optional<Local> findByLocNome(@Param("locNome") String locNome);

    @Query("""
        SELECT l, s.secNome, t.tplNome
        FROM Local l
        LEFT JOIN Secretaria s ON l.secId = s.secId
        LEFT JOIN TipoLocal t ON l.tplId = t.tplId
        WHERE (:local IS NULL OR :local = '' OR l.locNome LIKE %:local%)
        ORDER BY l.locNome
    """)
    Page<Object[]> findLocaisComDetalhes(@Param("local") String local, Pageable pageable);

    @Query("""
        SELECT COUNT(l)
        FROM Local l
        WHERE (:local IS NULL OR :local = '' OR l.locNome LIKE %:local%)
    """)
    long countByLocal(@Param("local") String local);

    @Query("SELECT DISTINCT l.locNome FROM Local l ORDER BY l.locNome")
    List<String> findAllLocais();
}
