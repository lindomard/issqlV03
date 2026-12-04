package br.com.intersys.isSqlV03.outros;

import br.com.intersys.biblioteca.Biblioteca;
import br.com.intersys.isSqlV03.GerarSqlJpa;
import br.com.intersys.isSqlV03.model.*;
import br.com.intersys.isSqlV03.model.Cadrelpad.CadrelpadCabDTO;
import br.com.intersys.isSqlV03.model.Cadrelpad.CadrelpadCamposDTO;
import com.google.gson.Gson;
import jakarta.persistence.Column;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.codehaus.plexus.util.StringUtils;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.data.domain.Pageable;
import org.springframework.util.ClassUtils;

import java.lang.reflect.ParameterizedType;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class MetodosStaticos {


    public static final String campo_tipoString = "varchar2";
    public static final String concatIni = " ";
    public static final String concatFin = "  ";
    public static final String concatVirg = " ||  ";


    public static final String toUpperInicio = "upper(";
    public static final String toUpperFim = ") ";

    public static final String tipoDate = "class java.util.Date";
    public static final String tipoDouble = "java.lang.Double";
    public static final String tipoFloat = "class java.lang.Float";
    public static final String tipoLong = "class java.lang.Long";
    public static final String tipoBoolean = "class java.lang.Boolean";

    public static final String tipoLocalDate = "class java.time.LocalDate"; // novo
    public static final String tipoLocalDateTime = "class java.time.LocalDateTime"; // novo

    public static final String tipoBigDecimal = "class java.math.bigdecimal";

    public static String mPastaDefaultMysqlPlanilha = "D:/TEMP";
    public static final String campo_tipoLong = "integer";
    public static final String campo_tipoDouble = "number";
    public static final String campo_tipoDateTime = "datetime";
    public static final String campoRel_tipoDateTime = "datetime";
    public static final String campoRel_maskNenhuma = "";


    public static final String campoRel_AlinhaEsquerdo = "esquerdo";
    public static final String campoRel_AlinhaDireito = "direito";
    public static final String campoRel_AlinhaCentro = "centro";


    public static String CondicaoinicioIgual = "<<";
    public static String CondicaoinicioDiferente = "!<";
    public static String CondicaoFinalIgual = ">>";
    public static String CondicaoFinalDiferente = ">!";
    public static String CondicaoMaiorIgual = ">=";
    public static String CondicaoMenorIgual = "<=";


    public static String CondicaoMaior = ">";
    public static String CondicaoMenor = "<";


    public static String CondicaoContenha = "^^";
    public static String CondicaoNaoContenha = "!^";
    public static String CondicaoIgual = "=";
    public static String CondicaoDiferente = "<>";


    public static String pNomeNovo(String pNomeCampo, String pNomeNovo) {
        return (pNomeNovo == null || pNomeNovo.length() < 1 ? pNomeCampo : pNomeNovo);
    }

    public static DadosPlanilha CamposParaPlaninhaOutPut(List<CamposDaTabela> definicoesDosCamposModelNovoList,
                                                         List<FilterFields> filterFieldsList, String pNomeTabela, String pFrom, String mDatabase
    ) {

        int xTent = 0;
        while (true) {
            if (!Biblioteca.arquivoExiste(MetodosStaticos.mPastaDefaultMysqlPlanilha + pNomeTabela + (xTent > 0 ? xTent : "") + ".csv")) {
                pNomeTabela = pNomeTabela + (xTent > 0 ? xTent : "");
                break;
            }

        }

        String pComando = "Select ";
        String pCabecalho = "Select ";


        DadosPlanilha dadosPlanilha = new DadosPlanilha();

// inicio
        String mSigla = "";

        String mVirg = "";
        for (int i = 0; i < filterFieldsList.size(); i++) {


            String mNomeApelido = filterFieldsList.get(i).getFieldApelido();
            int mIndex2 = IntStream.range(0, definicoesDosCamposModelNovoList.size())
                    .filter(x -> definicoesDosCamposModelNovoList.get(x).getNomeCampoApelido().equals(mNomeApelido))
                    .findFirst()
                    .orElse(-1);
/*
            if ((definicoesDosCamposModelNovoList.get(i).isCalculado() == false
                    && definicoesDosCamposModelNovoList.get(i).getManyToOne() < 1)
                    || (definicoesDosCamposModelNovoList.get(i).getNivel()==1 && definicoesDosCamposModelNovoList.get(i).isOneToOne() )) {
*/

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
                            " DATE_FORMAT(" + definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo()
                            + ",'%d/%m/%Y  %H:%i:%s') as " +
                            pNomeNovo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome())
                    ;


                } else {
                    pComando += mVirg + "\n" + definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo()
                            + (definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome().length() > 0
                            ? " as " + definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome() : "");


                }

                pCabecalho += mVirg + "'" + pNomeNovo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome())
                        + "' as " + pNomeNovo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome());
                mVirg = ",";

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
        }

        mIndex2 = IntStream.range(0, filterFieldsList.size())
                .filter(x -> filterFieldsList.get(x).getFieldApelido().equals("separadoPor"))
                .findFirst()
                .orElse(-1);
        if (mIndex2 < 0) {


            pComando += mVirg + " '' as separado_por ";
            pCabecalho += mVirg + "'separado_por' as separado_por";
            mVirg = ",";
        }
        pComando += pFrom;


