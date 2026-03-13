/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.dto;

public class LocalDTO {

   private Long loc_id;
    private String loc_nome;
    String loc_diretoria;
    private String loc_endereco;
    private String loc_telefone;
    private String loc_celular;
    private Long tpl_id;
    private Long sec_id;

    private String secNome;
    private String tplNome;

    public String getSecNome() { return secNome; }
    public void setSecNome(String secNome) { this.secNome = secNome; }

    public String getTplNome() { return tplNome; }
    public void setTplNome(String tplNome) { this.tplNome = tplNome; }




    public Long getLoc_id() {
        return loc_id;
    }
    public void setLoc_id(Long loc_id) {
        this.loc_id = loc_id;
    }
    public String getLoc_nome() {
        return loc_nome;
    }
    public void setLoc_nome(String loc_nome) {
        this.loc_nome = loc_nome;
    }
    public String getLoc_diretoria() {
        return loc_diretoria;
    }
    public void setLoc_diretoria(String loc_diretoria) {
        this.loc_diretoria = loc_diretoria;
    }
    public String getLoc_endereco() {
        return loc_endereco;
    }
    public void setLoc_endereco(String loc_endereco) {
        this.loc_endereco = loc_endereco;
    }
    public String getLoc_telefone() {
        return loc_telefone;
    }
    public void setLoc_telefone(String loc_telefone) {
        this.loc_telefone = loc_telefone;
    }
    public String getLoc_celular() {
        return loc_celular;
    }
    public void setLoc_celular(String loc_celular) {
        this.loc_celular = loc_celular;
    }
    public Long getTpl_id() {
        return tpl_id;
    }
    public void setTpl_id(Long tpl_id) {
        this.tpl_id = tpl_id;
    }
    public Long getSec_id() {
        return sec_id;
    }
    public void setSec_id(Long sec_id) {
        this.sec_id = sec_id;
    }

}
