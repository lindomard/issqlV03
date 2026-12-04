package br.com.intersys.isSqlV03.outros;

import br.com.intersys.isSqlV03.model.CamposDaTabela;
import br.com.intersys.isSqlV03.model.DadosPlanilha;
import br.com.intersys.isSqlV03.model.FilterFields;

import java.util.List;
import java.util.stream.IntStream;

public class DadosParaPlanilhaOracle {


    public static DadosPlanilha CamposParaPlaninhaOracle(List<CamposDaTabela> definicoesDosCamposModelNovoList,
                                                        List<FilterFields> filterFieldsList, String pNomeTabela,
                                                        String pFrom, String mDatabase
    ) {


        String pComando = "";
        String pCabecalho = "Select 0 as id ";

        String mCompl = "";

        String pSelectConcat = "";

        DadosPlanilha dadosPlanilha = new DadosPlanilha();

// inicio
        String mSigla = "";

        String mVirg = ",";
        for (int i = 0; i < filterFieldsList.size(); i++) {


            String mNomeApelido = filterFieldsList.get(i).getFieldApelido();
            String mNomeTabela = filterFieldsList.get(i).getTabela();

            int mIndex2 = IntStream.range(0, definicoesDosCamposModelNovoList.size())
                    .filter(x -> definicoesDosCamposModelNovoList.get(x).getNomeCampoApelido().equals(mNomeApelido)
                    &&   definicoesDosCamposModelNovoList.get(x).getNomeTabelaAlias().equals(mNomeTabela))
                    .findFirst()
                    .orElse(-1);

            if (mIndex2 > -1) {

                if (mSigla.length() < 1) {

                    int mIndex = definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo().indexOf("_");
                    if (mIndex > -1) {
                        mSigla = definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo().substring(0, mIndex + 1);
                    }

                }
                if (definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("java.util.Date")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("class java.util.Date")) {
                    pComando += mVirg + "\n" +
                            " to_char(" +
                            fNomeDoCampo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome())
                            + ",'MM/DD/YYYY HH24:MI') as " +
                            fNomeDoCampo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome())

                    ;


                } else {
                    pComando += mVirg + "\n" +
                            fNomeDoCampo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome());

                }


                pCabecalho += mVirg + "'" + MetodosStaticos.pNomeNovo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome())
                        + "' as " + MetodosStaticos.pNomeNovo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome());
                mVirg = ",";
                pSelectConcat += mCompl +
                        "NVL(" +
                        MetodosStaticos.pNomeNovo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome())
                        + ",'')";


                mCompl = ",';',";

            }


        }


        int mIndex2 = IntStream.range(0, filterFieldsList.size())
                .filter(x -> filterFieldsList.get(x).getFieldApelido().equals("eventos"))
                .findFirst()
                .orElse(-1);
        if (mIndex2 > -1) {

            mSigla = pNomeTabela + "." + mSigla;
            pComando += mVirg + MetodosStaticos.fGerarEventosOracle(mSigla);

            pComando += " as eventos";
            pCabecalho += mVirg + "'eventos' as eventos";
            mVirg = ",";
            pSelectConcat += mCompl + "eventos";
            mCompl = ",';',";

        }

        mIndex2 = IntStream.range(0, filterFieldsList.size())
                .filter(x -> filterFieldsList.get(x).getFieldApelido().equals("separadoPor"))
                .findFirst()
                .orElse(-1);
        if (mIndex2 < 0) {


            pComando += mVirg + " '' as separado_por ";
            pCabecalho += mVirg + "'separado_por' as separado_por";
            mVirg = ",";
            pSelectConcat += mCompl + "eventos";
            mCompl = ",';',";

        }
        pComando = "select " + pNomeTabela + "." + mSigla + "id as id " + pComando + pFrom;


// termino

        dadosPlanilha.setNomeArquivoSaida(pNomeTabela);

        pComando = pCabecalho + "\n union all \n" + pComando;
//        pComando = "Select id, " +

        pComando = "Select  " +
                pSelectConcat + ") as linha from ("
                + pComando
                + ") t2";

        dadosPlanilha.setComandoSql(pComando);
        return dadosPlanilha;

    }


    private static String fNomeDoCampo(String pNomeCampo, String pNomeCampoNovo) {
        return (pNomeCampoNovo == null || pNomeCampoNovo.length() < 1) ? pNomeCampo : pNomeCampoNovo;
    }



}
