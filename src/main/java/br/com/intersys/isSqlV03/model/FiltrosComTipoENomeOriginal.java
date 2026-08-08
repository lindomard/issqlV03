package br.com.intersys.isSqlV03.model;

public class FiltrosComTipoENomeOriginal {

	private String nomeDoCampoApelido = "";
	private String nomeDoCampoOriginal = "";
	private String nomeDoCampoOriginalReferenced = "";


	private String condicao = "";
	private String condicaoOrigem = "";
	private String valor = "";
	private String tipoDados = "";
	private String nomeDoAlias = "";
	private String nomeTabela = "";
	private Boolean processado = false;
	private String tipoLigacao=" and ";

	public String getNomeDoCampoApelido() {
		return nomeDoCampoApelido;
	}

	public void setNomeDoCampoApelido(String nomeDoCampoApelido) {
		this.nomeDoCampoApelido = nomeDoCampoApelido;
	}

	public String getNomeDoCampoOriginal() {
		return nomeDoCampoOriginal;
	}

	public void setNomeDoCampoOriginal(String nomeDoCampoOriginal) {
		this.nomeDoCampoOriginal = nomeDoCampoOriginal;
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

	public String getTipoDados() {
		return tipoDados;
	}

	public void setTipoDados(String tipoDados) {
		this.tipoDados = tipoDados;
	}

	public String getNomeDoAlias() {
		return nomeDoAlias;
	}

	public void setNomeDoAlias(String nomeDoAlias) {
		this.nomeDoAlias = nomeDoAlias;
	}

	public String getNomeTabela() {
		return nomeTabela;
	}

	public void setNomeTabela(String nomeTabela) {
		this.nomeTabela = nomeTabela;
	}

	public String getCondicaoOrigem() {
		return condicaoOrigem;
	}

	public void setCondicaoOrigem(String condicaoOrigem) {
		this.condicaoOrigem = condicaoOrigem;
	}

	public Boolean getProcessado() {
		return processado;
	}

	public void setProcessado(Boolean processado) {
		this.processado = processado;
	}

	public String getTipoLigacao() {
		return tipoLigacao;
	}

	public void setTipoLigacao(String tipoLigacao) {
		this.tipoLigacao = tipoLigacao;
	}

	public String getNomeDoCampoOriginalReferenced() {
		return nomeDoCampoOriginalReferenced;
	}

	public void setNomeDoCampoOriginalReferenced(String nomeDoCampoOriginalReferenced) {
		this.nomeDoCampoOriginalReferenced = nomeDoCampoOriginalReferenced;
	}
}