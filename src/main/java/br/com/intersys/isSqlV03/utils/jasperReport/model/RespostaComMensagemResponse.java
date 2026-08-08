package br.com.intersys.isSqlV03.utils.jasperReport.model;

public class RespostaComMensagemResponse {

    private boolean ok = true;

    private long mInteiro = 0l;

    private String mensagemErro="";

    private String mensagemObs="";

    public boolean isOk() {
        return ok;
    }

    public void setOk(boolean ok) {
        this.ok = ok;
    }

    public String getMensagemErro() {
        return mensagemErro;
    }

    public void setMensagemErro(String mensagemErro) {
        this.mensagemErro = mensagemErro;
    }

    public String getMensagemObs() {
        return mensagemObs;
    }

    public void setMensagemObs(String mensagemObs) {
        this.mensagemObs = mensagemObs;
    }

    public long getmInteiro() {
        return mInteiro;
    }

    public void setmInteiro(long mInteiro) {
        this.mInteiro = mInteiro;
    }
}
