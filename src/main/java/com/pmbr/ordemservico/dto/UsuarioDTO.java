/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.dto;

import com.pmbr.ordemservico.entity.Usuario;

public record UsuarioDTO(
    Long usu_id,
    String usu_nome,
    String usu_email,
    String usu_telefone,
    String usu_ramal,
    String usu_celular,
    String usu_senha,
    int usu_nivel,
    int usu_ativo,
    String usu_foto,
    Long loc_id,
    String loc_nome
) {

    public UsuarioDTO(Usuario usuario, String loc_nome) {
        this(
            usuario.getUsuId(),
            usuario.getUsuNome(),
            usuario.getUsuEmail(),
            usuario.getUsuTelefone(),
            usuario.getUsuRamal(),
            usuario.getUsuCelular(),
            usuario.getUsuSenha(),
            usuario.getUsuNivel(),
            usuario.getUsuAtivo(),
            usuario.getUsuFoto(),
            usuario.getLocId(),
            loc_nome
        );
    }
}