// termino        

        dadosPlanilha.setNomeArquivoSaida(pNomeTabela);

        pComando = pComando.replaceFirst(
                "from"
                , " INTO OUTFILE '" + pNomeTabela + ".csv'\n" +
                        "    CHARACTER SET LATIN1 " +
                        " FIELDS TERMINATED BY ';'\n" +
                        " ENCLOSED BY '\"'\n" +
                        " LINES TERMINATED BY '\n'\n"
                        + " xxxxx "

        ).replace("xxxxx", "from");
        pComando = pCabecalho + "\n union all \n" + pComando;
        dadosPlanilha.setComandoSql(pComando);
        return dadosPlanilha;

    }


    public static DadosPlanilha CamposParaRelatorio(List<CamposDaTabela> definicoesDosCamposModelNovoList,
                                                    List<FilterFields> filterFieldsList, String pNomeTabela, String pFrom, String mDatabase
    ) {

        String pComando = "Select ";


        DadosPlanilha dadosPlanilha = new DadosPlanilha();

// inicio
        String mSigla = "";

        String mVirg = "";
        for (int i = 0; i < filterFieldsList.size(); i++) {


            String mNomeApelido = filterFieldsList.get(i).getNomeCampoNovo();
            int mIndex2 = IntStream.range(0, definicoesDosCamposModelNovoList.size())
                    .filter(x -> definicoesDosCamposModelNovoList.get(x).getNovoNome() != null &&
                            definicoesDosCamposModelNovoList.get(x).getNovoNome().equals(mNomeApelido))
                    .findFirst()
                    .orElse(-1);

            if (mIndex2 > -1) {

                if (definicoesDosCamposModelNovoList.get(mIndex2).isCalculado() ||
                        definicoesDosCamposModelNovoList.get(mIndex2).isOneToMany()) {
                    continue;

                }

                if (mSigla.length() < 1) {

                    int mIndex = definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo().indexOf("_");
                    if (mIndex > -1) {
                        mSigla = definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo().substring(0, mIndex + 1);
                    }

                }
// inicio
                String mComplemento = "";
//                if (definicoesDosCamposModelNovoList.get(mIndex2).isOneToOne()) {
                if (definicoesDosCamposModelNovoList.get(mIndex2).getNomeTabelaReferencia() != null &&
                        definicoesDosCamposModelNovoList.get(mIndex2).getNomeTabelaReferencia().length() > 1) {
                    mComplemento = definicoesDosCamposModelNovoList.get(mIndex2).getNomeTabelaReferencia() + ".";
                }


// termino


                pComando += mVirg + (definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome().length() > 0
                        ? definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome() :
                        mComplemento + definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo())
                        + "\n";

/*
                pComando += mVirg + "\n" + mComplemento + definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo()
                        + (definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome().length() > 0
                        ? " as " + definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome() : "");


 */

                mVirg = ",";

            }


        }


        int mIndex2 = IntStream.range(0, filterFieldsList.size())
                .filter(x -> filterFieldsList.get(x).getFieldApelido().equals("eventos"))
                .findFirst()
                .orElse(-1);
        if (mIndex2 > -1) {
            mSigla = pNomeTabela + "." + mSigla;

            pComando += mVirg +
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
                    ") ";

            pComando += " as eventos";
            mVirg = ",";
        }

        mIndex2 = IntStream.range(0, filterFieldsList.size())
                .filter(x -> filterFieldsList.get(x).getFieldApelido().equals("separadoPor"))
                .findFirst()
                .orElse(-1);
/*        if (mIndex2 < 0) {


            pComando += mVirg + " separado_por ";
            mVirg = ",";
        }

 */

        pComando += ", separado_por ";

        pComando += pFrom;


// termino


        dadosPlanilha.setNomeArquivoSaida(pNomeTabela);
        dadosPlanilha.setComandoSql(pComando);
        return dadosPlanilha;

    }


    public static String fGerarEventosOracle(String mSigla) {


        String mRetorno = " 'incluido em ' \n" +
                " ||  CASE WHEN " + mSigla
                + "dathor_inc IS NULL THEN '' ELSE TO_CHAR(" +
                mSigla +
                "dathor_inc,'MM/DD/YYYY HH24:MI') END\n" +
                " || ' por ' || "
                + mSigla +
                "codusr_inc\n" +
                "\n" +
                " || ' Ultima Alteração  ' \n" +
                " ||  CASE WHEN "
                + mSigla +
                "dathor_ueve IS NULL THEN '' ELSE TO_CHAR(" +
                mSigla +
                "dathor_ueve,'MM/DD/YYYY HH24:MI') END\n" +
                " || ' por ' || "
                + mSigla +
                "codusr_ueve\n" +
                " ";

        mRetorno += " as eventos ";
        return mRetorno;
    }


    public static String fGerarEventosMySql(String mSigla) {

        String mRetorno =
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
                        ") ";

/*

        String mRetorno = " '524 incluido em ' \n" +
                " ||  CASE WHEN " + mSigla
                + "dathor_inc IS NULL THEN '' ELSE DATE_FORMAT(" +
                mSigla +
                "dathor_inc,'%d/%m/%Y  %H:%i:%s') END\n" +
                " || ' por ' || "
                + mSigla +
                "codusr_inc\n" +
                "\n" +
                " || ' Ultima Alteração  ' \n" +
                " ||  CASE WHEN "
                + mSigla +
                "dathor_ueve IS NULL THEN '' ELSE DATE_FORMAT(" +
                mSigla +
                "dathor_ueve,'%d/%m/%Y  %H:%i:%s') END\n" +
                " || ' por ' || "
                + mSigla +
                "codusr_ueve\n" +
                " ";
*/
        mRetorno += " as eventos ";
        return mRetorno;
    }


    public static DadosTipoDoCampo fAtributosCampos(String pDefinicao) {

        DadosTipoDoCampo dadosTipoDoCampo = new DadosTipoDoCampo();


        if (pDefinicao == null || pDefinicao.trim().length() < 0) {
            return dadosTipoDoCampo;
        }
        pDefinicao = Biblioteca.fDeixaApenas1Espaco(pDefinicao).toLowerCase();

        int mPos = pDefinicao.indexOf(" ");
        if (mPos > -1) {

            dadosTipoDoCampo.setmTipo(pDefinicao.substring(0, mPos));
            pDefinicao = pDefinicao.substring(mPos, pDefinicao.length());

            mPos = pDefinicao.indexOf("auto_increment");
            if (mPos > -1) {
                dadosTipoDoCampo.setpAutoIncrement(true);
                pDefinicao = pDefinicao.replace("auto_increment", "");
            }

            mPos = pDefinicao.indexOf("not null");
            if (mPos > -1) {
                dadosTipoDoCampo.setpNotNull(true);
                pDefinicao = pDefinicao.replace("not null", "");
            }
            pDefinicao = pDefinicao.replace("null", "");

            mPos = pDefinicao.indexOf("primary key");
            if (mPos > -1) {
                dadosTipoDoCampo.setpPrimaryKey(true);
                pDefinicao = pDefinicao.replace("primary key", "");
            }

            mPos = pDefinicao.indexOf("default");
            if (mPos > -1) {
                pDefinicao = pDefinicao.replace("default", "");
                dadosTipoDoCampo.setpDefault(pDefinicao.replace("\"", ""));

            }

        } else {
            dadosTipoDoCampo.setmTipo(pDefinicao);
        }

        if (dadosTipoDoCampo.getmTipo().trim().length() > 0) {
            mPos = dadosTipoDoCampo.getmTipo().indexOf("(");
            if (mPos > -1) {

                String mTemp = dadosTipoDoCampo.getmTipo().substring(mPos + 1, dadosTipoDoCampo.getmTipo().length()).replace(")", "");
                dadosTipoDoCampo.setmTipo(dadosTipoDoCampo.getmTipo().substring(0, mPos));

                mPos = mTemp.indexOf(",");
                if (mPos > -1) {
                    dadosTipoDoCampo.setpQtdDec(Biblioteca.fValint(mTemp.substring(mPos + 1, mTemp.length())));
                    mTemp = mTemp.substring(0, mPos);
                }
                dadosTipoDoCampo.setpTam(Biblioteca.fValint(mTemp));
            }
        }

        return dadosTipoDoCampo;
    }

    public static boolean fExisteNaListaDeObjeto(List<?> dadosDoObj, String pNomeDoCampo, String pValor) {

        try {
            List<?> result = dadosDoObj.stream()
                    .filter(it -> {
                        try {
                            Method method = null;
                            method = it.getClass().getMethod("get" + pNomeDoCampo, null);
                            Object valor = method.invoke(it, null);
                            return pValor.equals(valor.toString());
                        } catch (Exception ex) {
                            return false;

                        }
                    })
                    .collect(Collectors.toList());
            if (result == null || result.size() < 1) {
                return false;
            } else {
                return true;
            }
        } catch (Exception ex) {
            System.out.println("erro 2598 " + ex.getMessage());
            return false;
        }
    }


    public static String fTamanhoMaximoRetiraDireita(String pTexto, int pTam) {

        if (pTexto.length() > pTam) {
            return pTexto.substring(0, pTam + 1);
        } else {
            return pTexto;
        }

    }


    public static void adicionarRestricoesDePaginacao(Query query, Pageable pageable) {
        try {
            int paginaAtual = pageable.getPageNumber();
            int totalRegistrosPorPagina = pageable.getPageSize();
            int primeiroRegistroDaPagina = paginaAtual * totalRegistrosPorPagina;
            query.setFirstResult(primeiroRegistroDaPagina);
            query.setMaxResults(totalRegistrosPorPagina);
        } catch (Exception e) {
            System.out.println("erro ao adicionar restrições de paginacao 715");
        }
    }


    public static Long ContadorNovo(EntityManager entityManager, String comando) {
        try {
            Query query = entityManager
                    .createNativeQuery(comando);
            return Long.parseLong(query.getResultList().get(0).toString());
        } catch (Exception e) {
            System.out.println("comando ao adicionar contador de pagina 726 [" + comando + "]");
            return null;
        }
    }


    public static String fNomeVago(String pNomeArqSaida) {
        while (true) {
            if (Biblioteca.arquivoExiste(pNomeArqSaida)) {
                if (!Biblioteca.fDeletarArquivo(pNomeArqSaida)) {
                    pNomeArqSaida = Biblioteca.fRetornarNomeVago(pNomeArqSaida);
                }
            } else {
                break;
            }


        }
        return pNomeArqSaida;
    }


    public static DadosDoCampo fPegarDadosDoCampo(String pDefinition) {
        DadosDoCampo dadosDoCampo = new DadosDoCampo();


        try {
            if (pDefinition == null || pDefinition.length() < 1 || !pDefinition.trim().substring(0, 1).equals("{")) {
                dadosDoCampo.setTamanhoRelPixel(0);
                dadosDoCampo.setDefinicao(pDefinition);

            } else {
                Gson gson = new Gson();
                dadosDoCampo = gson.fromJson(pDefinition, DadosDoCampo.class);

            }
        } catch (Exception ex) {
            System.out.println("erro 544 " + ex.getMessage());
            dadosDoCampo.setTamanhoRelPixel(0);
            dadosDoCampo.setDefinicao(pDefinition);
        }

        return dadosDoCampo;
    }


    public static <T> String fValidarDataTruncate(T dadostabela, String pNomeCampo) {
        String mResposta = "";
        Method method = null;
        Object mValorDoCampo = null;
        try {
            method = dadostabela.getClass().getMethod(
                    "get" + Biblioteca.fPrimeiraDoGetterESetter(Biblioteca.fRetornaCommomCase(pNomeCampo)),
                    null);
            mValorDoCampo = method.invoke(dadostabela, null);
        } catch (Exception ex) {
            mValorDoCampo = "Não Capturado";
        }
//        Field[] fields = cadProjetosEntitiesLista.getClass().getDeclaredFields();
        Field[] fields = dadostabela.getClass().getDeclaredFields();
        Class<?> fieldType;
        for (Field field : fields) {
            Column col = field.getAnnotation(Column.class);
            if (col == null) {
                continue;
            } else if (col.name().equals(pNomeCampo)) {
                String mDefinicao = col.columnDefinition();

                DadosDoCampo dadosDoCampo = MetodosStaticos.fPegarDadosDoCampo(mDefinicao);

                int mTamanho = Biblioteca.fPegarInteiroEntreParenteses(dadosDoCampo.getDefinicao());
                fieldType = field.getType();
                mResposta = dadosDoCampo.getDescricao() + " Valor " + mValorDoCampo
                        + " tamanho " + mValorDoCampo.toString().length()
                        + (mTamanho > 0 ? " - Tamanho Maximo Permitido " + mTamanho : " Maior que o esperado")
                        + ". é invalido!"
                        + " tipo do campo " + fieldType.getTypeName();
                break;
            }
        }
        return mResposta;
    }

    public static <T> String fPegarNomeApelidoCampo(T pclasse, String pNomeCampo) {
        Field[] fields = pclasse.getClass().getDeclaredFields();
        for (Field field : fields) {
            Column col = field.getAnnotation(Column.class);
            if (col == null) {
                continue;
            } else if (col.name().equalsIgnoreCase(pNomeCampo)) {
                return field.getName();
            }

        }

        return "";
    }


    public static <T> String fPegarNomeDoCampo(T pclasse, String pApelidoCampo) {
        Field[] fields = pclasse.getClass().getDeclaredFields();
        for (Field field : fields) {
            Column col = field.getAnnotation(Column.class);
            if (col == null) {
                continue;
            } else if (field.getName().equalsIgnoreCase(pApelidoCampo)) {
                return col.name();
            }
        }

        return "";
    }


    public static String fConverteCampoToDate(String pValor, String pBanco) {
        return (pBanco.equals("oracle")) ? " to_date(" + pValor + ")" : "  cast(" + pValor + " as date )";

    }


    public static String PegarUltimoTexto(String fullPath) {
        if (fullPath == null || !fullPath.contains(".")) {
            return "O caminho deve conter ao menos um ponto de separação (ex: caminho.atributo).";
        }

        int ultimoPontoIndex = fullPath.lastIndexOf(".");

        // Tudo que vem antes do último ponto (ex: "nome01.nome02")
        String relationPath = fullPath.substring(0, ultimoPontoIndex);

        // Tudo que vem depois do último ponto (ex: "nome03")
        String lastAttribute = fullPath.substring(ultimoPontoIndex + 1);

        return lastAttribute;
    }

    public static boolean fCampoEString(String pTipoDoCampo) {

        return (!pTipoDoCampo.equals(MetodosStaticos.tipoDate)
                && !pTipoDoCampo.equals(MetodosStaticos.tipoDouble)
                && !pTipoDoCampo.equals(MetodosStaticos.tipoFloat)
                && !pTipoDoCampo.equals(MetodosStaticos.tipoLong)
                && !pTipoDoCampo.equals(MetodosStaticos.tipoBoolean));

    }

    public static boolean fCampoENumber(String pTipoDoCampo) {
        return ((pTipoDoCampo.equals(MetodosStaticos.tipoDouble)
                || pTipoDoCampo.equals(MetodosStaticos.tipoFloat)
                || pTipoDoCampo.equals(MetodosStaticos.tipoLong)
                || pTipoDoCampo.equals(MetodosStaticos.tipoBigDecimal)));

    }

    public static boolean fCampoEBoolean(String pTipoDoCampo) {
        return ((pTipoDoCampo.equals(MetodosStaticos.tipoBoolean)));

    }


    public static boolean fCampoEDate(String pTipoDoCampo) {
        return ((pTipoDoCampo.equals(MetodosStaticos.tipoDate)
                || pTipoDoCampo.equals(MetodosStaticos.tipoLocalDate)
                || pTipoDoCampo.equals(MetodosStaticos.tipoLocalDateTime)));

    }

    public static boolean fCampoEDateTime(String pTipoDoCampo) {
        return ((pTipoDoCampo.equals(MetodosStaticos.tipoDate)
                || pTipoDoCampo.equals(MetodosStaticos.tipoLocalDateTime)));

    }

    public static String fBuscarValorDoCampo(String pCampo, List<FiltrosGenericos> filtrosGenericosList) {

        for (int i = 0; i < filtrosGenericosList.size(); i++) {
            if (filtrosGenericosList.get(i).getNomeDoCampo().equals(pCampo)) {
                return filtrosGenericosList.get(i).getValor();
            }

        }

        return "";
    }

    public static String fBuscarValorDoCampo(String pCampo, List<FiltrosGenericos> filtrosGenericosList, String pValorDefault) {

        try {
            for (int i = 0; i < filtrosGenericosList.size(); i++) {
                if (filtrosGenericosList.get(i).getNomeDoCampo().equals(pCampo)) {
                    return filtrosGenericosList.get(i).getValor();
                }
            }
            return pValorDefault;

        } catch (Exception ex) {
            System.out.println("erro 573 " + ex.getMessage());
        }
        return pValorDefault;


    }


    public static ParametrosDados fGerarParametros(String pNomeCampo, String pValor) {

        List<FiltrosGenericos> filtrosGenericos = new ArrayList<>();
        FiltrosGenericos filtrosGenericos1 = new FiltrosGenericos();
        filtrosGenericos1.setCondicao("=");
        filtrosGenericos1.setNomeDoCampo(pNomeCampo);
        filtrosGenericos1.setValor(pValor);

        filtrosGenericos.add(filtrosGenericos1);

        ParametrosDados parametrosDadosGet = new ParametrosDados();
        parametrosDadosGet.setFiltrosGenericosList(filtrosGenericos);
        return parametrosDadosGet;

    }

    public static ParametrosDados fGerarParametrosParaGetlistById(String pNomeCampo, Long pId) {

        List<FiltrosGenericos> filtrosGenericos = new ArrayList<>();
        FiltrosGenericos filtrosGenericos1 = new FiltrosGenericos();
        filtrosGenericos1.setCondicao("=");
        filtrosGenericos1.setNomeDoCampo(pNomeCampo);
        filtrosGenericos1.setValor(pId.toString());

        filtrosGenericos.add(filtrosGenericos1);

        ParametrosDados parametrosDadosGet = new ParametrosDados();
        parametrosDadosGet.setFiltrosGenericosList(filtrosGenericos);
        return parametrosDadosGet;

    }


    public static String fTratarCodigoItem(int pFormato, String pCodItem) {
        if (pCodItem == null || pCodItem.isBlank() || pCodItem.length() < 1) {
            return pCodItem;
        }
        return pFormato == 1 ? pCodItem.replaceAll("^0+", "") : pCodItem;

    }


    public static ParametrosDados fSetarRelatorioLandscape(ParametrosDados parametrosDados) {
        parametrosDados.setPageWidth(842);
        parametrosDados.setPageHeight(842);
        parametrosDados.setColumnWidth(802);
        parametrosDados.setTamPadrao(802);
        parametrosDados.setOrientation(" orientation=\"Landscape\"");
        return parametrosDados;


    }


    private static boolean fExisteCabecalhoGrupo(ParametrosDados parametrosDados) {
        for (CamposDaTabela definicoesDosCamposModel : parametrosDados.getDefinicoesDosCamposModelList()) {

            if (definicoesDosCamposModel.getGrupoCab() > 0) {

                return true;

            }
        }
        return false;
    }


    public static DadosPlanilha CamposParaPlaninha(List<CamposDaTabela> definicoesDosCamposModelNovoList,
                                                   ParametrosDados parametrosDados, String pNomeTabela, String pFrom, String mDatabase
    ) {


        String pComando = "";
        String pCabecalho = "Select 0 as id ";

        boolean mExisteGrupo = fExisteCabecalhoGrupo(parametrosDados);
        String pCabecalhoGrupo = "";
        int mGrupoAnt = -1;


        String pSelectConcat = "";
        String mCompl = "";

        if (mExisteGrupo) {
            pCabecalhoGrupo = "Select 1 as id ";
        }

        DadosPlanilha dadosPlanilha = new DadosPlanilha();

// inicio
        String mSigla = "";

        String mVirg = ",";
        for (int i = 0; i < parametrosDados.getFilterFields().size(); i++) {


            String mNomeApelido = parametrosDados.getFilterFields().get(i).getFieldApelido();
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
                            " TO_CHAR(" +
                            (definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo().indexOf(".") > 0 ? "" : pNomeTabela + ".") +
                            definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo()
                            + ",'DD/MM/YYYY HH24:MI') as " +
                            pNomeNovo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome());

                } else if (definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("java.lang.Float")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("java.lang.Double")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("java.lang.double")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("java.lang.Decimal")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("java.lang.BigDecimal")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("java.lang.decimal")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("class java.math.BigDecimal")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("java.lang.bigDecimal")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("double")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("java.lang.float")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("java.lang.Long")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("java.lang.Integer")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("java.lang.Int")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("class java.lang.Float")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("class java.lang.float")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("class java.lang.Double")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("class java.lang.double")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("class java.lang.Long")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("class java.lang.Integer")
                        || definicoesDosCamposModelNovoList.get(mIndex2).getDataType().equals("class java.lang.int")

                ) {
                    pComando += mVirg + "\n" + (definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo().indexOf(".") > 0 ? "" :
                            " to_char(" + pNomeTabela + ".") +
                            definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo() + ") as "
                            + (definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome().length() > 0
                            ? definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome()
                            : definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo());


                } else {
//                    System.out.println("tipo do campo " + definicoesDosCamposModelNovoList.get(mIndex2).getDataType());
                    pComando += mVirg + "\n" + (definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo().indexOf(".") > 0 ? "" :
                            pNomeTabela + ".") +

                            " to_char( " +
                            definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo() + ") as "
                            + (definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome().length() > 0
                            ? definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome()
                            : definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo());


                }


                if (!StringUtils.isEmpty(parametrosDados.getFilterFields().get(i).getFieldDescricao())) {
                    pCabecalho += mVirg + "'" + parametrosDados.getFilterFields().get(i).getFieldDescricao();

                } else {
                    pCabecalho += mVirg + "'" + definicoesDosCamposModelNovoList.get(mIndex2).getDescricao();
                }

