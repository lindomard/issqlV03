package br.com.intersys.isSqlV03.model;

import java.util.List;

public class CamposDaTabela {

    private String nomeCampoApelido;
    private String nomeCampo;
    private String nomeCampoReferPai;

    private String novoNome;
    private String nomeTabela;
    private String nomeTabelaAlias;
    private String nomeCompletoCampo;
    private boolean eFormula=false;
    private boolean eChavePrimaria=false;
    private String dataType;


    private int tamanho = 0;
    private int qtdDec = 0;
    private String descricao;
    private int nivel;

    private String mask = "";
    private String alinhamento = "E";


    private Double tamRelatorioPerc = 0.00;
    private int tamRelatorioPixel = 0;

    private Boolean tamRelatorioFixo = false;
    private String aceitaLike = "N";

    private int ordemFieldsFiltros = 0;

    private int ordemLista = 0;
    private int ordemRelatorio = 0;
    private int ordemPesqPor = 0;

    private String chavePrimaria;

    private String tipo;


    private String[] nomeIdCampoReference;
    private String[] nomeIdCampo;

    private String tabelas;
    private String condicoes;
    private String siglas;
    private String nomeClasse;
    private Boolean eTransient=false;
    private boolean calculado;
    private Boolean detail = true;
    private String valorDefault;

    private boolean manyToOne=false;
    private boolean manyToMany=false;

    private boolean oneToMany=false;
    private boolean oneToOne=false;
    private String nomeTabelaReferencia;

    private int grupoCab = 0;
    private String nomeGrupoCab = "";

    private int ordemResCons = 0;
    private int ordemResConsDesc = 0;

    private int ordemRelResult = 0;
    private int ordemRelResultDesc = 0;
    private int getQtdReg = 0;

    private Boolean eNativo = true;



    private List<CamposJoin> camposJoinList;

    public String getNomeCampoApelido() {
        return nomeCampoApelido;
    }

    public void setNomeCampoApelido(String nomeCampoApelido) {
        this.nomeCampoApelido = nomeCampoApelido;
    }

    public String getNomeCampo() {
        return nomeCampo;
    }

    public void setNomeCampo(String nomeCampo) {
        this.nomeCampo = nomeCampo;
    }

    public String getNovoNome() {
        return novoNome;
    }

    public void setNovoNome(String novoNome) {
        this.novoNome = novoNome;
    }

    public String getNomeTabela() {
        return nomeTabela;
    }

    public void setNomeTabela(String nomeTabela) {
        this.nomeTabela = nomeTabela;
    }

    public String getNomeCompletoCampo() {
        return nomeCompletoCampo;
    }

    public void setNomeCompletoCampo(String nomeCompletoCampo) {
        this.nomeCompletoCampo = nomeCompletoCampo;
    }

    public boolean iseFormula() {
        return eFormula;
    }

    public void seteFormula(boolean eFormula) {
        this.eFormula = eFormula;
    }

    public boolean iseChavePrimaria() {
        return eChavePrimaria;
    }

