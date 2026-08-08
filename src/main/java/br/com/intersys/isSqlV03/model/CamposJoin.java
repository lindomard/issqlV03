package br.com.intersys.isSqlV03.model;

public class CamposJoin {

    private String tabelaPai;
    private String tabelaFilho;
    private String campoPai;
    private String CampoFilho;
    private String sql;




    private String tabelaFilhoCatalog="";

    private Boolean eOnetoOne = false;
    private Boolean eOnetoMany = false;
    private Boolean eManytoMany = false;
    private Boolean eManytoOne = false;

    private String tabelaPaiField;
    public CamposJoin() {

    }


    public CamposJoin(String tabelaPai, String tabelaFilho, String campoPai, String campoFilho, String sql) {
        this.tabelaPai = tabelaPai;
        this.tabelaFilho = tabelaFilho;
        this.campoPai = campoPai;
        CampoFilho = campoFilho;
        this.sql = sql;
    }

    public String getCampoPai() {
        return campoPai;
    }

    public void setCampoPai(String campoPai) {
        this.campoPai = campoPai;
    }

    public String getCampoFilho() {
        return CampoFilho;
    }

    public void setCampoFilho(String campoFilho) {
        CampoFilho = campoFilho;
    }

    public String getTabelaFilho() {
        return tabelaFilho;
    }

    public void setTabelaFilho(String tabelaFilho) {
        this.tabelaFilho = tabelaFilho;
    }

    public String getTabelaPai() {
        return tabelaPai;
    }

    public void setTabelaPai(String tabelaPai) {
        this.tabelaPai = tabelaPai;
    }

    public String getSql() {
        return sql;
    }

    public void setSql(String sql) {
        this.sql = sql;
    }

    public Boolean geteOnetoOne() {
        return eOnetoOne;
    }

    public void seteOnetoOne(Boolean eOnetoOne) {
        this.eOnetoOne = eOnetoOne;
    }

    public Boolean geteOnetoMany() {
        return eOnetoMany;
    }

    public void seteOnetoMany(Boolean eOnetoMany) {
        this.eOnetoMany = eOnetoMany;
    }

    public Boolean geteManytoMany() {
        return eManytoMany;
    }

    public void seteManytoMany(Boolean eManytoMany) {
        this.eManytoMany = eManytoMany;
    }

    public Boolean geteManytoOne() {
        return eManytoOne;
    }

    public void seteManytoOne(Boolean eManytoOne) {
        this.eManytoOne = eManytoOne;
    }

    public String getTabelaPaiField() {
        return tabelaPaiField;
    }

    public void setTabelaPaiField(String tabelaPaiField) {
        this.tabelaPaiField = tabelaPaiField;
    }

    public String getTabelaFilhoCatalog() {
        return tabelaFilhoCatalog;
    }

    public void setTabelaFilhoCatalog(String tabelaFilhoCatalog) {
        this.tabelaFilhoCatalog = tabelaFilhoCatalog;
    }
}
