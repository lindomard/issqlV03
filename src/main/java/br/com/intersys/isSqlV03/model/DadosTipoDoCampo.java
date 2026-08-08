package br.com.intersys.isSqlV03.model;

public class DadosTipoDoCampo {

    private String mTipo;
    private int pTam=0;
    private int pQtdDec=0;
    private String pDefault="";
    private boolean pNotNull=false;
    private boolean pAutoIncrement=false;
    private boolean pPrimaryKey=false;

    public String getmTipo() {
        return mTipo;
    }

    public void setmTipo(String mTipo) {
        this.mTipo = mTipo;
    }

    public int getpTam() {
        return pTam;
    }

    public void setpTam(int pTam) {
        this.pTam = pTam;
    }

    public int getpQtdDec() {
        return pQtdDec;
    }

    public void setpQtdDec(int pQtdDec) {
        this.pQtdDec = pQtdDec;
    }

    public String getpDefault() {
        return pDefault;
    }

    public void setpDefault(String pDefault) {
        this.pDefault = pDefault;
    }

    public boolean ispNotNull() {
        return pNotNull;
    }

    public void setpNotNull(boolean pNotNull) {
        this.pNotNull = pNotNull;
    }

    public boolean ispAutoIncrement() {
        return pAutoIncrement;
    }

    public void setpAutoIncrement(boolean pAutoIncrement) {
        this.pAutoIncrement = pAutoIncrement;
    }

    public boolean ispPrimaryKey() {
        return pPrimaryKey;
    }

    public void setpPrimaryKey(boolean pPrimaryKey) {
        this.pPrimaryKey = pPrimaryKey;
    }
}
