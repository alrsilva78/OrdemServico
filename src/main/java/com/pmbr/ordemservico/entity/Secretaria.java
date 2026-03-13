/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "secretaria")
public class Secretaria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sec_id")
    private Long secId;
    
    @Column(name = "sec_nome")
    private String secNome;

    // Getters e Setters
    public Long getSecId() {
        return secId;
    }

    public void setSecId(Long secId) {
        this.secId = secId;
    }

    public String getSecNome() {
        return secNome;
    }

    public void setSecNome(String secNome) {
        this.secNome = secNome;
    }
}