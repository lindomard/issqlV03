package br.com.intersys.isSqlV03;

import br.com.intersys.isSqlV03.model.CamposJoin;
import br.com.intersys.isSqlV03.model.FiltrosGenericosComTipoDoCampo;
import br.com.intersys.isSqlV03.outros.MetodosStaticos;
import jakarta.persistence.*;

import javax.xml.catalog.Catalog;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class GerarSqlJpa {


    public String bancoDadosPadrao = "MySql";

    /**
     * Gera um comando SQL nativo com filtros EXISTS encadeados dinamicamente para N níveis.
     * * @param rootClass            Classe raiz (ex: CadpessoasDaCidade.class)
     *
     * @return String SQL formatada com EXISTS aninhados
     */


    private String fFormatarFiltros(String pCondicao, String pValor) {

        if (pCondicao.equals(MetodosStaticos.CondicaoContenha)) {
            pValor = pValor.replace("'", "");
            return " LIKE '%" + pValor + "%'";
        } else if (pCondicao.equals(MetodosStaticos.CondicaoNaoContenha)) {
            pValor = pValor.replace("'", "");

            return " not LIKE '%" + pValor + "%'";
        } else if (pCondicao.equals(MetodosStaticos.CondicaoinicioIgual)) {
            pValor = pValor.replace("'", "");

            return " LIKE '%" + pValor + "'";
        } else if (pCondicao.equals(MetodosStaticos.CondicaoFinalIgual)) {
            pValor = pValor.replace("'", "");
            return " LIKE '" + pValor + "%'";
        } else if (pCondicao.equals(MetodosStaticos.CondicaoinicioDiferente)) {
            pValor = pValor.replace("'", "");

            return " not LIKE '%" + pValor + "'";
        } else if (pCondicao.equals(MetodosStaticos.CondicaoFinalDiferente)) {
            pValor = pValor.replace("'", "");

            return " not LIKE '" + pValor + "%'";
        } else if (pCondicao.equals(MetodosStaticos.CondicaoMaiorIgual)) {
            return " >= " + pValor;
        } else if (pCondicao.equals(MetodosStaticos.CondicaoMaior)) {
            return " > " + pValor;
        } else if (pCondicao.equals(MetodosStaticos.CondicaoMenorIgual)) {
            return " <= " + pValor;
        } else if (pCondicao.equals(MetodosStaticos.CondicaoMenor)) {
            return " < " + pValor;
        } else if (pCondicao.equals(MetodosStaticos.CondicaoDiferente)) {
            return " <> " + pValor;
        } else {
            return " = " + pValor;
        }


    }

    private String fConverterCampoDate(String pCampo) {

        return bancoDadosPadrao.equals("MySql") ? " CAST(" + pCampo + " as DATE) " : "TO_DATE(" + pCampo + ")";

    }

    private String fAdicionarFiltros(String pNomeDoCampo, FiltrosGenericosComTipoDoCampo filtrosGenericos, List<FiltrosGenericosComTipoDoCampo> filtrosGenericosComTipoDoCampoList) {
        String mCond = "";
        String mIn = "";
        String mVirg = "";
        for (FiltrosGenericosComTipoDoCampo filtrosGenericosComTipoDoCampo : filtrosGenericosComTipoDoCampoList) {
            if (filtrosGenericosComTipoDoCampo.isProcessado()) {
                continue;
            }
            if (filtrosGenericos.getGrupoDados() == filtrosGenericosComTipoDoCampo.getGrupoDados() &&
                    filtrosGenericos.getNomeDoCampo().equals(filtrosGenericosComTipoDoCampo.getNomeDoCampo()) &&
                    filtrosGenericos.getTipoLigacao().equals(filtrosGenericosComTipoDoCampo.getTipoLigacao()) &&
                    filtrosGenericos.getCondicao().equals(filtrosGenericosComTipoDoCampo.getCondicao())) {

                if (MetodosStaticos.fCampoEBoolean(filtrosGenericosComTipoDoCampo.getTipoDoCampo())
                        || MetodosStaticos.fCampoENumber(filtrosGenericosComTipoDoCampo.getTipoDoCampo())) {
                    mCond += " " + filtrosGenericosComTipoDoCampo.getTipoLigacao() + " " + pNomeDoCampo + " " + fFormatarFiltros(filtrosGenericosComTipoDoCampo.getCondicao(), filtrosGenericosComTipoDoCampo.getValor());
                    mIn += mVirg + filtrosGenericosComTipoDoCampo.getValor();
                } else if (filtrosGenericosComTipoDoCampo.getValor().length() < 11 &&
                        MetodosStaticos.fCampoEDate(filtrosGenericosComTipoDoCampo.getTipoDoCampo())) {
                    mCond += " " + filtrosGenericosComTipoDoCampo.getTipoLigacao() + " " +
                            fConverterCampoDate(pNomeDoCampo) + " " + fFormatarFiltros(filtrosGenericosComTipoDoCampo.getCondicao(), "'" + filtrosGenericosComTipoDoCampo.getValor().toUpperCase() + "'");
                    mIn += mVirg + "'" + filtrosGenericosComTipoDoCampo.getValor().toUpperCase() + "'";

                } else if (MetodosStaticos.fCampoEString(filtrosGenericosComTipoDoCampo.getTipoDoCampo())) {
                    mCond += " " + filtrosGenericosComTipoDoCampo.getTipoLigacao() + " " + pNomeDoCampo + " " + fFormatarFiltros(filtrosGenericosComTipoDoCampo.getCondicao(), "'" + filtrosGenericosComTipoDoCampo.getValor().toUpperCase() + "'");
                    mIn += mVirg + "'" + filtrosGenericosComTipoDoCampo.getValor().toUpperCase() + "'";

                } else {
                    mCond += " " + filtrosGenericosComTipoDoCampo.getTipoLigacao() + " " + pNomeDoCampo + " " + fFormatarFiltros(filtrosGenericosComTipoDoCampo.getCondicao(), "'" + filtrosGenericosComTipoDoCampo.getValor() + "'");
                    mIn += mVirg + "'" + filtrosGenericosComTipoDoCampo.getValor() + "'";

                }
                filtrosGenericosComTipoDoCampo.setProcessado(true);
                mVirg = ",";


            }
        }
        return (filtrosGenericosComTipoDoCampoList.size() > 9 ? pNomeDoCampo + " " + (filtrosGenericos.getCondicao().equals(MetodosStaticos.CondicaoIgual) ? "" : " not ") + " in (" + mIn + ")" : mCond);
    }


    // inicio novas rotinas


    private String fPegarFiltrosJoins(List<CamposJoin> camposJoinList, String pTabela) {

//        pTabela += "_ref";
        for (int i = camposJoinList.size() - 1; i >= 0; i--) {
            if (fPegarSomenteNomeTabela(camposJoinList.get(i).getTabelaFilho()).toLowerCase().equals(pTabela.toLowerCase())) {
                int mNivel = camposJoinList.get(i).getNivel();
                String mComando = "";
//                if (mNivel > 0) {
                {
                    mComando += " and exists (SELECT  \n" +
                            camposJoinList.get(i - mNivel).getSql().replace("LEFT JOIN ", " 1 FROM ")
                                    .replace(" ON ", "  [pJoins] WHERE ")
                            + " [pSql] [pSqlOutros]  )";


                    String mJoins = "";
                    for (int x = (i - mNivel) + 1; x <= i; x++) {
                        mJoins += camposJoinList.get(x).getSql() + " ";
                    }
                    mComando = mComando.replace("[pJoins]", mJoins);
                }

                return mComando.length() > 1 ? mComando : "[pSql]";
            }

        }
        return "[pSql]";
    }

// inicio

    private String fPegarFiltrosSoJoins(List<CamposJoin> camposJoinList, String pTabela) {

//        pTabela += "_ref";
        for (int i = 0; i < camposJoinList.size(); i++) {
            String mNomeTabela = fPegarSomenteNomeTabela(camposJoinList.get(i).getTabelaFilho().toLowerCase());


            if (mNomeTabela.equals(pTabela.toLowerCase())) {
                return camposJoinList.get(i).getSql();
            }

        }
        return "";
    }


// termino


    private void fMostrar(CamposJoin camposJoin) {


        System.out.println(" tabela pai [" + camposJoin.getTabelaPai()
                + "] tabela filho [" + camposJoin.getTabelaFilho()
                + "] campo pai [" + camposJoin.getCampoPai()
                + "] campo filho [" + camposJoin.getCampoFilho()
                + "] sql [" + camposJoin.getSql() + "]");


    }


    public String buildComfiltrosNovo(Class<?> rootClass, List<CamposJoin> camposJoinList, List<FiltrosGenericosComTipoDoCampo> filtrosGenericosList) {

        StringBuilder sql = new StringBuilder();

        try {
            for (FiltrosGenericosComTipoDoCampo filtrosGenericosComTipoDoCampo : filtrosGenericosList) {


                String mOutrosComandos = fAdicionarFiltros(
                        filtrosGenericosComTipoDoCampo.getNomeDoCampoBd(),
                        filtrosGenericosComTipoDoCampo, filtrosGenericosList);
                System.out.println("filtros testes " + mOutrosComandos);
                String mJoins = "";
                if (mOutrosComandos.length() > 0) {
                    List<String> lista = Arrays.asList(filtrosGenericosComTipoDoCampo.getNomeDoCampo().split("\\."));
                    mJoins += fPegarFiltrosJoins(camposJoinList, lista.get(0)).replace("[pSql]", (lista.size() <= 2 ? mOutrosComandos : ""));
                    String mItensInternos = "";
                    for (int i = 0; i < lista.size()-2; i++) {

                        String mItens = fPegarFiltrosJoinsOutrosNivels(fClasseFilho(rootClass,lista,i), lista.get(i),lista.get(i+1).toLowerCase() );

                        if (mItens.length()>0) {
                            /*
                            if (mItensInternos.length()>0) {
                                mItensInternos = mItensInternos.replace("[pJoinsInterno]",mItens);
                            }

                            mItens = mItens.replace("[pJoinsInterno]","");

                             */
                            mItensInternos += mItens+" ";
                        }
                    }

                    mJoins =   mJoins.replace("[pSqlOutros]", mItensInternos).replace("[pSql]", mOutrosComandos);
//                mItensInternos +  mOutrosComandos;
//                    mJoins =  mJoins.replace("[pJoinsInterno]", mItensInternos.replace("[pSql]", mOutrosComandos));

                } else {
                    mJoins = mOutrosComandos;
                }

                sql.append(mJoins);
            }
            return sql.toString();
        } catch (Exception e) {
            System.out.println("erro " + e.getMessage());
            throw new RuntimeException("Erro ao processar as entidades para gerar a query nativa", e);
        }

    }

    private String fPegarSomenteNomeTabela(String pNomeTabela) {
        int mIndex = pNomeTabela.indexOf(" ");
        pNomeTabela = mIndex > -1 ? pNomeTabela.substring(mIndex + 1, pNomeTabela.length()) : pNomeTabela;
        mIndex = pNomeTabela.indexOf(".");
        pNomeTabela = mIndex > -1 ? pNomeTabela.substring(mIndex + 1, pNomeTabela.length()) : pNomeTabela;
        return pNomeTabela.toLowerCase();
    }
    // iniicio


    private String fPegarFiltrosJoinsOutrosNivels(Class<?> rootClass,  String pTabela, String pTabelaFilho) {


        SqlJoinBuilderApp sqlJoinBuilderApp = new SqlJoinBuilderApp();
        String mComando3 = sqlJoinBuilderApp.buildSelectWithAllJoins(pTabela,rootClass);
        System.out.println("comando 251 " + mComando3);
        List<CamposJoin> camposJoinList = sqlJoinBuilderApp.camposJoinsList;




//        pTabela += "_ref";
        for (int i = camposJoinList.size() - 1; i >= 0; i--) {
            if (fPegarSomenteNomeTabela(camposJoinList.get(i).getTabelaFilho()).toLowerCase().equals(pTabelaFilho.toLowerCase())) {
                int mNivel = camposJoinList.get(i).getNivel();
                String mComando = "";
//                if (mNivel > 0) {
                {
                    mComando += " and exists (SELECT  \n" +
                            camposJoinList.get(i - mNivel).getSql().replace("LEFT JOIN ", " 1 FROM ")
                                    .replace(" ON ", "  [pJoins] WHERE ")
                            + " [pSql] )";


                    String mJoins = "";
                    for (int x = (i - mNivel) + 1; x <= i; x++) {
                        mJoins += camposJoinList.get(x).getSql() + " ";
                    }
                    mComando = mComando.replace("[pJoins]", mJoins);
                }

                return mComando.length() > 1 ? mComando : "[pSql]";
            }

        }
        return "[pSql]";
    }


// inicio



    public Class<?> fClasseFilho(Class<?> rootClass, List<String> lista, int pItem) {

        Class<?> rootTempo = rootClass;

        try {
            for (int i = 0; i <= pItem; i++) {
                String mNomeClasse = getNomeClasseFilha(rootTempo, lista.get(i));
                rootTempo = Class.forName(mNomeClasse);

            }
        } catch (Exception ex) {
            System.out.println("ex " + ex.getMessage());
        }
        return rootTempo;
    }




    public static String getNomeClasseFilha(Class<?> rootClass, String pNomeProcura) {
        List<Class<?>> classes = new ArrayList<>();
        for (Field field : rootClass.getDeclaredFields()) {
            if (field.isAnnotationPresent(OneToMany.class) ||
                    field.isAnnotationPresent(ManyToOne.class) ||
                    field.isAnnotationPresent(OneToOne.class) ||
                    field.isAnnotationPresent(ManyToMany.class)) {

                Class<?> clazz = field.getType();
                if (Collection.class.isAssignableFrom(clazz)) {
                    clazz = (Class<?>) ((ParameterizedType) field.getGenericType()).getActualTypeArguments()[0];
                }
                if (field.getName().toLowerCase().equals(pNomeProcura.toLowerCase())) {
                    return clazz.getName();
                }
            }
        }
        return "";
    }


}

