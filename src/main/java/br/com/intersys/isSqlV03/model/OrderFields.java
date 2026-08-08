package br.com.intersys.isSqlV03.model;

public class OrderFields {

    private String fieldApelido;
    private int descending;



    public OrderFields(String fieldApelido, int descending) {
        this.fieldApelido = fieldApelido;
        this.descending = descending;
    }
    public OrderFields() {

    }


    public String getFieldApelido() {
        return fieldApelido;
    }

    public void setFieldApelido(String fieldApelido) {
        this.fieldApelido = fieldApelido;
    }

    public int getDescending() {
        return descending;
    }

    public void setDescending(int descending) {
        this.descending = descending;
    }
}
