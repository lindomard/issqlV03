package br.com.intersys.isSqlV03.model.Cadrelpad;

public class CadrelpadFiltrarDTO {

    private Long rpfId;

    private Long rpfIdCab = 0L;

    private String rpfNomeCampo = "_";

    private String rpfEOuOr = "and";

    private Long rpfOrdem = 0L;

    private String rpfCondicao = "=";

    private Long rpfGrupo = 0L;


    public Long getRpfId() {
        return rpfId;
    }

    public void setRpfId(Long rpfId) {
        this.rpfId = rpfId;
    }

    public Long getRpfIdCab() {
        return rpfIdCab;
    }

    public void setRpfIdCab(Long rpfIdCab) {
        this.rpfIdCab = rpfIdCab;
    }

    public String getRpfNomeCampo() {
        return rpfNomeCampo;
    }

    public void setRpfNomeCampo(String rpfNomeCampo) {
        this.rpfNomeCampo = rpfNomeCampo;
    }

    public String getRpfEOuOr() {
        return rpfEOuOr;
    }

    public void setRpfEOuOr(String rpfEOuOr) {
        this.rpfEOuOr = rpfEOuOr;
    }

    public Long getRpfOrdem() {
        return rpfOrdem;
    }

    public void setRpfOrdem(Long rpfOrdem) {
        this.rpfOrdem = rpfOrdem;
    }

    public String getRpfCondicao() {
        return rpfCondicao;
    }

    public void setRpfCondicao(String rpfCondicao) {
        this.rpfCondicao = rpfCondicao;
    }

    public Long getRpfGrupo() {
        return rpfGrupo;
    }

    public void setRpfGrupo(Long rpfGrupo) {
        this.rpfGrupo = rpfGrupo;
    }
}
