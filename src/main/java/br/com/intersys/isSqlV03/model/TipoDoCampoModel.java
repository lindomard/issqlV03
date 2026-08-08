package br.com.intersys.isSqlV03.model;

public class TipoDoCampoModel {

    private boolean existe = false;

    private String tipoDoCampo="";

    public boolean isExiste() {
        return existe;
    }

    public void setExiste(boolean existe) {
        this.existe = existe;
    }

    public String getTipoDoCampo() {
        return tipoDoCampo;
    }

    public void setTipoDoCampo(String tipoDoCampo) {
        this.tipoDoCampo = tipoDoCampo;
    }
}
