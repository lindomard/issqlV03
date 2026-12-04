package br.com.intersys.isSqlV03.model;

public class FilterFields {

    private String fieldApelido;

    private String nomeCampoNovo;

    private String tabela;
    private String tabelaAlias;

    private String fieldName;

    private Double tamanho = 0.0;


    private String fieldDescricao;

    private String aliqn;

    private String mask;

    public FilterFields() {

    }

    public FilterFields(String fieldApelido, String fieldName, Double tamanho, String fieldDescricao, String aliqn, String mask, String tabela, String tabelaAlias, String nomeCampoNovo) {
        this.fieldApelido = fieldApelido;
        this.fieldName = fieldName;
        this.tamanho = tamanho;
        this.fieldDescricao = fieldDescricao;
        this.aliqn = aliqn;
        this.mask = mask;
        this.tabela = tabela;
        this.tabelaAlias = tabelaAlias;
        this.nomeCampoNovo =  nomeCampoNovo;
    }

    public String getFieldApelido() {
        return fieldApelido;
    }

    public void setFieldApelido(String fieldApelido) {
        this.fieldApelido = fieldApelido;
    }

    public Double getTamanho() {
        return tamanho;
    }

    public void setTamanho(Double tamanho) {
        this.tamanho = tamanho;
    }

    public String getFieldDescricao() {
        return fieldDescricao;
    }

    public void setFieldDescricao(String fieldDescricao) {
        this.fieldDescricao = fieldDescricao;
    }

    public String getAliqn() {
        return aliqn;
    }

    public void setAliqn(String aliqn) {
        this.aliqn = aliqn;
    }

    public String getMask() {
        return mask;
    }

    public void setMask(String mask) {
        this.mask = mask;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getTabela() {
        return tabela;
    }

    public void setTabela(String tabela) {
        this.tabela = tabela;
    }

    public String getNomeCampoNovo() {
        return nomeCampoNovo;
    }

    public void setNomeCampoNovo(String nomeCampoNovo) {
        this.nomeCampoNovo = nomeCampoNovo;
    }

    public String getTabelaAlias() {
        return tabelaAlias;
    }

    public void setTabelaAlias(String tabelaAlias) {
        this.tabelaAlias = tabelaAlias;
    }
}
