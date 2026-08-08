package br.com.intersys.isSqlV03.model;

public class CamposDefaultParaRelatorio {

    private String nomeCampoApelido;
    private String nomeCampoOriginal;
    private int ordem = 0;

    private Double tamanho = 0.00;

    private String fieldDescricao;
    private String aliqn;

    public String getNomeCampoApelido() {
        return nomeCampoApelido;
    }

    public void setNomeCampoApelido(String nomeCampoApelido) {
        this.nomeCampoApelido = nomeCampoApelido;
    }

    public String getNomeCampoOriginal() {
        return nomeCampoOriginal;
    }

    public void setNomeCampoOriginal(String nomeCampoOriginal) {
        this.nomeCampoOriginal = nomeCampoOriginal;
    }

    public int getOrdem() {
        return ordem;
    }

    public void setOrdem(int ordem) {
        this.ordem = ordem;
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
}
