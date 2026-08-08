package br.com.intersys.isSqlV03;

import br.com.intersys.isSqlV03.model.FiltrosGenericosComTipoDoCampo;
import br.com.intersys.isSqlV03.outros.MetodosStaticos;
import jakarta.persistence.*;

import javax.xml.catalog.Catalog;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.List;

public class GerarSqlJpa {


    public String bancoDadosPadrao = "MySql";

    /**
     * Gera um comando SQL nativo com filtros EXISTS encadeados dinamicamente para N níveis.
     * * @param rootClass            Classe raiz (ex: CadpessoasDaCidade.class)
     *
     * @param relationPath        Caminho do relacionamento separado por ponto (ex: "cadcidade.cadcidades")
     * @param filterAttributeName Atributo a ser filtrado na entidade final (ex: "ufNome")
     * @param filterValue         Valor do filtro (ex: "Goiás")
     * @return String SQL formatada com EXISTS aninhados
     */
    public String build(Class<?> rootClass, String relationPath, String filterAttributeName, String filterValue) {
        try {
            String[] pathSteps = relationPath.split("\\.");
            StringBuilder sql = new StringBuilder();

            String rootTable = getTableName(rootClass);
            String rootPk = getPkColumnName(rootClass);
/*
            sql.append("SELECT \n");
            sql.append("    root.* \n");
            sql.append("FROM ").append(rootTable).append(" root \n");
            sql.append("WHERE ");
*/
            Class<?> currentClass = rootClass;
            String currentAlias = "root";

            List<String> closeExistsTags = new ArrayList<>();

            for (int i = 0; i < pathSteps.length; i++) {
                String step = pathSteps[i];
                Field field = currentClass.getDeclaredField(step);
                Class<?> nextClass = getTargetClass(field);

                String nextTable = getTableName(nextClass);
                String nextAlias = "t" + (i + 1);

                String currentJoinCol;
                String nextJoinCol;

                // Descobre a relação das chaves dependendo de quem é o dono físico da FK (@JoinColumn)
                if (field.isAnnotationPresent(JoinColumn.class)) {
                    // Lado dono da relação (ex: CADESTADO -> CADCIDADE via UF_ID_LOC)
                    currentJoinCol = field.getAnnotation(JoinColumn.class).name();
                    nextJoinCol = field.getAnnotation(JoinColumn.class).referencedColumnName();
                    if (nextJoinCol.isEmpty()) {
                        nextJoinCol = getPkColumnName(nextClass);
                    }

                    // Inversão lógica na igualdade para o WHERE do EXISTS: nextTable.FK = currentTable.PK
/*
                    String temp = currentJoinCol;
                    currentJoinCol = nextJoinCol;
                    nextJoinCol = temp;

 */
                } else if (field.isAnnotationPresent(OneToOne.class) && !field.getAnnotation(OneToOne.class).mappedBy().isEmpty()) {
                    // Lado reverso (mappedBy) (ex: CADPESSOAS -> CADCIDADE mapeado por "cadpessoas")
                    String mappedByVal = field.getAnnotation(OneToOne.class).mappedBy();
                    Field mappedField = nextClass.getDeclaredField(mappedByVal);

                    if (mappedField.isAnnotationPresent(JoinColumn.class)) {
                        JoinColumn jc = mappedField.getAnnotation(JoinColumn.class);
                        nextJoinCol = jc.name(); // Chave estrangeira física na tabela filha (ex: CID_ID_LOC)
                        currentJoinCol = jc.referencedColumnName().isEmpty() ? getPkColumnName(currentClass) : jc.referencedColumnName();
                    } else {
                        throw new IllegalStateException("O campo mappedBy '" + mappedByVal + "' não possui @JoinColumn na classe de destino.");
                    }


                } else if (field.isAnnotationPresent(OneToMany.class) && !field.getAnnotation(OneToMany.class).mappedBy().isEmpty()) {
                    // Lado reverso (mappedBy) (ex: CADPESSOAS -> CADCIDADE mapeado por "cadpessoas")
                    String mappedByVal = field.getAnnotation(OneToMany.class).mappedBy();
                    Field mappedField = nextClass.getDeclaredField(mappedByVal);

                    if (mappedField.isAnnotationPresent(JoinColumn.class)) {
                        JoinColumn jc = mappedField.getAnnotation(JoinColumn.class);
                        nextJoinCol = jc.name(); // Chave estrangeira física na tabela filha (ex: CID_ID_LOC)
                        currentJoinCol = jc.referencedColumnName().isEmpty() ? getPkColumnName(currentClass) : jc.referencedColumnName();
                    } else {
                        throw new IllegalStateException("O campo mappedBy '" + mappedByVal + "' não possui @JoinColumn na classe de destino.");
                    }

                } else {
                    currentJoinCol = getPkColumnName(currentClass);
                    nextJoinCol = "FK_NAO_ENCONTRADA";
                }

                if (i == 0) {
                    sql.append(" and EXISTS ( \n");
                    sql.append("    SELECT 1 \n");
                    sql.append("    FROM ").append(nextTable).append(" ").append(nextAlias).append(" \n");
                    sql.append("    WHERE ").append(nextAlias).append(".").append(nextJoinCol)
                            .append(" = ").append(currentAlias).append(".").append(currentJoinCol);
                } else {
                    sql.append(" \n").append(indent(i)).append("AND EXISTS ( \n");
                    sql.append(indent(i + 1)).append("SELECT 1 \n");
                    sql.append(indent(i + 1)).append("FROM ").append(nextTable).append(" ").append(nextAlias).append(" \n");
                    sql.append(indent(i + 1)).append("WHERE ").append(nextAlias).append(".").append(nextJoinCol)
                            .append(" = ").append(currentAlias).append(".").append(currentJoinCol);
                }

                closeExistsTags.add(indent(i) + ")");

                currentClass = nextClass;
                currentAlias = nextAlias;
            }

            // Aplicação do filtro na última folha da cadeia
            if (filterValue != null && !filterValue.trim().isEmpty()) {
                String physicalFilterColumn = getColumnName(currentClass, filterAttributeName);
                sql.append(" \n").append(indent(pathSteps.length))
                        .append("AND UPPER(").append(currentAlias).append(".").append(physicalFilterColumn)
                        .append(") LIKE UPPER('%").append(filterValue.replace("'", "''")).append("%')");
            }

            // Fechamento identado das tags EXISTS
            for (int i = closeExistsTags.size() - 1; i >= 0; i--) {
                sql.append("\n").append(closeExistsTags.get(i));
            }

            //sql.append(";");
            return sql.toString();

        } catch (Exception e) {
            System.out.println("erro " + e.getMessage());
            throw new RuntimeException("Erro ao processar as entidades para gerar a query nativa", e);
        }
    }

