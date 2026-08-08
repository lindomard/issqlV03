package br.com.intersys.isSqlV03.utils.jasperReport.model;

public class DadosParaConexaoModel {

    private int pBanco = 1;
    private String dbeUrl;
//    private String dbeHostName;
    private String dbeDatabase;
//    private String dbeServiceName;
    private String dbeUsuario;
    private String dbeSenha;
    private String dbeClassdriver;
    private int dbePorta;
    private String dbeDatabaseOuServiceName;



    public String getDbeUsuario() {
        return dbeUsuario;
    }

    public void setDbeUsuario(String dbeUsuario) {
        this.dbeUsuario = dbeUsuario;
    }

    public String getDbeSenha() {
        return dbeSenha;
    }

    public void setDbeSenha(String dbeSenha) {
        this.dbeSenha = dbeSenha;
    }


    public String getDbeUrl() {
        return dbeUrl;
    }

    public void setDbeUrl(String dbeUrl) {
        this.dbeUrl = dbeUrl;
    }

    public int getDbePorta() {
        return dbePorta;
    }

    public void setDbePorta(int dbePorta) {
        this.dbePorta = dbePorta;
    }

    public String getDbeClassdriver() {
        return dbeClassdriver;
    }

    public void setDbeClassdriver(String dbeClassdriver) {
        this.dbeClassdriver = dbeClassdriver;
    }

    public int getpBanco() {
        return pBanco;
    }

    public void setpBanco(int pBanco) {
        this.pBanco = pBanco;
    }

    public String getDbeDatabase() {
        return dbeDatabase;
    }

    public void setDbeDatabase(String dbeDatabase) {
        this.dbeDatabase = dbeDatabase;
    }


    public String getDbeDatabaseOuServiceName() {
        return dbeDatabaseOuServiceName;
    }

    public void setDbeDatabaseOuServiceName(String dbeDatabaseOuServiceName) {
        this.dbeDatabaseOuServiceName = dbeDatabaseOuServiceName;
    }
}


