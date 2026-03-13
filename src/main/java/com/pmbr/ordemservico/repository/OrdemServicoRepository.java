/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.pmbr.ordemservico.entity.OrdemServico;

@Repository
public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {

    /* ---------- lista paginada (sem filtro) ---------- */
    @Query("""
           SELECT os, u.usuNome, u.usuCelular, t.usuNome, tl.usuNome, s.secNome,
                  p.patDescricao, p.patTombo, l.locNome, l.locEndereco, d.defNome, tp.tppNome,
                  os.odsNomeContato, os.odsContato
           FROM   OrdemServico os
           JOIN   Usuario     u  ON os.usuIdAbertura = u.usuId
           LEFT   JOIN Usuario t  ON os.usuIdTecResp = t.usuId
           LEFT   JOIN Usuario tl ON os.usuIdLaboratorio = tl.usuId  
           JOIN   Patrimonio  p  ON os.patId        = p.patId
           JOIN   p.local     l
           JOIN   Secretaria  s  ON p.secId         = s.secId
           LEFT   JOIN DefeitoApresentado d ON os.defId = d.defId
           JOIN   TipoPatrimonio tp ON p.tppId = tp.tppId  
           ORDER  BY os.prioridade DESC, os.odsId DESC
           """)
    Page<Object[]> findAllWithDetails(Pageable pageable);

    /* ---------- lista paginada filtrando por local (nome) ---------- */
    @Query("""
           SELECT os, u.usuNome, u.usuCelular, t.usuNome, tl.usuNome, s.secNome,
                  p.patDescricao, p.patTombo, l.locNome, l.locEndereco, d.defNome, tp.tppNome,
                  os.odsNomeContato, os.odsContato
           FROM   OrdemServico os
           JOIN   Usuario     u  ON os.usuIdAbertura = u.usuId
           LEFT   JOIN Usuario t  ON os.usuIdTecResp = t.usuId
           LEFT   JOIN Usuario tl ON os.usuIdLaboratorio = tl.usuId  
           JOIN   Patrimonio  p  ON os.patId        = p.patId
           JOIN   p.local     l
           JOIN   Secretaria  s  ON p.secId         = s.secId
           LEFT   JOIN DefeitoApresentado d ON os.defId = d.defId
           JOIN   TipoPatrimonio tp ON p.tppId = tp.tppId  
           WHERE  l.locNome LIKE %:local%
           ORDER  BY os.prioridade DESC, os.odsId DESC
           """)
    Page<Object[]> findByLocal(@Param("local") String local, Pageable pageable);

    @Query("""
           SELECT COUNT(os)
           FROM   OrdemServico os
           JOIN   Patrimonio  p ON os.patId = p.patId
           JOIN   p.local     l
           WHERE  l.locNome LIKE %:local%
           """)
    long countByLocal(@Param("local") String local);

    /* ---------- valores distintos para popular o <datalist> ---------- */
    @Query("""
           SELECT DISTINCT l.locNome 
           FROM Patrimonio p
           JOIN p.local l
           ORDER BY l.locNome
           """)
    List<String> findAllLocais();

    /* ---------- lista paginada filtrando por status e local (nome) ---------- */
    @Query("""
           SELECT os, u.usuNome, u.usuCelular, t.usuNome, tl.usuNome, s.secNome,
                  p.patDescricao, p.patTombo, l.locNome, l.locEndereco, d.defNome, tp.tppNome,
                  os.odsNomeContato, os.odsContato
           FROM   OrdemServico os
           JOIN   Usuario     u  ON os.usuIdAbertura = u.usuId
           LEFT   JOIN Usuario t  ON os.usuIdTecResp = t.usuId
           LEFT   JOIN Usuario tl ON os.usuIdLaboratorio = tl.usuId   
           JOIN   Patrimonio  p  ON os.patId        = p.patId
           JOIN   p.local     l
           JOIN   Secretaria  s  ON p.secId         = s.secId
           LEFT   JOIN DefeitoApresentado d ON os.defId = d.defId
           JOIN   TipoPatrimonio tp ON p.tppId = tp.tppId  
           WHERE  os.odsStatus = :status
             AND  (:local IS NULL OR :local = '' OR l.locNome LIKE %:local%)
           ORDER BY os.prioridade DESC, os.odsId DESC
           """)
    Page<Object[]> findByStatusAndLocal(@Param("status") int status,
                                        @Param("local") String local,
                                        Pageable pageable);

    @Query("""
           SELECT COUNT(os)
           FROM   OrdemServico os
           JOIN   Patrimonio  p ON os.patId = p.patId
           JOIN   p.local     l
           WHERE  os.odsStatus = :status
             AND  (:local IS NULL OR :local = '' OR l.locNome LIKE %:local%)
           """)
    long countByStatusAndLocal(@Param("status") int status,
                               @Param("local") String local);

    /* ---------- lista paginada filtrando por status e locId ---------- */
    @Query("""
           SELECT os, u.usuNome, u.usuCelular, t.usuNome, tl.usuNome, s.secNome,
                  p.patDescricao, p.patTombo, l.locNome, l.locEndereco, d.defNome, tp.tppNome,
                  os.odsNomeContato, os.odsContato
           FROM   OrdemServico os
           JOIN   Usuario     u  ON os.usuIdAbertura = u.usuId
           LEFT   JOIN Usuario t  ON os.usuIdTecResp = t.usuId
           LEFT   JOIN Usuario tl ON os.usuIdLaboratorio = tl.usuId
           JOIN   Patrimonio  p  ON os.patId = p.patId
           JOIN   p.local     l
           JOIN   Secretaria  s  ON p.secId = s.secId
           LEFT   JOIN DefeitoApresentado d ON os.defId = d.defId
           JOIN   TipoPatrimonio tp ON p.tppId = tp.tppId
           WHERE  os.odsStatus = :status
             AND  (:locId IS NULL OR l.locId = :locId)
           ORDER  BY os.prioridade DESC, os.odsId DESC
           """)
    Page<Object[]> findByStatusAndLocId(@Param("status") int status,
                                        @Param("locId") Long locId,
                                        Pageable pageable);

    @Query("""
           SELECT COUNT(os)
           FROM   OrdemServico os
           JOIN   Patrimonio  p ON os.patId = p.patId
           JOIN   p.local     l
           WHERE  (:locId IS NULL OR l.locId = :locId)
           """)
    long countByLocId(@Param("locId") Long locId);

    /* ---------- NOVO MÉTODO: contar OS somente pelo status (sem local) ---------- */
    @Query("SELECT COUNT(os) FROM OrdemServico os")
    long countAll();

    /**********************Busca por intervalo de DATAS******************************************** */
   @Query("""
   SELECT os, u.usuNome, t.usuNome, tl.usuNome, p.patTombo, p.patDescricao,
          os.odsNomeContato, os.odsContato
   FROM OrdemServico os
   JOIN Usuario u ON os.usuIdAbertura = u.usuId
   LEFT JOIN Usuario t ON os.usuIdTecResp = t.usuId
   LEFT JOIN Usuario tl ON os.usuIdLaboratorio = tl.usuId
   JOIN Patrimonio p ON os.patId = p.patId
   WHERE os.odsDataAbertura BETWEEN :inicio AND :fim
   ORDER BY os.odsDataAbertura DESC
   """)
List<Object[]> findByDataAberturaBetween(@Param("inicio") LocalDateTime inicio,
                                         @Param("fim") LocalDateTime fim);

    /********************************Gráfico******************************************** */
    @Query("""
           SELECT FUNCTION('month', os.odsDataAbertura) as mes, COUNT(os)
           FROM OrdemServico os
           WHERE os.odsDataAbertura IS NOT NULL
             AND FUNCTION('year', os.odsDataAbertura) = :ano
           GROUP BY FUNCTION('month', os.odsDataAbertura)
           ORDER BY FUNCTION('month', os.odsDataAbertura)
           """)
    List<Object[]> countAllOsByMonth(@Param("ano") int ano);

    @Query("""
           SELECT FUNCTION('day', os.odsDataAbertura) as dia, COUNT(os)
           FROM OrdemServico os
           WHERE FUNCTION('year', os.odsDataAbertura) = :ano
             AND FUNCTION('month', os.odsDataAbertura) = :mes
           GROUP BY FUNCTION('day', os.odsDataAbertura)
           ORDER BY FUNCTION('day', os.odsDataAbertura)
           """)
    List<Object[]> countAllOsByDay(@Param("ano") int ano, @Param("mes") int mes);
}