//                        pNomeNovo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome())

                pCabecalho += "' as " + pNomeNovo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome());
                if (mExisteGrupo) {
                    pCabecalhoGrupo += mVirg + "'" + definicoesDosCamposModelNovoList.get(i).getNomeGrupoCab()
                            + "' as " + pNomeNovo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome());


                }


                mVirg = ",";
                pSelectConcat += mCompl +
                        "REPLACE( NVL(" +
                        pNomeNovo(definicoesDosCamposModelNovoList.get(mIndex2).getNomeCampo(), definicoesDosCamposModelNovoList.get(mIndex2).getNovoNome())
                        + ",''),';','.')";


                mCompl = "||';'||";

            }


        }


        int mIndex2 = IntStream.range(0, parametrosDados.getFilterFields().size())
                .filter(x -> parametrosDados.getFilterFields().get(x).getFieldApelido().equals("eventos"))
                .findFirst()
                .orElse(-1);
        if (mIndex2 > -1) {

            mSigla = pNomeTabela + "." + mSigla;
            pComando += mVirg + MetodosStaticos.fGerarEventos(mSigla);
            pCabecalho += mVirg + "' ' as eventos";
            if (mExisteGrupo) {
                pCabecalhoGrupo += mVirg + "'eventos' as eventos";

            }
            mVirg = ",";
            pSelectConcat += mCompl + "eventos";
            mCompl = "||';'||";

        }

        mIndex2 = IntStream.range(0, parametrosDados.getFilterFields().size())
                .filter(x -> parametrosDados.getFilterFields().get(x).getFieldApelido().equals("separadopor"))
                .findFirst()
                .orElse(-1);
        if (mIndex2 > -1) {


            pComando += mVirg + " '' as separadopor ";
            pCabecalho += mVirg + "'separadopor' as separadopor";
            if (mExisteGrupo) {
                pCabecalho += mVirg + "' ' as separadopor";
            }
            mVirg = ",";
            pSelectConcat += mCompl + "eventos";
            mCompl = "||';'||";

        }
