/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.repository;

import com.pmbr.ordemservico.entity.OrdemServico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface OrdemServicoAnaliticoRepository extends JpaRepository<OrdemServico, Long> {

    /* ---------- lista paginada filtrando por número da OS ---------- */
    @Query("""
       SELECT os, u.usuNome, t.usuNome, lab.usuNome, s.secNome, p.patDescricao, 
              l.locNome, d.defNome, tp.tppNome, u.usuCelular, p.patTombo, l.locEndereco
       FROM   OrdemServico os
       JOIN   Usuario     u ON os.usuIdAbertura = u.usuId
       LEFT   JOIN Usuario t ON os.usuIdTecResp = t.usuId
       LEFT   JOIN Usuario lab ON os.usuIdLaboratorio = lab.usuId
       JOIN   Patrimonio  p ON os.patId        = p.patId
       JOIN   p.local     l
       JOIN   Secretaria  s ON p.secId         = s.secId
       LEFT   JOIN DefeitoApresentado d ON os.defId = d.defId
       JOIN   TipoPatrimonio tp ON p.tppId = tp.tppId  
       WHERE  os.odsId = :numero
       ORDER  BY os.prioridade DESC, os.odsId DESC
       """)
    Page<Object[]> findByNumero(@Param("numero") Long numero, Pageable pageable);

    /* ---------- quantidade para paginação filtrando por número ---------- */
    @Query("""
       SELECT COUNT(os)
       FROM   OrdemServico os
       WHERE  os.odsId = :numero
       """)
    long countByNumero(@Param("numero") Long numero);

    /* ---------- lista paginada completa sem filtro ---------- */
    @Query("""
       SELECT os, u.usuNome, t.usuNome, lab.usuNome, s.secNome, p.patDescricao, 
              l.locNome, d.defNome, tp.tppNome, u.usuCelular, p.patTombo, l.locEndereco
       FROM   OrdemServico os
       JOIN   Usuario     u ON os.usuIdAbertura = u.usuId
       LEFT   JOIN Usuario t ON os.usuIdTecResp = t.usuId
       LEFT   JOIN Usuario lab ON os.usuIdLaboratorio = lab.usuId
       JOIN   Patrimonio  p ON os.patId        = p.patId
       JOIN   p.local     l
       JOIN   Secretaria  s ON p.secId         = s.secId
       LEFT   JOIN DefeitoApresentado d ON os.defId = d.defId
       JOIN   TipoPatrimonio tp ON p.tppId = tp.tppId  
       ORDER  BY os.prioridade DESC, os.odsId DESC
       """)
    Page<Object[]> findAllWithDetails(Pageable pageable);

    /* ---------- quantidade total ---------- */
    @Query("SELECT COUNT(os) FROM OrdemServico os")
    long countAll();
}