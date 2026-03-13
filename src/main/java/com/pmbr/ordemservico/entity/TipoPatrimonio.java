/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tipo_patrimonio")
public class TipoPatrimonio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tpp_id")
    private Long tppId;
    
    @Column(name = "tpp_nome")
    private String tppNome;

    // Getters and Setters
    public Long getTppId() {
        return tppId;
    }

    public void setTppId(Long tppId) {
        this.tppId = tppId;
    }

    public String getTppNome() {
        return tppNome;
    }

    public void setTppNome(String tppNome) {
        this.tppNome = tppNome;
    }
}