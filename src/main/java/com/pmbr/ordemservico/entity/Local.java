/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.entity;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name="local")

public class Local {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    
    @Column (name = "loc_id")
    private Long locId;

    @Column (name = "loc_nome")
    private String locNome;

    @Column (name = "loc_diretoria")
    private String locDiretoria;

    @Column (name = "loc_endereco")
    private String locEndereco;

    @Column (name = "loc_telefone")
    private String locTelefone;

    @Column (name = "loc_celular")
    private String locCelular;

    @Column (name = "tpl_id")
    private Long tplId;

    @Column (name = "sec_id")
    private Long secId;

     @OneToMany(mappedBy = "local")
    private List<Patrimonio> patrimonios;


    /************************************************************/

     public List<Patrimonio> getPatrimonios() {
        return patrimonios;
    }

    public void setPatrimonios(List<Patrimonio> patrimonios) {
        this.patrimonios = patrimonios;
    }


    /************************************************************* */


    public Long getLocId() {
        return locId;
    }
    public void setLocId(Long loc_id) {
        this.locId = loc_id;
    }
    public String getLocNome() {
        return locNome;
    }
    public void setLocNome(String loc_nome) {
        this.locNome = loc_nome;
    }
    public String getLocDiretoria() {
        return locDiretoria;
    }
    public void setLocDiretoria(String loc_diretoria) {
        this.locDiretoria = loc_diretoria;
    }
    public String getLocEndereco() {
        return locEndereco;
    }
    public void setLocEndereco(String loc_endereco) {
        this.locEndereco = loc_endereco;
    }
    public String getLocTelefone() {
        return locTelefone;
    }
    public void setLocTelefone(String loc_telefone) {
        this.locTelefone = loc_telefone;
    }
    public String getLocCelular() {
        return locCelular;
    }
    public void setLocCelular(String loc_celular) {
        this.locCelular = loc_celular;
    }
    public Long getTplId() {
        return tplId;
    }
    public void setTplId(Long tpl_id) {
        this.tplId = tpl_id;
    }
    public Long getSecId() {
        return secId;
    }
    public void setSecId(Long sec_id) {
        this.secId = sec_id;
    }

}
