package br.com.intersys.isSqlV03.model;

public class FiltrosGenericos {

	private String nomeDoCampo;
	private String condicao ="=";
	private String valor;
	private int grupoDados = 1;
	private String tipoLigacao=" and ";

	public FiltrosGenericos() {

	}

	public FiltrosGenericos(String nomeDoCampo, String condicao, String valor, int grupoDados, String tipoLigacao) {
		this.nomeDoCampo = nomeDoCampo;
		this.condicao = condicao;
		this.valor = valor;
		this.grupoDados = grupoDados;
		this.tipoLigacao = tipoLigacao;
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


}