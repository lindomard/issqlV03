package br.com.intersys.isSqlV03.utils.jasperReport.model;

public class DadosDaEmpresaParaRelatorios {

    private int id;
    private String denom;
    private String cidade;
    private String uf;
    private String cnpj;
    private String ie;
    private String razao;
    private String aplicacao = "GENESYS";

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getDenom() {
        return denom;
    }

    public void setDenom(String denom) {
        this.denom = denom;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getIe() {
        return ie;
    }

    public void setIe(String ie) {
        this.ie = ie;
    }

    public String getRazao() {
        return razao;
    }

    public void setRazao(String razao) {
        this.razao = razao;
    }

    public String getAplicacao() {
        return aplicacao;
    }

    public void setAplicacao(String aplicacao) {
        this.aplicacao = aplicacao;
    }
}