    private String getTableName(Class<?> clazz) {


        if (clazz.isAnnotationPresent(Table.class)) {
            String mCatalog = clazz.getAnnotation(Table.class).catalog();
            return (mCatalog.isEmpty() ? "" : mCatalog + ".") + clazz.getAnnotation(Table.class).name();
        }
        return clazz.getSimpleName().toUpperCase();
    }

    private String getPkColumnName(Class<?> clazz) {
        for (Field f : clazz.getDeclaredFields()) {
            if (f.isAnnotationPresent(Id.class) && f.isAnnotationPresent(Column.class)) {
                return f.getAnnotation(Column.class).name();
            }
        }
        return "ID";
    }

    private String getColumnName(Class<?> clazz, String attributeName) throws NoSuchFieldException {
        Field field = clazz.getDeclaredField(attributeName);
        if (field.isAnnotationPresent(Column.class)) {
            return field.getAnnotation(Column.class).name();
        }
        return attributeName;
    }

    private Class<?> getTargetClass(Field field) {
        if (java.util.Collection.class.isAssignableFrom(field.getType())) {
            ParameterizedType pt = (ParameterizedType) field.getGenericType();
            return (Class<?>) pt.getActualTypeArguments()[0];
        }
        return field.getType();
    }

    private String indent(int levels) {
        return "    ".repeat(levels);
    }


