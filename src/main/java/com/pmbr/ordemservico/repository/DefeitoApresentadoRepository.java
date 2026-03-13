/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pmbr.ordemservico.entity.DefeitoApresentado;

public interface DefeitoApresentadoRepository extends JpaRepository<DefeitoApresentado, Long>{

    @Query("""
        SELECT d 
        FROM DefeitoApresentado d
        WHERE (:nome IS NULL OR :nome = '' OR UPPER(TRIM(d.defNome)) LIKE UPPER(CONCAT('%', :nome, '%')))
        ORDER BY d.defId
    """)
    Page<DefeitoApresentado> findByNome(@Param("nome") String nome, Pageable pageable);

    @Query("""
        SELECT COUNT(d)
        FROM DefeitoApresentado d
        WHERE (:nome IS NULL OR :nome = '' OR UPPER(TRIM(d.defNome)) LIKE UPPER(CONCAT('%', :nome, '%')))
    """)
    long countByNome(@Param("nome") String nome);

    @Query("SELECT DISTINCT d.defNome FROM DefeitoApresentado d ORDER BY d.defNome")
    List<String> findAllNomes();


    /********************************Gráfico****************************** */

    @Query("""
    SELECT d.defNome, COUNT(os)
    FROM OrdemServico os
    LEFT JOIN DefeitoApresentado d ON os.defId = d.defId
    WHERE FUNCTION('year', os.odsDataAbertura) = :ano
      AND FUNCTION('month', os.odsDataAbertura) = :mes
    GROUP BY d.defNome
    ORDER BY COUNT(os) DESC
""")
List<Object[]> totalPorMes(@Param("ano") int ano, @Param("mes") int mes);


/******************************Grafico total por tipo*************************************** */

@Query("""
SELECT d.defNome, COUNT(o)
FROM OrdemServico o
JOIN o.defeito d
WHERE FUNCTION('year', o.odsDataAbertura) = :ano
  AND (:mes IS NULL OR FUNCTION('month', o.odsDataAbertura) = :mes)
GROUP BY d.defNome
ORDER BY COUNT(o) DESC
""")
List<Object[]> countOsPorDefeito(@Param("ano") int ano, @Param("mes") Integer mes);




}
