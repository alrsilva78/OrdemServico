/*--------------------------------------------------------------
*@desenvolvido por Alan Lopes Rodrigues da Silva
*@Contatos: (021) 98207-6967 - informaticaalrsilva@hotmail.com
*---------------------------------------------------------------*/
package com.pmbr.ordemservico.dto;

import java.time.LocalDateTime;


public class OrdemServicoDTO {
    private Long ods_id;
    private LocalDateTime ods_data_abertura;
    private Long pat_id;
    private Long usu_id_abertura;
    private Long def_id;
    private String ods_descricao_defeito;
    private LocalDateTime ods_data_fechamento;
    private Long usu_id_fechamento;
    private Long usu_id_tec_resp;
    private int ods_status;
    private String ods_descricao_servico;
    private Integer ods_solucionada;
    private Integer ods_avaliacao_servico;
    private boolean externo;
    private String usu_nome_abertura;
    private String tecNome;
    private String secNome;  
    private String patDescricao; 
    private String locNome; 
    private boolean prioridade;
    private String defNome;
    private String tpp_nome;
    private Long usu_id_laboratorio;
    private LocalDateTime ods_data_ent_lab;
    private LocalDateTime ods_data_saida_lab;
    private String ods_descricao_lab;
    private String tecLab;
    private LocalDateTime ods_data_aval;
    private String patTombo;
    public String ods_nome_contato;
    public String ods_contato;
    private String usu_celular;
    private String locEndereco;

/*********************Getters e Setters******************************/

    public String getLocEndereco() {
        return locEndereco;
    }

    public void setLocEndereco(String locEndereco) {
        this.locEndereco = locEndereco;
    }


    public String getUsu_celular() {
        return usu_celular;
    }

    public void setUsu_celular(String usu_celular) {
        this.usu_celular = usu_celular;
    }


     public String getPatTombo() {
        return patTombo;
    }

    public void setPatTombo(String patTombo) {
        this.patTombo = patTombo;
    }


     public String getOds_nome_contato() {
        return ods_nome_contato;
    }

    public void setOds_nome_contato(String ods_nome_contato) {
        this.ods_nome_contato = ods_nome_contato;
    }

    public String getOds_contato() {
        return ods_contato;
    }

    public void setOds_contato(String ods_contato) {
        this.ods_contato = ods_contato;
    }

    public LocalDateTime getOds_data_aval() {
        return ods_data_aval;
    }

    public void setOds_data_aval(LocalDateTime ods_data_aval) {
        this.ods_data_aval = ods_data_aval;
    }

    public String getTecLab() {
    return tecLab;
    }

    public void setTecLab(String tecLab) {
        this.tecLab = tecLab;
    }

    public Long getUsu_id_laboratorio() {
        return usu_id_laboratorio;
    }

    public void setUsu_id_laboratorio(Long usu_id_laboratorio) {
        this.usu_id_laboratorio = usu_id_laboratorio;
    }

    public LocalDateTime getOds_data_ent_lab() {
        return ods_data_ent_lab;
    }

    public void setOds_data_ent_lab(LocalDateTime ods_data_ent_lab) {
        this.ods_data_ent_lab = ods_data_ent_lab;
    }

    public LocalDateTime getOds_data_saida_lab() {
        return ods_data_saida_lab;
    }

    public void setOds_data_saida_lab(LocalDateTime ods_data_saida_lab) {
        this.ods_data_saida_lab = ods_data_saida_lab;
    }

    public String getOds_descricao_lab() {
        return ods_descricao_lab;
    }

    public void setOds_descricao_lab(String ods_descricao_lab) {
        this.ods_descricao_lab = ods_descricao_lab;
    }


    public String getTpp_nome() {
        return tpp_nome;
    }
    
    public void setTpp_nome(String tpp_nome) {
        this.tpp_nome = tpp_nome;
    }

    public String getDefNome() {
        return defNome;
    }

