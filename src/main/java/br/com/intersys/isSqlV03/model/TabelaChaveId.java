package br.com.intersys.isSqlV03.model;



public class TabelaChaveId {

    private String nomeTabela;
    private String nomeTabelaAlias;
    private String nomeTabelaField;
    private String chaveId;
    private String chaveIdRefer="";

    public TabelaChaveId(String nomeTabela, String nomeTabelaAlias, String nomeTabelaField, String chaveId) {
        this.nomeTabela = nomeTabela;
        this.nomeTabelaAlias = nomeTabelaAlias;
        this.nomeTabelaField = nomeTabelaField;
        this.chaveId = chaveId;
    }

    public String getNomeTabela() {
        return nomeTabela;
    }

    public void setNomeTabela(String nomeTabela) {
        this.nomeTabela = nomeTabela;
    }

    public String getChaveId() {
        return chaveId;
    }

    public void setChaveId(String chaveId) {
        this.chaveId = chaveId;
    }

    public String getNomeTabelaField() {
        return nomeTabelaField;
    }

    public void setNomeTabelaField(String nomeTabelaField) {
        this.nomeTabelaField = nomeTabelaField;
    }

    public String getChaveIdRefer() {
        return chaveIdRefer;
    }

    public void setChaveIdRefer(String chaveIdRefer) {
        this.chaveIdRefer = chaveIdRefer;
    }

    public String getNomeTabelaAlias() {
        return nomeTabelaAlias;
    }

    public void setNomeTabelaAlias(String nomeTabelaAlias) {
        this.nomeTabelaAlias = nomeTabelaAlias;
    }
}
