package br.com.intersys.isSqlV03.model;

public class DadosparaFiltrosGenericos {

	private String nomeDoCampo;
	private String condicao ="=";
	private String valor;
	private int grupoDados = 1;
	private String tipoLigacao=" and ";
	private String tipodoCampo="";
	private boolean processado = false;
	private String sql="";
	private String nomeDoCampoOriginal;


	public DadosparaFiltrosGenericos(String nomeDoCampo, String condicao, String valor, int grupoDados, String tipoLigacao
			, String tipodoCampo, String sql, String nomeDoCampoOriginal) {
		this.nomeDoCampo = nomeDoCampo;
		this.condicao = condicao;
		this.valor = valor;
		this.grupoDados = grupoDados;
		this.tipoLigacao = tipoLigacao;
		this.tipodoCampo = tipodoCampo;
		this.nomeDoCampoOriginal = nomeDoCampoOriginal;
		this.sql = sql;

	}

	public String getNomeDoCampo() {
		return nomeDoCampo;
	}

	public void setNomeDoCampo(String nomeDoCampo) {
		this.nomeDoCampo = nomeDoCampo;
	}

	public String getCondicao() {
		return condicao;
	}

	public void setCondicao(String condicao) {
		this.condicao = condicao;
	}

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}

	public int getGrupoDados() {
		return grupoDados;
	}

	public void setGrupoDados(int grupoDados) {
		this.grupoDados = grupoDados;
	}

	public String getTipoLigacao() {
		return tipoLigacao;
	}

	public void setTipoLigacao(String tipoLigacao) {
		this.tipoLigacao = tipoLigacao;
	}

	public String getTipodoCampo() {
		return tipodoCampo;
	}

	public void setTipodoCampo(String tipodoCampo) {
		this.tipodoCampo = tipodoCampo;
	}

	public boolean isProcessado() {
		return processado;
	}

	public void setProcessado(boolean processado) {
		this.processado = processado;
	}

	public String getSql() {
		return sql;
	}

	public void setSql(String sql) {
		this.sql = sql;
	}

	public String getNomeDoCampoOriginal() {
		return nomeDoCampoOriginal;
	}

	public void setNomeDoCampoOriginal(String nomeDoCampoOriginal) {
		this.nomeDoCampoOriginal = nomeDoCampoOriginal;
	}



}