    public void setDefNome(String defNome) {
        this.defNome = defNome;
    }

    public boolean isPrioridade() {
            return prioridade;
    }

    public void setPrioridade(boolean prioridade) {
        this.prioridade = prioridade;
    }

     public String getSecNome() {
        return secNome;
    }

    public void setSecNome(String secNome) {
        this.secNome = secNome;
    }

    public String getPatDescricao() {
        return patDescricao;
    }

    public void setPatDescricao(String patDescricao) {
        this.patDescricao = patDescricao;
    }

    public String getLocNome() {
        return locNome;
    }

    public void setLocNome(String locNome) {
        this.locNome = locNome;
    }

    public String getTecNome() {
        return tecNome;
    }

    public void setTecNome(String tecNome) {
        this.tecNome = tecNome;
    }
    
    public String getUsuNomeAbertura() {
        return usu_nome_abertura;
    }

    public void setUsuNomeAbertura(String usu_nome_abertura) {
        this.usu_nome_abertura = usu_nome_abertura;
    }
    
    public Long getUsuIdAbertura() {
        return usu_id_abertura;
    }

    public Long getDefId() {
        return def_id;
    }

    public String getOdsDescricaoDefeito() {
        return ods_descricao_defeito;
    }

    public LocalDateTime getOdsDataFechamento() {
        return ods_data_fechamento;
    }

    public Long getUsuIdFechamento() {
        return usu_id_fechamento;
    }

    public Long getUsuIdTecResp() {
        return usu_id_tec_resp;
    }

    public int getOdsStatus() {
        return ods_status;
    }

    public String getOdsDescricaoServico() {
        return ods_descricao_servico;
    }

    public Integer getOdsSolucionada() {
        return ods_solucionada;
    }

    public Integer getOdsAvaliacaoServico() {
        return ods_avaliacao_servico;
    }

    public boolean isExterno() {
        return externo;
    }

    public void setUsuIdAbertura(Long usu_id_abertura) {
        this.usu_id_abertura = usu_id_abertura;
    }

    public void setDefId(Long def_id) {
        this.def_id = def_id;
    }

    public void setOdsDescricaoDefeito(String ods_descricao_defeito) {
        this.ods_descricao_defeito = ods_descricao_defeito;
    }

    public void setOdsDataFechamento(LocalDateTime ods_data_fechamento) {
        this.ods_data_fechamento = ods_data_fechamento;
    }

    public void setUsuIdFechamento(Long usu_id_fechamento) {
        this.usu_id_fechamento = usu_id_fechamento;
    }

    public void setUsuIdTecResp(Long usu_id_tec_resp) {
        this.usu_id_tec_resp = usu_id_tec_resp;
    }

    public void setOdsStatus(int ods_status) {
        this.ods_status = ods_status;
    }

    public void setOdsDescricaoServico(String ods_descricao_servico) {
        this.ods_descricao_servico = ods_descricao_servico;
    }

    public void setOdsSolucionada(Integer ods_solucionada) {
        this.ods_solucionada = ods_solucionada;
    }

    public void setOdsAvaliacaoServico(Integer ods_avaliacao_servico) {
        this.ods_avaliacao_servico = ods_avaliacao_servico;
    }

    public void setExterno(boolean externo) {
        this.externo = externo;
    }

    public Long getPatId() {
        return pat_id;
    }

    public void setPatId(Long pat_id) {
        this.pat_id = pat_id;
    }

    // Getters e Setters - CORRIGIDOS
    public Long getOdsId() {
        return ods_id;
    }

    public void setOdsId(Long ods_id) {
        this.ods_id = ods_id;
    }

    public LocalDateTime getOdsDataAbertura() {  
        return ods_data_abertura;
    }

    public void setOdsDataAbertura(LocalDateTime ods_data_abertura) {  
        this.ods_data_abertura = ods_data_abertura;
    }
}