/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.dto;
import com.pmbr.ordemservico.entity.DefeitoApresentado;



public record DefeitoApresentadoDto(

    Long def_id,
    String def_nome
) {

    public DefeitoApresentadoDto(DefeitoApresentado defeitoApresentado){
        this(defeitoApresentado.getDefId(), defeitoApresentado.getDefNome());
    }
    
}


