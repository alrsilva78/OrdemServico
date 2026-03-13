/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "patrimonio")
public class Patrimonio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pat_id")
    private Long patId;
    
    @Column(name = "pat_tombo")
    private String patTombo;
    
    @Column(name = "pat_descricao")
    private String patDescricao;
    
    @Column(name = "pat_situacao")
    private int patSituacao;
    
    @Column(name = "pat_usuario_insercao")
    private Long patUsuarioInsercao;
    
    @Column(name = "pat_data_insercao")
    private LocalDateTime patDataInsercao;
    
    @Column(name = "pat_usuario_alteracao")
    private Long patUsuarioAlteracao;
    
    @Column(name = "pat_data_alteracao")
    private LocalDateTime patDataAlteracao;
    
    @Column(name = "tpp_id")
    private Long tppId;
    
    // @Column(name = "loc_id")
    // private Long locId;
    
    // @Column(name = "pat_loc_nome")
    // private String patLocNome;
    
    @Column(name = "sec_id")
    private Long secId;


    /******************************* */



     @ManyToOne
    @JoinColumn(name = "loc_id", referencedColumnName = "loc_id", insertable = false, updatable = false)
    private Local local;

    // Mantenha o locId como está para compatibilidade
    @Column(name = "loc_id")
    private Long locId;

    @Column(name = "pat_loc_nome")
    private String patLocNome;


    // Adicione este método para obter o nome do local
    public String getLocalNome() {
        return this.local != null ? this.local.getLocNome() : this.patLocNome;
    }

    // Getters e Setters
    public Long getPatId() {
        return patId;
    }

    public void setPatId(Long patId) {
        this.patId = patId;
    }

    public String getPatTombo() {
        return patTombo;
    }

    public void setPatTombo(String patTombo) {
        this.patTombo = patTombo;
    }

    public String getPatDescricao() {
        return patDescricao;
    }

    public void setPatDescricao(String patDescricao) {
        this.patDescricao = patDescricao;
    }

    public int getPatSituacao() {
        return patSituacao;
    }

    public void setPatSituacao(int patSituacao) {
        this.patSituacao = patSituacao;
    }

    public Long getPatUsuarioInsercao() {
        return patUsuarioInsercao;
    }

    public void setPatUsuarioInsercao(Long patUsuarioInsercao) {
        this.patUsuarioInsercao = patUsuarioInsercao;
    }

    public LocalDateTime getPatDataInsercao() {
        return patDataInsercao;
    }

    public void setPatDataInsercao(LocalDateTime patDataInsercao) {
        this.patDataInsercao = patDataInsercao;
    }

    public Long getPatUsuarioAlteracao() {
        return patUsuarioAlteracao;
    }

    public void setPatUsuarioAlteracao(Long patUsuarioAlteracao) {
        this.patUsuarioAlteracao = patUsuarioAlteracao;
    }

    public LocalDateTime getPatDataAlteracao() {
        return patDataAlteracao;
    }

    public void setPatDataAlteracao(LocalDateTime patDataAlteracao) {
        this.patDataAlteracao = patDataAlteracao;
    }

    public Long getTppId() {
        return tppId;
    }

    public void setTppId(Long tppId) {
        this.tppId = tppId;
    }

    public Long getLocId() {
        return locId;
    }

    public void setLocId(Long locId) {
        this.locId = locId;
    }

    public String getPatLocNome() {
        return patLocNome;
    }

    public void setPatLocNome(String patLocNome) {
        this.patLocNome = patLocNome;
    }

    public Long getSecId() {
        return secId;
    }

    public void setSecId(Long secId) {
        this.secId = secId;
    }
}