    public void seteChavePrimaria(boolean eChavePrimaria) {
        this.eChavePrimaria = eChavePrimaria;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public int getTamanho() {
        return tamanho;
    }

    public void setTamanho(int tamanho) {
        this.tamanho = tamanho;
    }

    public int getQtdDec() {
        return qtdDec;
    }

    public void setQtdDec(int qtdDec) {
        this.qtdDec = qtdDec;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = nivel;
    }

    public String getMask() {
        return mask;
    }

    public void setMask(String mask) {
        this.mask = mask;
    }

    public String getAlinhamento() {
        return alinhamento;
    }

    public void setAlinhamento(String alinhamento) {
        this.alinhamento = alinhamento;
    }
    public Boolean getTamRelatorioFixo() {
        return tamRelatorioFixo;
    }

    public Double getTamRelatorioPerc() {
        return tamRelatorioPerc;
    }

    public void setTamRelatorioPerc(Double tamRelatorioPerc) {
        this.tamRelatorioPerc = tamRelatorioPerc;
    }

    public int getTamRelatorioPixel() {
        return tamRelatorioPixel;
    }

    public void setTamRelatorioPixel(int tamRelatorioPixel) {
        this.tamRelatorioPixel = tamRelatorioPixel;
    }

    public void setTamRelatorioFixo(Boolean tamRelatorioFixo) {
        this.tamRelatorioFixo = tamRelatorioFixo;
    }

    public String getAceitaLike() {
        return aceitaLike;
    }

    public void setAceitaLike(String aceitaLike) {
        this.aceitaLike = aceitaLike;
    }

    public int getOrdemFieldsFiltros() {
        return ordemFieldsFiltros;
    }

    public void setOrdemFieldsFiltros(int ordemFieldsFiltros) {
        this.ordemFieldsFiltros = ordemFieldsFiltros;
    }

    public int getOrdemLista() {
        return ordemLista;
    }

    public void setOrdemLista(int ordemLista) {
        this.ordemLista = ordemLista;
    }

    public int getOrdemRelatorio() {
        return ordemRelatorio;
    }

    public void setOrdemRelatorio(int ordemRelatorio) {
        this.ordemRelatorio = ordemRelatorio;
    }

    public int getOrdemPesqPor() {
        return ordemPesqPor;
    }

    public void setOrdemPesqPor(int ordemPesqPor) {
        this.ordemPesqPor = ordemPesqPor;
    }

    public String getNomeCampoReferPai() {
        return nomeCampoReferPai;
    }

    public void setNomeCampoReferPai(String nomeCampoReferPai) {
        this.nomeCampoReferPai = nomeCampoReferPai;
    }

    public List<CamposJoin> getCamposJoinList() {
        return camposJoinList;
    }

    public void setCamposJoinList(List<CamposJoin> camposJoinList) {
        this.camposJoinList = camposJoinList;
    }

    public String getChavePrimaria() {
        return chavePrimaria;
    }

    public void setChavePrimaria(String chavePrimaria) {
        this.chavePrimaria = chavePrimaria;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String[] getNomeIdCampoReference() {
        return nomeIdCampoReference;
    }

    public void setNomeIdCampoReference(String[] nomeIdCampoReference) {
        this.nomeIdCampoReference = nomeIdCampoReference;
    }

    public String[] getNomeIdCampo() {
        return nomeIdCampo;
    }

    public void setNomeIdCampo(String[] nomeIdCampo) {
        this.nomeIdCampo = nomeIdCampo;
    }

    public String getTabelas() {
        return tabelas;
    }

    public void setTabelas(String tabelas) {
        this.tabelas = tabelas;
    }

    public String getCondicoes() {
        return condicoes;
    }

    public void setCondicoes(String condicoes) {
        this.condicoes = condicoes;
    }

    public String getSiglas() {
        return siglas;
    }

    public void setSiglas(String siglas) {
        this.siglas = siglas;
    }

    public String getNomeClasse() {
        return nomeClasse;
    }

    public void setNomeClasse(String nomeClasse) {
        this.nomeClasse = nomeClasse;
    }

    public Boolean geteTransient() {
        return eTransient;
    }

    public void seteTransient(Boolean eTransient) {
        this.eTransient = eTransient;
    }

    public Boolean getDetail() {
        return detail;
    }

    public void setDetail(Boolean detail) {
        this.detail = detail;
    }

    public String getValorDefault() {
        return valorDefault;
    }

    public void setValorDefault(String valorDefault) {
        this.valorDefault = valorDefault;
    }

    public boolean isManyToOne() {
        return manyToOne;
    }

    public void setManyToOne(boolean manyToOne) {
        this.manyToOne = manyToOne;
    }

    public boolean isManyToMany() {
        return manyToMany;
    }

    public void setManyToMany(boolean manyToMany) {
        this.manyToMany = manyToMany;
    }

    public boolean isOneToMany() {
        return oneToMany;
    }

    public void setOneToMany(boolean oneToMany) {
        this.oneToMany = oneToMany;
    }

    public boolean isOneToOne() {
        return oneToOne;
    }

    public void setOneToOne(boolean oneToOne) {
        this.oneToOne = oneToOne;
    }

    public String getNomeTabelaReferencia() {
        return nomeTabelaReferencia;
    }

    public void setNomeTabelaReferencia(String nomeTabelaReferencia) {
        this.nomeTabelaReferencia = nomeTabelaReferencia;
    }

    public int getGrupoCab() {
        return grupoCab;
    }

    public void setGrupoCab(int grupoCab) {
        this.grupoCab = grupoCab;
    }

    public String getNomeGrupoCab() {
        return nomeGrupoCab;
    }

    public void setNomeGrupoCab(String nomeGrupoCab) {
        this.nomeGrupoCab = nomeGrupoCab;
    }

    public int getOrdemResCons() {
        return ordemResCons;
    }

    public void setOrdemResCons(int ordemResCons) {
        this.ordemResCons = ordemResCons;
    }

    public int getOrdemResConsDesc() {
        return ordemResConsDesc;
    }

    public void setOrdemResConsDesc(int ordemResConsDesc) {
        this.ordemResConsDesc = ordemResConsDesc;
    }

    public int getOrdemRelResult() {
        return ordemRelResult;
    }

    public void setOrdemRelResult(int ordemRelResult) {
        this.ordemRelResult = ordemRelResult;
    }

    public int getOrdemRelResultDesc() {
        return ordemRelResultDesc;
    }

    public void setOrdemRelResultDesc(int ordemRelResultDesc) {
        this.ordemRelResultDesc = ordemRelResultDesc;
    }

    public int getGetQtdReg() {
        return getQtdReg;
    }

    public void setGetQtdReg(int getQtdReg) {
        this.getQtdReg = getQtdReg;
    }

    public Boolean geteNativo() {
        return eNativo;
    }

    public void seteNativo(Boolean eNativo) {
        this.eNativo = eNativo;
    }

    public boolean isCalculado() {
        return calculado;
    }

    public void setCalculado(boolean calculado) {
        this.calculado = calculado;
    }

    public String getNomeTabelaAlias() {
        return nomeTabelaAlias;
    }

    public void setNomeTabelaAlias(String nomeTabelaAlias) {
        this.nomeTabelaAlias = nomeTabelaAlias;
    }
}
