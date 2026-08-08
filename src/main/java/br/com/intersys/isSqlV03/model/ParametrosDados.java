package br.com.intersys.isSqlV03.model;



import java.util.ArrayList;
import java.util.List;

public class ParametrosDados {


    private List<FiltrosGenericos> filtrosGenericosList;
    private String obsRelVazio="";

    private String separadoPor;
    private String nomeRelatorio;
    private String criteritosObservacoes;
    private String tituloRelatorio;
    private String tipoRelatorio;
    private String tabelaOrigem;

    private List<OrderFields> orderFields;
    private String orderBy;

    private List<FilterFields> filterFields;
    private String camposParaFiltros;
/*
    private List<DefinicoesDosCamposModelNovo> definicoesDosCamposModelList;
    List<CamposDaTabela> camposDaTabelaList = new ArrayList();
*/

    private List<CamposDaTabela> definicoesDosCamposModelList;
    private String userNameOrigem = "";
    private Integer page = 0;
    private Integer size = -1;
    private Integer qtdReg = 0;

    private int pageHeight = 595;
    private int pageWidth = 595;
    private int columnWidth = 555;
    private int tamPadrao = 555;
    private String orientation = "";

    private Long idRegistro;
    private Long idFilial;

    private String pastaTemp = "";

    private boolean fAcionarJoins;

    public List<FiltrosGenericos> getFiltrosGenericosList() {
        return filtrosGenericosList;
    }

    private String comandoSql;
    private String comandoParaRelatoriosEPlanilhaSql;
    private String bancoPadrao="MySql";

    public void setFiltrosGenericosList(List<FiltrosGenericos> filtrosGenericosList) {
        this.filtrosGenericosList = filtrosGenericosList;
    }

    public String getSeparadoPor() {
        return separadoPor;
    }

    public void setSeparadoPor(String separadoPor) {
        this.separadoPor = separadoPor;
    }

    public String getNomeRelatorio() {
        return nomeRelatorio;
    }

    public void setNomeRelatorio(String nomeRelatorio) {
        this.nomeRelatorio = nomeRelatorio;
    }

    public String getCriteritosObservacoes() {
        return criteritosObservacoes;
    }

    public void setCriteritosObservacoes(String criteritosObservacoes) {
        this.criteritosObservacoes = criteritosObservacoes;
    }

    public String getTituloRelatorio() {
        return tituloRelatorio;
    }

    public void setTituloRelatorio(String tituloRelatorio) {
        this.tituloRelatorio = tituloRelatorio;
    }

    public String getTipoRelatorio() {
        return tipoRelatorio;
    }

    public void setTipoRelatorio(String tipoRelatorio) {
        this.tipoRelatorio = tipoRelatorio;
    }

    public List<OrderFields> getOrderFields() {
        return orderFields;
    }

    public void setOrderFields(List<OrderFields> orderFields) {
        this.orderFields = orderFields;
    }

    public String getOrderBy() {
        return orderBy;
    }

    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }


    public String getCamposParaFiltros() {
        return camposParaFiltros;
    }

    public void setCamposParaFiltros(String camposParaFiltros) {
        this.camposParaFiltros = camposParaFiltros;
    }


    public List<CamposDaTabela> getDefinicoesDosCamposModelList() {
        return definicoesDosCamposModelList;
    }

    public void setDefinicoesDosCamposModelList(List<CamposDaTabela> definicoesDosCamposModelList) {
        this.definicoesDosCamposModelList = definicoesDosCamposModelList;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public String getComandoSql() {
        return comandoSql;
    }

    public void setComandoSql(String comandoSql) {
        this.comandoSql = comandoSql;
    }

    public boolean isfAcionarJoins() {
        return fAcionarJoins;
    }

    public void setfAcionarJoins(boolean fAcionarJoins) {
        this.fAcionarJoins = fAcionarJoins;
    }

    public String getComandoParaRelatoriosEPlanilhaSql() {
        return comandoParaRelatoriosEPlanilhaSql;
    }

    public void setComandoParaRelatoriosEPlanilhaSql(String comandoParaRelatoriosEPlanilhaSql) {
        this.comandoParaRelatoriosEPlanilhaSql = comandoParaRelatoriosEPlanilhaSql;
    }

    public String getTabelaOrigem() {
        return tabelaOrigem;
    }

    public void setTabelaOrigem(String tabelaOrigem) {
        this.tabelaOrigem = tabelaOrigem;
    }

    public int getPageHeight() {
        return pageHeight;
    }

    public void setPageHeight(int pageHeight) {
        this.pageHeight = pageHeight;
    }

    public int getPageWidth() {
        return pageWidth;
    }

    public void setPageWidth(int pageWidth) {
        this.pageWidth = pageWidth;
    }

    public int getColumnWidth() {
        return columnWidth;
    }

    public void setColumnWidth(int columnWidth) {
        this.columnWidth = columnWidth;
    }

    public int getTamPadrao() {
        return tamPadrao;
    }

    public void setTamPadrao(int tamPadrao) {
        this.tamPadrao = tamPadrao;
    }

    public String getOrientation() {
        return orientation;
    }

    public void setOrientation(String orientation) {
        this.orientation = orientation;
    }

    public String getObsRelVazio() {
        return obsRelVazio;
    }

    public void setObsRelVazio(String obsRelVazio) {
        this.obsRelVazio = obsRelVazio;
    }

    public String getUserNameOrigem() {
        return userNameOrigem;
    }

    public void setUserNameOrigem(String userNameOrigem) {
        this.userNameOrigem = userNameOrigem;
    }

    public Long getIdRegistro() {
        return idRegistro;
    }

    public void setIdRegistro(Long idRegistro) {
        this.idRegistro = idRegistro;
    }

    public Long getIdFilial() {
        return idFilial;
    }

    public void setIdFilial(Long idFilial) {
        this.idFilial = idFilial;
    }

    public String getBancoPadrao() {
        return bancoPadrao;
    }

    public void setBancoPadrao(String bancoPadrao) {
        this.bancoPadrao = bancoPadrao;
    }

    public String getPastaTemp() {
        return pastaTemp;
    }

    public void setPastaTemp(String pastaTemp) {
        this.pastaTemp = pastaTemp;
    }

    public Integer getQtdReg() {
        return qtdReg;
    }

    public void setQtdReg(Integer qtdReg) {
        this.qtdReg = qtdReg;
    }

    public List<FilterFields> getFilterFields() {
        return filterFields;
    }

    public void setFilterFields(List<FilterFields> filterFields) {
        this.filterFields = filterFields;
    }
}

