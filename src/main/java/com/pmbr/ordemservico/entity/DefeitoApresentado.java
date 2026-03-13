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
@Table(name = "defeito_apresentado")

public class DefeitoApresentado {

        @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "def_id")
    private Long defId;

     @Column(name = "def_nome")
    private String defNome;

    public Long getDefId() {
            return defId;
        }

        public void setDefId(Long defId) {
            this.defId = defId;
        }

        public String getDefNome() {
            return defNome;
        }

        public void setDefNome(String defNome) {
            this.defNome = defNome;
        }

   




}
