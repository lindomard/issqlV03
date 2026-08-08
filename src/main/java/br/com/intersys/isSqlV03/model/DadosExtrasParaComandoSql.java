package br.com.intersys.isSqlV03.model;


public class DadosExtrasParaComandoSql {
    private String tabelasExtras;
    private String tabelasExtrasJoins;
    private String condicoesExtras;
    private String camposExtras;

    private String dadosJoin = "";


    public String getTabelasExtras() {
        return tabelasExtras;
    }

    public void setTabelasExtras(String tabelasExtras) {
        this.tabelasExtras = tabelasExtras;
    }

    public String getCondicoesExtras() {
        return condicoesExtras;
    }

    public void setCondicoesExtras(String condicoesExtras) {
        this.condicoesExtras = condicoesExtras;
    }

    public String getCamposExtras() {
        return camposExtras;
    }

    public void setCamposExtras(String camposExtras) {
        this.camposExtras = camposExtras;
    }

    public String getTabelasExtrasJoins() {
        return tabelasExtrasJoins;
    }

    public void setTabelasExtrasJoins(String tabelasExtrasJoins) {
        this.tabelasExtrasJoins = tabelasExtrasJoins;
    }

    public String getDadosJoin() {
        return dadosJoin;
    }

    public void setDadosJoin(String dadosJoin) {
        this.dadosJoin = dadosJoin;
    }
}

