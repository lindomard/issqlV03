package br.com.intersys.isSqlV03.model;

public class DadosMelhorarRespostaEnvia {

    private String texto;
    private String textoDefault;
    private String titulo;
    private String dadosId;
    private Object dadostabela;

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Object getDadostabela() {
        return dadostabela;
    }

    public void setDadostabela(Object dadostabela) {
        this.dadostabela = dadostabela;
    }

    public String getDadosId() {
        return dadosId;
    }

    public void setDadosId(String dadosId) {
        this.dadosId = dadosId;
    }

    public String getTextoDefault() {
        return textoDefault;
    }

    public void setTextoDefault(String textoDefault) {
        this.textoDefault = textoDefault;
    }
}
