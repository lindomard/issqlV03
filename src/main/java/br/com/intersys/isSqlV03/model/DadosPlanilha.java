package br.com.intersys.isSqlV03.model;

public class DadosPlanilha {

    private String comandoSql;
    private String nomeArquivoSaida;


    public String getComandoSql() {
        return comandoSql;
    }

    public void setComandoSql(String comandoSql) {
        this.comandoSql = comandoSql;
    }

    public String getNomeArquivoSaida() {
        return nomeArquivoSaida;
    }

    public void setNomeArquivoSaida(String nomeArquivoSaida) {
        this.nomeArquivoSaida = nomeArquivoSaida;
    }
}