//        pComando = "select  " + pNomeTabela + "." + mSigla + "id as id " + pComando + pFrom;
        pComando = "select  rownum+1 as id " + pComando + pFrom;


// termino

        dadosPlanilha.setNomeArquivoSaida(pNomeTabela);

        if (mExisteGrupo) {
            pComando = pCabecalhoGrupo + " " + " from dual " + "\n union all \n" +
                    pCabecalho + " from dual " + "\n union all \n" + pComando;
        } else {
            pComando = pCabecalho + " from dual " + "\n union all \n" + pComando;
        }
        pComando = "Select id, " +
                pSelectConcat + " as linha from ("
                + pComando
                + ") t2";

        dadosPlanilha.setComandoSql(pComando);
        return dadosPlanilha;

    }

    public static String fGerarEventos(String mSigla) {
        String mRetorno = " 'incluido em ' \n" +
                " ||  CASE WHEN " + mSigla
                + "dathor_inc IS NULL THEN '' ELSE TO_CHAR(" +
                mSigla +
                "dathor_inc,'MM/DD/YYYY HH24:MI') END\n" +
                " || ' por ' || "
                + mSigla +
                "codusr_inc\n" +
                "\n" +
                " || ' Ultima Alteração  ' \n" +
                " ||  CASE WHEN "
                + mSigla +
                "dathor_ueve IS NULL THEN '' ELSE TO_CHAR(" +
                mSigla +
                "dathor_ueve,'MM/DD/YYYY HH24:MI') END\n" +
                " || ' por ' || "
                + mSigla +
                "codusr_ueve\n" +
                " ";

        mRetorno += " as eventos ";
        return mRetorno;
    }


    public static int fConverterPercentualEmPixel(int mPageHeight, double pPercentual) {
        if (pPercentual <= 0) {
            return 1;
        } else {
            Long mValor = (Math.round(pPercentual * (100 / mPageHeight)));
//            System.out.println("page heigth " + mPageHeight+" percentual "+ pPercentual +" valor saida "+mValor);
            return mValor.intValue();
        }
    }


    public static Double fConverterPixelEmPerc(int mPageHeight, long pPixel) {
        if (pPixel <= 0) {
            return 1.0;
        } else {
            return (mPageHeight / 100.0) * pPixel;
        }
    }


    public static ParametrosDados fAdicionarFiltrosGenericos(ParametrosDados parametrosDados, String pNomeCampo, String
            pCondicao, String pValor) {

        FiltrosGenericos filtrosGenericos = new FiltrosGenericos();
        filtrosGenericos.setCondicao(pCondicao);
        filtrosGenericos.setNomeDoCampo(pNomeCampo);
        filtrosGenericos.setValor(pValor);

        parametrosDados.getFiltrosGenericosList().add(filtrosGenericos);

        return parametrosDados;

    }


    public static Class<?> findChildClass(Class<?> rootClass, String fieldName) {
        try {
            Field field = getField(rootClass, fieldName); // busca recursivo
            Class<?> fieldType = field.getType();

            // 1. Se for Collection/List/Set -> pega o tipo genérico: List<Item> -> Item.class
            if (Collection.class.isAssignableFrom(fieldType)) {
                ParameterizedType pt = (ParameterizedType) field.getGenericType();
                return (Class<?>) pt.getActualTypeArguments()[0];
            }

            // 2. Se for @ManyToOne / @OneToOne -> retorna a própria classe
            return fieldType;

        } catch (Exception e) {
            throw new RuntimeException("Campo " + fieldName + " nao encontrado em " + rootClass.getSimpleName(), e);
        }


    }
    // Busca o field até na superclasse
    private static Field getField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        while (clazz!= null) {
            try {
                Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }
}

