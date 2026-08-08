package br.com.intersys.isSqlV03.model;

public class DadosDoCampo {

    private String definicao = "NC";
    private String descricao = "NUMBER" ;
    private Double tamanhoPerc = 0.00;
    private int tamanhoPercFixo = 0;
    private int tamanhoRelPixel = 0;
    private int ordemRel = 0;
    private int ordemLista = 0;
    private int ordemPesqPor = 0;
    private String alinha = "E";

    private String mask = "";

    private int ordemConsultaPor = 0;
    private int manyToOne = 0;

    private Boolean eNativo = true;


    private int grupoCab = 0;
    private String nomeGrupoCab = "";

    private int ordemResCons = 0;
    private int ordemResConsDesc = 0;

    private int ordemRelResult = 0;
    private int ordemRelResultDesc = 0;

    public String getDefinicao() {
        return definicao;
    }

    public void setDefinicao(String definicao) {
        this.definicao = definicao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }


    public int getOrdemRel() {
        return ordemRel;
    }

    public void setOrdemRel(int ordemRel) {
        this.ordemRel = ordemRel;
    }

    public int getOrdemLista() {
        return ordemLista;
    }

    public void setOrdemLista(int ordemLista) {
        this.ordemLista = ordemLista;
    }

    public String getAlinha() {
        return alinha;
    }

    public void setAlinha(String alinha) {
        this.alinha = alinha;
    }

    public String getMask() {
        return mask;
    }

    public void setMask(String mask) {
        this.mask = mask;
    }

    public int getOrdemPesqPor() {
        return ordemPesqPor;
    }

    public void setOrdemPesqPor(int ordemPesqPor) {
        this.ordemPesqPor = ordemPesqPor;
    }

    public Double getTamanhoPerc() {
        return tamanhoPerc;
    }

    public void setTamanhoPerc(Double tamanhoPerc) {
        this.tamanhoPerc = tamanhoPerc;
    }

    public int getTamanhoPercFixo() {
        return tamanhoPercFixo;
    }

    public void setTamanhoPercFixo(int tamanhoPercFixo) {
        this.tamanhoPercFixo = tamanhoPercFixo;
    }

    public int getOrdemConsultaPor() {
        return ordemConsultaPor;
    }

    public void setOrdemConsultaPor(int ordemConsultaPor) {
        this.ordemConsultaPor = ordemConsultaPor;
    }

    public int getManyToOne() {
        return manyToOne;
    }

    public void setManyToOne(int manyToOne) {
        this.manyToOne = manyToOne;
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

    public int getTamanhoRelPixel() {
        return tamanhoRelPixel;
    }

    public void setTamanhoRelPixel(int tamanhoRelPixel) {
        this.tamanhoRelPixel = tamanhoRelPixel;
    }

    public Boolean geteNativo() {
        return eNativo;
    }

    public void seteNativo(Boolean eNativo) {
        this.eNativo = eNativo;
    }
}
