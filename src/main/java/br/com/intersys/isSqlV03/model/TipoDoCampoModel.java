package br.com.intersys.isSqlV03.model;

public class TipoDoCampoModel {

    private boolean existe = false;

    private String tipoDoCampo="";

    private String nomeDoCampo="";
    private String nomeDoCampoApelido="";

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

    public String getNomeDoCampo() {
        return nomeDoCampo;
    }

    public void setNomeDoCampo(String nomeDoCampo) {
        this.nomeDoCampo = nomeDoCampo;
    }

    public String getNomeDoCampoApelido() {
        return nomeDoCampoApelido;
    }

    public void setNomeDoCampoApelido(String nomeDoCampoApelido) {
        this.nomeDoCampoApelido = nomeDoCampoApelido;
    }
}
