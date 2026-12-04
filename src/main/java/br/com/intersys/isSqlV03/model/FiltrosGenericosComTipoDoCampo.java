package br.com.intersys.isSqlV03.model;

public class FiltrosGenericosComTipoDoCampo {

	private String nomeDoCampo;
	private String nomeDoCampoBd;
	private String condicao ="=";
	private String valor;
	private int grupoDados = 1;
	private String tipoLigacao=" and ";
	private String tipoDoCampo="";
	private boolean processado = false;

	public FiltrosGenericosComTipoDoCampo() {

	}

	public FiltrosGenericosComTipoDoCampo(String nomeDoCampo, String condicao, String valor, int grupoDados, String tipoLigacao, String tipoDoCampo,String nomeDoCampoBd) {
		this.nomeDoCampo = nomeDoCampo;
		this.condicao = condicao;
		this.valor = valor;
		this.grupoDados = grupoDados;
		this.tipoLigacao = tipoLigacao;
		this.tipoDoCampo = tipoDoCampo;
		this.nomeDoCampoBd = nomeDoCampoBd;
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

	public String getTipoDoCampo() {
		return tipoDoCampo;
	}

	public void setTipoDoCampo(String tipoDoCampo) {
		this.tipoDoCampo = tipoDoCampo;
	}

	public boolean isProcessado() {
		return processado;
	}

	public void setProcessado(boolean processado) {
		this.processado = processado;
	}

	public String getNomeDoCampoBd() {
		return nomeDoCampoBd;
	}

	public void setNomeDoCampoBd(String nomeDoCampoBd) {
		this.nomeDoCampoBd = nomeDoCampoBd;
	}
}