package br.com.intersys.isSqlV03.model;

public class ParametrosModel {

    private Class<?> classeEntra;
    private String nomeTabela = "";
    private String nomeTabelaReferencia = "";
    private String nomeTabFilho= "";
    private String[] chaveIdReferencia;
    private String[] nomeChaveId;
    private boolean manyToMany=false;
    private boolean manyToOne=false;
    private boolean oneToMany=false;
    private boolean oneToOne=false;
    private boolean eFormula=false;
    private String[] chave0;
    private String[] chave1;

    public Class<?> getClasseEntra() {
        return classeEntra;
    }

    public void setClasseEntra(Class<?> classeEntra) {
        this.classeEntra = classeEntra;
    }

    public String getNomeTabela() {
        return nomeTabela;
    }

    public void setNomeTabela(String nomeTabela) {
        this.nomeTabela = nomeTabela;
    }

    public String getNomeTabFilho() {
        return nomeTabFilho;
    }

    public void setNomeTabFilho(String nomeTabFilho) {
        this.nomeTabFilho = nomeTabFilho;
    }

    public String[] getChaveIdReferencia() {
        return chaveIdReferencia;
    }

    public void setChaveIdReferencia(String[] chaveIdReferencia) {
        this.chaveIdReferencia = chaveIdReferencia;
    }



    public String getNomeTabelaReferencia() {
        return nomeTabelaReferencia;
    }

    public void setNomeTabelaReferencia(String nomeTabelaReferencia) {
        this.nomeTabelaReferencia = nomeTabelaReferencia;
    }

    public boolean isManyToMany() {
        return manyToMany;
    }

    public void setManyToMany(boolean manyToMany) {
        this.manyToMany = manyToMany;
    }

    public boolean isOneToMany() {
        return oneToMany;
    }

    public void setOneToMany(boolean oneToMany) {
        this.oneToMany = oneToMany;
    }

    public boolean isOneToOne() {
        return oneToOne;
    }

    public void setOneToOne(boolean oneToOne) {
        this.oneToOne = oneToOne;
    }

    public String[] getChave0() {
        return chave0;
    }

    public void setChave0(String[] chave0) {
        this.chave0 = chave0;
    }

    public String[] getChave1() {
        return chave1;
    }

    public void setChave1(String[] chave1) {
        this.chave1 = chave1;


    }

    public String[] getNomeChaveId() {
        return nomeChaveId;
    }

    public void setNomeChaveId(String[] nomeChaveId) {
        this.nomeChaveId = nomeChaveId;
    }

    public boolean iseFormula() {
        return eFormula;
    }

    public void seteFormula(boolean eFormula) {
        this.eFormula = eFormula;
    }

    public boolean isManyToOne() {
        return manyToOne;
    }

    public void setManyToOne(boolean manyToOne) {
        this.manyToOne = manyToOne;
    }
}


