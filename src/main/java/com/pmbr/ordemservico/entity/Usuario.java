/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usu_id")
    private Long usuId;
    
    @Column(name = "usu_nome")
    private String usuNome;
    
    @Column(name = "usu_email")
    private String usuEmail;
    
    @Column(name = "usu_telefone")
    private String usuTelefone;
    
    @Column(name = "usu_ramal")
    private String usuRamal;
    
    @Column(name = "usu_celular")
    private String usuCelular;
    
    @Column(name = "usu_senha")
    private String usuSenha;
    
    @Column(name = "usu_nivel")
    private int usuNivel;
    
    @Column(name = "usu_ativo")
    private int usuAtivo;
    
    @Column(name = "usu_foto")
    private String usuFoto;

    @Column(name = "loc_id")
    private Long locId;


    // Getters e Setters - Padrão JavaBean


    public Long getUsuId() {
        return usuId;
    }

    public void setUsuId(Long usuId) {
        this.usuId = usuId;
    }

    public String getUsuNome() {
        return usuNome;
    }

    public void setUsuNome(String usuNome) {
        this.usuNome = usuNome;
    }

    public String getUsuEmail() {
        return usuEmail;
    }

    public void setUsuEmail(String usuEmail) {
        this.usuEmail = usuEmail;
    }

    public String getUsuTelefone() {
        return usuTelefone;
    }

    public void setUsuTelefone(String usuTelefone) {
        this.usuTelefone = usuTelefone;
    }

    public String getUsuRamal() {
        return usuRamal;
    }

    public void setUsuRamal(String usuRamal) {
        this.usuRamal = usuRamal;
    }

    public String getUsuCelular() {
        return usuCelular;
    }

    public void setUsuCelular(String usuCelular) {
        this.usuCelular = usuCelular;
    }

    public String getUsuSenha() {
        return usuSenha;
    }

    public void setUsuSenha(String usuSenha) {
        this.usuSenha = usuSenha;
    }

    public int getUsuNivel() {
        return usuNivel;
    }

    public void setUsuNivel(int usuNivel) {
        this.usuNivel = usuNivel;
    }

    public int getUsuAtivo() {
        return usuAtivo;
    }

    public void setUsuAtivo(int usuAtivo) {
        this.usuAtivo = usuAtivo;
    }

    public String getUsuFoto() {
        return usuFoto;
    }

    public void setUsuFoto(String usuFoto) {
        this.usuFoto = usuFoto;
    }

    public Long getLocId() {
        return locId;
    }

    public void setLocId(Long locId) {
        this.locId = locId;
    }
}