    public String buildComfiltros(Class<?> rootClass, List<FiltrosGenericosComTipoDoCampo> filtrosGenericosList) {
        // String relationPath, String filterAttributeName, String filterValue
        String relationPath = "";
        String filterAttributeName = "";
        String filterValue = "";
        //      int mQtdPend = 1;
        StringBuilder sql = new StringBuilder();

//        while (mQtdPend > 0) {
        for (FiltrosGenericosComTipoDoCampo filtrosGenericosComTipoDoCampo : filtrosGenericosList) {

            if (filtrosGenericosComTipoDoCampo.getNomeDoCampo().indexOf(".") < 1) {
                filterAttributeName = filtrosGenericosComTipoDoCampo.getNomeDoCampo();
                relationPath = ".";

            } else {
                filterAttributeName = MetodosStaticos.PegarUltimoTexto(filtrosGenericosComTipoDoCampo.getNomeDoCampo());
                relationPath = filtrosGenericosComTipoDoCampo.getNomeDoCampo().replace("." + filterAttributeName, "");
            }
            filterValue = filtrosGenericosComTipoDoCampo.getValor();


            try {
                String[] pathSteps = relationPath.split("\\.");

                String rootTable = getTableName(rootClass);
                String rootPk = getPkColumnName(rootClass);

                Class<?> currentClass = rootClass;
                String currentAlias = "root";

                List<String> closeExistsTags = new ArrayList<>();

                for (int i = 0; i < pathSteps.length; i++) {
                    String step = pathSteps[i];
                    Field field = currentClass.getDeclaredField(step);
                    Class<?> nextClass = getTargetClass(field);

                    String nextTable = getTableName(nextClass);


                    String nextAlias = "t" + (i + 1);

                    String currentJoinCol;
                    String nextJoinCol;

                    // Descobre a relação das chaves dependendo de quem é o dono físico da FK (@JoinColumn)
                    if (field.isAnnotationPresent(JoinColumn.class)) {
                        // Lado dono da relação (ex: CADESTADO -> CADCIDADE via UF_ID_LOC)
                        currentJoinCol = field.getAnnotation(JoinColumn.class).name();
                        nextJoinCol = field.getAnnotation(JoinColumn.class).referencedColumnName();
                        if (nextJoinCol.isEmpty()) {
                            nextJoinCol = getPkColumnName(nextClass);
                        }

                        // Inversão lógica na igualdade para o WHERE do EXISTS: nextTable.FK = currentTable.PK
/*
                            String temp = currentJoinCol;
                            currentJoinCol = nextJoinCol;
                            nextJoinCol = temp;

 */
                    } else if (field.isAnnotationPresent(OneToOne.class) && !field.getAnnotation(OneToOne.class).mappedBy().isEmpty()) {
                        // Lado reverso (mappedBy) (ex: CADPESSOAS -> CADCIDADE mapeado por "cadpessoas")
                        String mappedByVal = field.getAnnotation(OneToOne.class).mappedBy();
                        Field mappedField = nextClass.getDeclaredField(mappedByVal);

                        if (mappedField.isAnnotationPresent(JoinColumn.class)) {
                            JoinColumn jc = mappedField.getAnnotation(JoinColumn.class);

                            nextJoinCol = jc.name(); // Chave estrangeira física na tabela filha (ex: CID_ID_LOC)
                            currentJoinCol = jc.referencedColumnName().isEmpty() ? getPkColumnName(currentClass) : jc.referencedColumnName();


                        } else {
                            throw new IllegalStateException("O campo mappedBy '" + mappedByVal + "' não possui @JoinColumn na classe de destino.");
                        }

                    } else if (field.isAnnotationPresent(OneToMany.class) && !field.getAnnotation(OneToMany.class).mappedBy().isEmpty()) {
                        // Lado reverso (mappedBy) (ex: CADPESSOAS -> CADCIDADE mapeado por "cadpessoas")
                        String mappedByVal = field.getAnnotation(OneToMany.class).mappedBy();
                        Field mappedField = nextClass.getDeclaredField(mappedByVal);

                        if (mappedField.isAnnotationPresent(JoinColumn.class)) {
                            JoinColumn jc = mappedField.getAnnotation(JoinColumn.class);
                            nextJoinCol = jc.name(); // Chave estrangeira física na tabela filha (ex: CID_ID_LOC)
                            currentJoinCol = jc.referencedColumnName().isEmpty() ? getPkColumnName(currentClass) : jc.referencedColumnName();
                        } else {
                            throw new IllegalStateException("O campo mappedBy '" + mappedByVal + "' não possui @JoinColumn na classe de destino.");
                        }


                    } else {
                        currentJoinCol = getPkColumnName(currentClass);
                        nextJoinCol = "FK_NAO_ENCONTRADA";
                    }
                        /*
                        //ver no futulo
                        if (field.isAnnotationPresent(OneToOne.class)) {

                            String TempCurrentJoinColumn = currentJoinCol;
                            currentJoinCol = nextJoinCol;
                            nextJoinCol = TempCurrentJoinColumn;

                        }

                         */

                    if (i == 0) {
                        sql.append(" and EXISTS ( \n");
                        sql.append("    SELECT 1 \n");
                        sql.append("    FROM ").append(nextTable).append(" ").append(nextAlias).append(" \n");
                        sql.append("    WHERE ").append(nextAlias).append(".").append(nextJoinCol)
                                .append(" = ").append(currentAlias).append(".").append(currentJoinCol);
                    } else {
                        sql.append(" \n").append(indent(i)).append("AND EXISTS ( \n");
                        sql.append(indent(i + 1)).append("SELECT 1 \n");
                        sql.append(indent(i + 1)).append("FROM ").append(nextTable).append(" ").append(nextAlias).append(" \n");
                        sql.append(indent(i + 1)).append("WHERE ").append(nextAlias).append(".").append(nextJoinCol)
                                .append(" = ").append(currentAlias).append(".").append(currentJoinCol);
                    }

                    closeExistsTags.add(indent(i) + ")");

                    currentClass = nextClass;
                    currentAlias = nextAlias;
                }

                // Aplicação do filtro na última folha da cadeia
                if (filterValue != null && !filterValue.trim().isEmpty()) {
                    String physicalFilterColumn = getColumnName(currentClass, filterAttributeName);
                    sql.append(" \n").append(indent(pathSteps.length))
                            .append(fAdicionarFiltros(currentAlias + "." + physicalFilterColumn, filtrosGenericosComTipoDoCampo, filtrosGenericosList));
//                                        .append("AND UPPER(").append(currentAlias).append(".").append(physicalFilterColumn)
                    //                                      .append(") LIKE UPPER('%").append(filterValue.replace("'", "''")).append("%')");
                }

                // Fechamento identado das tags EXISTS
                for (int i = closeExistsTags.size() - 1; i >= 0; i--) {
                    sql.append("\n").append(closeExistsTags.get(i));
                }

                //sql.append(";");

            } catch (Exception e) {
                System.out.println("erro " + e.getMessage());
                throw new RuntimeException("Erro ao processar as entidades para gerar a query nativa", e);
            }
//            }
        }
        return sql.toString();
    }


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

}


