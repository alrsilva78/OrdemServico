/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/

package com.pmbr.ordemservico.security.controller;

public class AlterarSenhaRequest {

    private String email;
    private String senhaAntiga;
    private String novaSenha;
    private String confirmaSenha;
    public String getEmail() {
        return email;
    }
    public String getSenhaAntiga() {
        return senhaAntiga;
    }
    public String getNovaSenha() {
        return novaSenha;
    }

    public String getConfirmaSenha() {
        return confirmaSenha;
    }
}



