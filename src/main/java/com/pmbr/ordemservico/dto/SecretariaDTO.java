/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.dto;

import com.pmbr.ordemservico.entity.Secretaria;

public record SecretariaDTO(

    Long sec_id,
    String sec_nome
) {

    public SecretariaDTO (Secretaria secretaria){
        this(secretaria.getSecId(), secretaria.getSecNome());
    }

}

