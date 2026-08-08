package br.com.intersys.isSqlV03.outros;

import br.com.intersys.isSqlV03.model.CamposDaTabela;
import br.com.intersys.isSqlV03.model.DadosPlanilha;
import br.com.intersys.isSqlV03.model.FilterFields;

import java.util.List;
import java.util.stream.IntStream;

public class DadosParaPlanilhaMySql {


    public static DadosPlanilha CamposParaPlaninhaMySql(List<CamposDaTabela> definicoesDosCamposModelNovoList,
                                                        List<FilterFields> filterFieldsList, String pNomeTabela,
                                                        String pFrom, String mDatabase
    ) {


        String pComando = "";
        String pCabecalho = "Select 0 as id ";

        String pSelectConcat = "Concat(";
        String mCompl = "";


        DadosPlanilha dadosPlanilha = new DadosPlanilha();

// inicio
        String mSigla = "";

        String mVirg = ",";
        for (int i = 0; i < filterFieldsList.size(); i++) {


            String mNomeApelido = filterFieldsList.get(i).getFieldApelido();
            int mIndex2 = IntStream.range(0, definicoesDosCamposModelNovoList.size())
                    .filter(x -> definicoesDosCamposModelNovoList.get(x).getNomeCampoApelido().equals(mNomeApelido))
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
                            " DATE_FORMAT(" +
                            fNomeDoCampo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome())
                            + ",'%d/%m/%Y  %H:%i:%s') as " +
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
                        "IfNULL(" +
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
            pComando += mVirg + "CONVERT( " +
                    " CONCAT (\n" +
                    "'incluido em ' \n" +
                    ", CASE WHEN " + mSigla
                    + "dathor_inc IS NULL THEN '' ELSE DATE_FORMAT(" +
                    mSigla +
                    "dathor_inc,'%d/%m/%Y  %H:%i:%s') END\n" +
                    ",' por ', "
                    + mSigla +
                    "codusr_inc\n" +
                    "\n" +
                    ",' Ultima Alteração  ' \n" +
                    ", CASE WHEN "
                    + mSigla +
                    "dathor_ueve IS NULL THEN '' ELSE DATE_FORMAT(" +
                    mSigla +
                    "dathor_ueve,'%d/%m/%Y  %H:%i:%s') END\n" +
                    ",' por ', "
                    + mSigla +
                    "codusr_ueve\n" +
                    ") "
                    + "  USING UTF8) ";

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
