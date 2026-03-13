/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "ordem_servico")
public class OrdemServico {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ods_id")
    private Long odsId;
    
    @Column(name = "ods_data_abertura")
    private LocalDateTime odsDataAbertura;
    
    @Column(name = "pat_id")
    private Long patId;
    
    @Column(name = "def_id")
    private Long defId;

     @ManyToOne
    @JoinColumn(name = "def_id", insertable = false, updatable = false)
    private DefeitoApresentado defeito;

    @Column(name = "ods_descricao_defeito")
    private String odsDescricaoDefeito;
    
    @Column(name = "ods_data_fechamento")
    private LocalDateTime odsDataFechamento;
    
    @Column(name = "usu_id_fechamento")
    private Long usuIdFechamento;
    
    @Column(name = "usu_id_tec_resp")
    private Long usuIdTecResp;
    
    @Column(name = "ods_status")
    private int odsStatus;
    
    @Column(name = "ods_descricao_servico")
    private String odsDescricaoServico;
    
    @Column(name = "ods_solucionada")
    private Integer odsSolucionada;
    
    @Column(name = "ods_avaliacao_servico")
    private Integer odsAvaliacaoServico;
    
    @Column(name = "externo")
    private boolean externo;
    
    @Column(name = "usu_id_abertura") 
    private Long usuIdAbertura;

    @Column(name = "prioridade")
    private boolean prioridade;

    @Column(name = "usu_id_laboratorio")
    private Long usuIdLaboratorio;

    @Column(name = "ods_data_ent_lab")
    private LocalDateTime odsDataEntLab;

    @Column(name = "ods_data_saida_lab")
    private LocalDateTime odsDataSaidaLab;

    @Column(name = "ods_descricao_lab")
    private String odsDescricaoLab;

    @Column(name = "ods_data_aval")
    private LocalDateTime odsDataAval;

    @Column(name = "ods_nome_contato")
    private String odsNomeContato;

    @Column(name = "ods_contato")
    private String odsContato;


    // Getters e Setters (ajustados para camelCase)

    public String getOdsNomeContato() {
        return odsNomeContato;
    }

    public void setOdsNomeContato(String odsNomeContato) {
        this.odsNomeContato = odsNomeContato;
    }

    public String getOdsContato() {
        return odsContato;
    }

    public void setOdsContato(String odsContato) {
        this.odsContato = odsContato;
    }

    public LocalDateTime getOdsDataAval() {
        return odsDataAval;
    }

    public void setOdsDataAval(LocalDateTime odsDataAval) {
        this.odsDataAval = odsDataAval;
    }

    public Long getUsuIdLaboratorio() {
        return usuIdLaboratorio;
    }

    public void setUsuIdLaboratorio(Long usuIdLaboratorio) {
        this.usuIdLaboratorio = usuIdLaboratorio;
    }

    public LocalDateTime getOdsDataEntLab() {
        return odsDataEntLab;
    }

    public void setOdsDataEntLab(LocalDateTime odsDataEntLab) {
        this.odsDataEntLab = odsDataEntLab;
    }

    public LocalDateTime getOdsDataSaidaLab() {
        return odsDataSaidaLab;
    }

    public void setOdsDataSaidaLab(LocalDateTime odsDataSaidaLab) {
        this.odsDataSaidaLab = odsDataSaidaLab;
    }

    public String getOdsDescricaoLab() {
        return odsDescricaoLab;
    }

    public void setOdsDescricaoLab(String odsDescricaoLab) {
        this.odsDescricaoLab = odsDescricaoLab;
    }

    public DefeitoApresentado getDefeito() {
        return defeito;
    }

    public void setDefeito(DefeitoApresentado defeito) {
        this.defeito = defeito;
    }

    public boolean isPrioridade() {
        return prioridade;
    }

    public void setPrioridade(boolean prioridade) {
        this.prioridade = prioridade;
    }
    public Long getUsuIdAbertura() {
        return usuIdAbertura;
    }

    public void setUsuIdAbertura(Long usuIdAbertura) {
        this.usuIdAbertura = usuIdAbertura;
    }

    public Long getDefId() {
        return defId;
    }

    public void setDefId(Long defId) {
        this.defId = defId;
    }

    public String getOdsDescricaoDefeito() {
        return odsDescricaoDefeito;
    }

    public void setOdsDescricaoDefeito(String odsDescricaoDefeito) {
        this.odsDescricaoDefeito = odsDescricaoDefeito;
    }

    public LocalDateTime getOdsDataFechamento() {
        return odsDataFechamento;
    }

    public void setOdsDataFechamento(LocalDateTime odsDataFechamento) {
        this.odsDataFechamento = odsDataFechamento;
    }

    public Long getUsuIdFechamento() {
        return usuIdFechamento;
    }

    public void setUsuIdFechamento(Long usuIdFechamento) {
        this.usuIdFechamento = usuIdFechamento;
    }

    public Long getUsuIdTecResp() {
        return usuIdTecResp;
    }

    public void setUsuIdTecResp(Long usuIdTecResp) {
        this.usuIdTecResp = usuIdTecResp;
    }

    public int getOdsStatus() {
        return odsStatus;
    }

    public void setOdsStatus(int odsStatus) {
        this.odsStatus = odsStatus;
    }

    public String getOdsDescricaoServico() {
        return odsDescricaoServico;
    }

    public void setOdsDescricaoServico(String odsDescricaoServico) {
        this.odsDescricaoServico = odsDescricaoServico;
    }

    public Integer getOdsSolucionada() {
        return odsSolucionada;
    }

    public void setOdsSolucionada(Integer odsSolucionada) {
        this.odsSolucionada = odsSolucionada;
    }

    public Integer getOdsAvaliacaoServico() {
        return odsAvaliacaoServico;
    }

    public void setOdsAvaliacaoServico(Integer odsAvaliacaoServico) {
        this.odsAvaliacaoServico = odsAvaliacaoServico;
    }

    public boolean isExterno() {
        return externo;
    }

    public void setExterno(boolean externo) {
        this.externo = externo;
    }

    public Long getPatId() {
        return patId;
    }

    public void setPatId(Long patId) {
        this.patId = patId;
    }

    public Long getOdsId() {
        return odsId;
    }

    public void setOdsId(Long odsId) {
        this.odsId = odsId;
    }

    public LocalDateTime getOdsDataAbertura() {
        return odsDataAbertura;
    }

    public void setOdsDataAbertura(LocalDateTime odsDataAbertura) {
        this.odsDataAbertura = odsDataAbertura;
    }
}