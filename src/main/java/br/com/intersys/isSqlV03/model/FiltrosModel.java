package br.com.intersys.isSqlV03.model;



import java.util.List;

public class FiltrosModel {

    private String filtrosDiretos = "";
    private String filtrosIndiretos = "";
    private String camposParaSelect= "";
    private String camposParaSelectPrim= "";
    private String tabela = "";
    private String order  = "";
    private String comandoSql = "";
    private String comandoCount = "";
    private String mFrom = "";
    private String dadosParaPlanilha = "";
    private List<CamposDaTabela> definicoesDosCampos;

    private List<CamposDefaultParaRelatorio> camposDefaultParaRelatorioList;



    public String getFiltrosDiretos() {
        return filtrosDiretos;
    }

    public void setFiltrosDiretos(String filtrosDiretos) {
        this.filtrosDiretos = filtrosDiretos;
    }

    public String getFiltrosIndiretos() {
        return filtrosIndiretos;
    }

    public void setFiltrosIndiretos(String filtrosIndiretos) {
        this.filtrosIndiretos = filtrosIndiretos;
    }

    public String getCamposParaSelect() {
        return camposParaSelect;
    }

    public void setCamposParaSelect(String camposParaSelect) {
        this.camposParaSelect = camposParaSelect;
    }

    public String getTabela() {
        return tabela;
    }

    public void setTabela(String tabela) {
        this.tabela = tabela;
    }

    public String getOrder() {
        return order;
    }

    public void setOrder(String order) {
        this.order = order;
    }

    public String getComandoSql() {

        return comandoSql;
    }

    public void setComandoSql(String comandoSql) {
        this.comandoSql = comandoSql;
    }

    public String getComandoCount() {
        return comandoCount;
    }

    public void setComandoCount(String comandoCount) {
        this.comandoCount = comandoCount;
    }

    public List<CamposDaTabela> getDefinicoesDosCampos() {
        return definicoesDosCampos;
    }

    public void setDefinicoesDosCampos(List<CamposDaTabela> definicoesDosCampos) {
        this.definicoesDosCampos = definicoesDosCampos;
    }

    public List<CamposDefaultParaRelatorio> getCamposDefaultParaRelatorioList() {
        return camposDefaultParaRelatorioList;
    }

    public void setCamposDefaultParaRelatorioList(List<CamposDefaultParaRelatorio> camposDefaultParaRelatorioList) {
        this.camposDefaultParaRelatorioList = camposDefaultParaRelatorioList;
    }

    public String getmFrom() {
        return mFrom;
    }

    public void setmFrom(String mFrom) {
        this.mFrom = mFrom;
    }

    public String getDadosParaPlanilha() {
        return dadosParaPlanilha;
    }

    public void setDadosParaPlanilha(String dadosParaPlanilha) {
        this.dadosParaPlanilha = dadosParaPlanilha;
    }

    public String getCamposParaSelectPrim() {
        return camposParaSelectPrim;
    }

    public void setCamposParaSelectPrim(String camposParaSelectPrim) {
        this.camposParaSelectPrim = camposParaSelectPrim;
    }
}
