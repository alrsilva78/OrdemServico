/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.dto;

import java.time.LocalDateTime;
import com.pmbr.ordemservico.entity.Patrimonio;

public record PatrimonioDTO(

    Long pat_id,
    String pat_tombo,
    String pat_descricao,
    int pat_situacao,
    Long pat_usuario_insercao,
    String pat_usuario_insercao_nome,  // novo campo
    LocalDateTime pat_data_insercao,
    Long pat_usuario_alteracao,
    String pat_usuario_alteracao_nome, // novo campo (opcional)
    LocalDateTime pat_data_alteracao,
    Long tpp_id,
    Long loc_id,
    String pat_loc_nome,
    Long sec_id,
    String pat_sec_nome

) {

    // Construtor para criar a partir da entidade e nomes auxiliares
    public PatrimonioDTO(Patrimonio patrimonio, String locNome, String secNome, String usuarioInsercaoNome, String usuarioAlteracaoNome){
        this(
            patrimonio.getPatId(),
            patrimonio.getPatTombo(),
            patrimonio.getPatDescricao(),
            patrimonio.getPatSituacao(),
            patrimonio.getPatUsuarioInsercao(),
            usuarioInsercaoNome,  // nome do usuário de inserção
            patrimonio.getPatDataInsercao(),
            patrimonio.getPatUsuarioAlteracao(),
            usuarioAlteracaoNome, // nome do usuário de alteração
            patrimonio.getPatDataAlteracao(),
            patrimonio.getTppId(),
            patrimonio.getLocId(),
            locNome,
            patrimonio.getSecId(),
            secNome
        );
    }

}
