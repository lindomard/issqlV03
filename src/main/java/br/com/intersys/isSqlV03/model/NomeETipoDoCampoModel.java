package br.com.intersys.isSqlV03.model;

public class NomeETipoDoCampoModel {

    private String nomeDoCampoOriginal = "";
    private String tipoDados = "";
    private String nomeTabela = "";


    public String getNomeDoCampoOriginal() {
        return nomeDoCampoOriginal;
    }

    public void setNomeDoCampoOriginal(String nomeDoCampoOriginal) {
        this.nomeDoCampoOriginal = nomeDoCampoOriginal;
    }

    public String getTipoDados() {
        return tipoDados;
    }

    public void setTipoDados(String tipoDados) {
        this.tipoDados = tipoDados;
    }

    public String getNomeTabela() {
        return nomeTabela;
    }

    public void setNomeTabela(String nomeTabela) {
        this.nomeTabela = nomeTabela;
    }



}
