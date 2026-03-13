/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tipo_local")
public class TipoLocal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tpl_id")
    private Long tplId;
    
    @Column(name = "tpl_nome")
    private String tplNome;

    // Getters and Setters
    public Long getTplId() {
        return tplId;
    }

    public void setTplId(Long tplId) {
        this.tplId = tplId;
    }

    public String getTplNome() {
        return tplNome;
    }

    public void setTplNome(String tplNome) {
        this.tplNome = tplNome;
    }
}