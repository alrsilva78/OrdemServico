/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.repository;

import com.pmbr.ordemservico.entity.TipoPatrimonio;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TipoPatrimonioRepository extends JpaRepository<TipoPatrimonio, Long> {

    // Busca paginada com filtro por nome
    @Query("""
        SELECT t 
        FROM TipoPatrimonio t
        WHERE (:nome IS NULL OR :nome = '' OR UPPER(TRIM(t.tppNome)) LIKE UPPER(CONCAT('%', :nome, '%')))
        ORDER BY t.tppId
    """)
    Page<TipoPatrimonio> findByNome(@Param("nome") String nome, Pageable pageable);

    @Query("""
        SELECT COUNT(t)
        FROM TipoPatrimonio t
        WHERE (:nome IS NULL OR :nome = '' OR UPPER(TRIM(t.tppNome)) LIKE UPPER(CONCAT('%', :nome, '%')))
    """)
    long countByNome(@Param("nome") String nome);

    @Query("SELECT DISTINCT t.tppNome FROM TipoPatrimonio t ORDER BY t.tppNome")
    List<String> findAllNomes();

    List<TipoPatrimonio> findAllByOrderByTppNomeAsc();

}
