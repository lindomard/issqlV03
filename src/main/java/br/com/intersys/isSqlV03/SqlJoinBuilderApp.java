package br.com.intersys.isSqlV03;


import br.com.intersys.isSqlV03.model.CamposJoin;
import jakarta.persistence.*;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class SqlJoinBuilderApp {


    List<CamposJoin> camposJoinsList = new ArrayList<>();
    int mNivel = 0;
    String mtabelaAcum = "";

    public String buildSelectWithAllJoins(String pMainAlias, Class<?> entityClass) {

        if (!entityClass.isAnnotationPresent(Entity.class)) {
            throw new IllegalArgumentException("A classe informada não é uma @Entity JPA.");
        }
/*
        if (!pMainAlias.equals("root")) {

            try {
                entityClass = Class.forName(pmaigetNomeClasseFilha(entityClass, pMainAlias));

            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }

        }


 */
        String mainTable = getTableName(entityClass);
        String mainAlias = (pMainAlias.length() > 0 ? pMainAlias : getPkColumnName(entityClass)).toLowerCase();
//        String mainAlias = getAlias(mainTable);
        String mainPk = getPkColumnName(entityClass);

        List<String> columns = new ArrayList<>();
        List<String> joins = new ArrayList<>();

        for (Field field : entityClass.getDeclaredFields()) {

            // 1. Colunas Simples (@Column)
            if (field.isAnnotationPresent(Column.class)) {
                Column col = field.getAnnotation(Column.class);
                String columnName = col.name().isEmpty() ? field.getName() : col.name();
                columns.add(mainAlias + "." + columnName + " AS " + field.getName());
            }

            // 2. Relacionamentos N:1 ou 1:1 do lado DONO (possuem @JoinColumn)
            else if ((field.isAnnotationPresent(ManyToOne.class) || field.isAnnotationPresent(OneToOne.class))
                    && field.isAnnotationPresent(JoinColumn.class)) {

                JoinColumn joinCol = field.getAnnotation(JoinColumn.class);
                Class<?> targetClass = field.getType();
                String targetTable = getTableName(targetClass);
                String targetAlias = getAlias(field.getName()).toLowerCase();

                joins.add(String.format("LEFT JOIN %s %s ON %s.%s = %s.%s",
                        targetTable, targetAlias, mainAlias,
                        joinCol.name(), targetAlias, getPkColumnName(targetClass)));
/*
                targetTable targetAlias   mainAlias     joinCol.name()targetAlias getPkColumnName(targetClass)
                        57LEFT JOIN gw.cadloc cpidloc_ref ON cadpessoas_ref.cp_id_loc = cpidloc_ref.l_id
*/

                mNivel = 0;
                mtabelaAcum = mainTable + "." + mainAlias;
                camposJoinsList.add(new CamposJoin(mainTable + " " + mainAlias, targetTable
                        + " " + targetAlias, mainAlias + "." + joinCol.name(),
                        targetAlias + "." + getPkColumnName(targetClass), joins.get(joins.size() - 1), mtabelaAcum, mNivel, targetClass));
//                System.out.println("57"+joins.get(joins.size() - 1));

                addColumnsFromTarget(columns, targetClass, targetAlias, field.getName());
            }

            // 3. Relacionamentos 1:1 INVERSOS que utilizam mappedBy (ex: cpPessoasFatUti)
            else if (field.isAnnotationPresent(OneToOne.class) && !field.getAnnotation(OneToOne.class).mappedBy().isEmpty()) {
                String mappedBy = field.getAnnotation(OneToOne.class).mappedBy();
                Class<?> targetClass = field.getType();
                String targetTable = getTableName(targetClass);
                String targetAlias = getAlias(field.getName());
                String fkColumnInChild = getFkFromMappedBy(targetClass, mappedBy);


                if (fkColumnInChild != null) {
                    joins.add(String.format("LEFT JOIN %s %s ON %s.%s = %s.%s",
                            targetTable, targetAlias, targetAlias, fkColumnInChild, mainAlias, mainPk));


/*
                    targetTable,      targetAlias,           targetAlias,      fkColumnInChild, mainAlias,    mainPk)
       79LEFT JOIN cadpessoas_fat_uti cppessoasfatuti_ref ON cppessoasfatuti_ref.pfu_id =       cadpessoas_ref.cp_id

 */

                    mNivel = 0;
                    mtabelaAcum = mainTable + "." + mainAlias;
                    camposJoinsList.add(new CamposJoin(mainTable + " " + mainAlias, targetTable
                            + " " + targetAlias, mainAlias + "." + mainPk, targetAlias + "." + fkColumnInChild, joins.get(joins.size() - 1), mtabelaAcum, mNivel, targetClass));
//                    System.out.println("79"+joins.get(joins.size() - 1));

                    addColumnsFromTarget(columns, targetClass, targetAlias, field.getName());
                }
            }

            // 4. Relacionamentos 1:N que utilizam mappedBy (ex: cadpessoasTipos, cadPessoasEnderecos, etc.)
            // inicio
            else // inicio

                if (field.isAnnotationPresent(OneToMany.class)) {
                    OneToMany oneToMany = field.getAnnotation(OneToMany.class);
                    String mappedBy = oneToMany.mappedBy();
                    Class<?> targetClass = getGenericType(field);

                    if (targetClass == null && !Collection.class.isAssignableFrom(field.getType())) {
                        targetClass = field.getType();
                    }

                    if (targetClass != null) {
                        String targetTable = getTableName(targetClass);
                        String targetAlias = getAlias(field.getName());

                        if (!mappedBy.isEmpty()) {
                            // Caso 1: @OneToMany(mappedBy = "...")
                            String fkColumnInChild = getFkFromMappedBy(targetClass, mappedBy);

                            if (fkColumnInChild != null && !fkColumnInChild.isBlank()) {
                                String joinSql = String.format(
                                        "LEFT JOIN %s %s ON %s.%s = %s.%s",
                                        targetTable, targetAlias, targetAlias, fkColumnInChild, mainAlias, mainPk
                                );
                                joins.add(joinSql);

                                mNivel = 0;
                                mtabelaAcum = mainTable + "." + mainAlias;
                                camposJoinsList.add(new CamposJoin(
                                        mainTable + " " + mainAlias,
                                        targetTable + " " + targetAlias,
                                        mainAlias + "." + mainPk,
                                        targetAlias + "." + fkColumnInChild,
                                        joinSql,
                                        mtabelaAcum,
                                        mNivel,
                                        targetClass
                                ));

                                addColumnsFromTarget(columns, targetClass, targetAlias, field.getName());
                            }
                        } else if (field.isAnnotationPresent(JoinColumn.class)) {
                            // Caso 2: @OneToMany sem mappedBy, usando @JoinColumn na tabela filha
                            JoinColumn joinColAnn = field.getAnnotation(JoinColumn.class);
                            String fkColumnInChild = joinColAnn.name();
                            String parentJoinCol = !joinColAnn.referencedColumnName().isEmpty()
                                    ? joinColAnn.referencedColumnName()
                                    : mainPk;

                            if (fkColumnInChild != null && !fkColumnInChild.isBlank()) {
                                String joinSql = String.format(
                                        "LEFT JOIN %s %s ON %s.%s = %s.%s",
                                        targetTable, targetAlias, targetAlias, fkColumnInChild, mainAlias, parentJoinCol
                                );
                                joins.add(joinSql);

                                mNivel = 0;
                                mtabelaAcum = mainTable + "." + mainAlias;
                                camposJoinsList.add(new CamposJoin(
                                        mainTable + " " + mainAlias,
                                        targetTable + " " + targetAlias,
                                        mainAlias + "." + parentJoinCol,
                                        targetAlias + "." + fkColumnInChild,
                                        joinSql,
                                        mtabelaAcum,
                                        mNivel,
                                        targetClass
                                ));

                                addColumnsFromTarget(columns, targetClass, targetAlias, field.getName());
                            }
                        }
                    }
                }


                // termino
                // 5. Relacionamentos N:N DONOS (@ManyToMany + @JoinTable)
                else if (field.isAnnotationPresent(ManyToMany.class) && field.isAnnotationPresent(JoinTable.class)) {
                    JoinTable joinTable = field.getAnnotation(JoinTable.class);
                    Class<?> targetClass = getGenericType(field);

                    if (joinTable != null && targetClass != null) {
                        String joinTableName = getJoinTableName(joinTable);
                        String joinTableAlias = getAlias(joinTableName);

                        String targetTable = getTableName(targetClass);
                        String targetAlias = getAlias(field.getName());

                        String fkColumn = joinTable.joinColumns()[0].name();
                        String inverseFkColumn = joinTable.inverseJoinColumns()[0].name();

                        joins.add(String.format("LEFT JOIN %s %s ON %s.%s = %s.%s",
                                joinTableName, joinTableAlias, mainAlias, mainPk, joinTableAlias, fkColumn));

/*
                                joinTableName, joinTableAlias,        mainAlias,    mainPk,    joinTableAlias,    fkColumn
                    133LEFT JOIN cadpessoas_conv cadpessoasconv_ref ON cadpessoas_ref.cp_id  = cadpessoasconv_ref.cpc_id_pessoa
  */
                        mNivel = 0;
                        mtabelaAcum = mainTable + "." + mainAlias;
                        camposJoinsList.add(new CamposJoin(mainTable + " " + mainAlias, joinTableName
                                + " " + joinTableAlias, mainAlias + "." + mainPk, joinTableAlias + "." + fkColumn, joins.get(joins.size() - 1), mtabelaAcum, mNivel, targetClass));
//                    System.out.println("133"+joins.get(joins.size() - 1));


                        joins.add(String.format("LEFT JOIN %s %s ON %s.%s = %s.%s",
                                targetTable, targetAlias, joinTableAlias, inverseFkColumn,
                                targetAlias, getPkColumnName(targetClass)));
/*
                          targetTable,  targetAlias,     joinTableAlias, inverseFkColumn,  targetAlias,   getPkColumnName(targetClass)
             52LEFT JOIN cadconvenio cpidconvenio_ref ON cadpessoasconv_ref.cpc_id_conv = cpidconvenio_ref.cv_id

 */
                        mNivel++;
                        mtabelaAcum = joinTableName + "." + joinTableAlias;
                        camposJoinsList.add(new CamposJoin(joinTableName + " " + joinTableAlias,
                                targetTable + " " + targetAlias,

                                joinTableAlias + "." + inverseFkColumn,
                                targetAlias + "." + getPkColumnName(targetClass), joins.get(joins.size() - 1), mtabelaAcum, mNivel, targetClass));
//                    System.out.println("52"+joins.get(joins.size() - 1));

                        addColumnsFromTarget(columns, targetClass, targetAlias, field.getName());
                    }
                }

                // 6. Relacionamentos N:N INVERSOS que utilizam mappedBy
                else if (field.isAnnotationPresent(ManyToMany.class) && !field.getAnnotation(ManyToMany.class).mappedBy().isEmpty()) {
                    String mappedBy = field.getAnnotation(ManyToMany.class).mappedBy();
                    Class<?> targetClass = getGenericType(field);

                    if (targetClass != null) {
                        JoinTable joinTable = getJoinTableFromMappedBy(targetClass, mappedBy);

                        if (joinTable != null) {
                            String joinTableName = getJoinTableName(joinTable);
                            String joinTableAlias = getAlias(joinTableName);

                            String targetTable = getTableName(targetClass);
                            String targetAlias = getAlias(field.getName());

                            // Inverte o lado das chaves pois estamos no lado não-proprietário
                            String fkColumn = joinTable.inverseJoinColumns()[0].name();
                            String inverseFkColumn = joinTable.joinColumns()[0].name();

                            joins.add(String.format("LEFT JOIN %s %s ON %s.%s = %s.%s",
                                    joinTableName, joinTableAlias, mainAlias, mainPk, joinTableAlias, fkColumn));
                            mNivel = 0;
                            mtabelaAcum = mainTable + "." + mainAlias;
                            camposJoinsList.add(new CamposJoin(mainTable + " " + mainAlias, joinTableName
                                    + " " + joinTableAlias, mainAlias + "." + mainPk,
                                    joinTableAlias + "." + fkColumn,
                                    joins.get(joins.size() - 1), mtabelaAcum, mNivel, targetClass));
//                        System.out.println("176"+joins.get(joins.size() - 1));


                            joins.add(String.format("LEFT JOIN %s %s ON %s.%s = %s.%s",
                                    targetTable, targetAlias, joinTableAlias, inverseFkColumn,
                                    targetAlias, getPkColumnName(targetClass)));

                            mNivel++;
                            mtabelaAcum = mainTable + "." + mainAlias;
                            camposJoinsList.add(new CamposJoin(


                                    joinTableName + " " + joinTableAlias,
                                    targetTable + " " + targetAlias,
                                    joinTableAlias + "." + inverseFkColumn,
                                    targetAlias + "." + getPkColumnName(targetClass),

                                    joins.get(joins.size() - 1), mtabelaAcum, mNivel, targetClass));
                            System.out.println("190" + joins.get(joins.size() - 1));

//                                 targetTable, targetAlias,   joinTableAlias, inverseFkColumn,      targetAlias, getPkColumnName(targetClass)));
                            //                      190LEFT JOIN cadpessoas cvidpessoas ON cadpessoasconv.cpc_id_pessoa = cvidpessoas.cp_id
                            addColumnsFromTarget(columns, targetClass, targetAlias, field.getName());
                        }
                    }
                }
        }

        // Monta a instrução SQL final
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT\n  ").

                append(String.join(",\n  ", columns));
        sql.append("\nFROM ").

                append(mainTable).

                append(" ").

                append(mainAlias);
        for (
                String join : joins) {
            sql.append("\n").append(join);
        }

        return sql.toString();
    }

    // Auxiliar: Localiza o campo referenciado pelo mappedBy na classe filha e extrai a @JoinColumn
    private static String getFkFromMappedBy(Class<?> targetClass, String mappedByAttribute) {
        try {
            Field mappedField = targetClass.getDeclaredField(mappedByAttribute);
            if (mappedField.isAnnotationPresent(JoinColumn.class)) {
                return mappedField.getAnnotation(JoinColumn.class).name();
            }
        } catch (NoSuchFieldException e) {
            for (Field f : targetClass.getDeclaredFields()) {
                if (f.getName().equalsIgnoreCase(mappedByAttribute) && f.isAnnotationPresent(JoinColumn.class)) {
                    return f.getAnnotation(JoinColumn.class).name();
                }
            }
        }
        return null;
    }

    // Auxiliar: Localiza a @JoinTable no lado proprietário do relacionamento N:N
    private static JoinTable getJoinTableFromMappedBy(Class<?> targetClass, String mappedByAttribute) {
        try {
            Field mappedField = targetClass.getDeclaredField(mappedByAttribute);
            if (mappedField.isAnnotationPresent(JoinTable.class)) {
                return mappedField.getAnnotation(JoinTable.class);
            }
        } catch (NoSuchFieldException e) {
            for (Field f : targetClass.getDeclaredFields()) {
                if (f.getName().equalsIgnoreCase(mappedByAttribute) && f.isAnnotationPresent(JoinTable.class)) {
                    return f.getAnnotation(JoinTable.class);
                }
            }
        }
        return null;
    }

    private static String getTableName(Class<?> clazz) {
        Table table = clazz.getAnnotation(Table.class);
        if (table == null) {
            return clazz.getSimpleName().toLowerCase();
        }

        StringBuilder sb = new StringBuilder();
        if (!table.catalog().isEmpty()) {
            sb.append(table.catalog()).append(".");
        }
        if (!table.schema().isEmpty()) {
            sb.append(table.schema()).append(".");
        }

        String tableName = !table.name().isEmpty() ? table.name() : clazz.getSimpleName().toLowerCase();
        sb.append(tableName);

        return sb.toString();
    }

    private static String getJoinTableName(JoinTable joinTable) {
        StringBuilder sb = new StringBuilder();
        if (!joinTable.catalog().isEmpty()) {
            sb.append(joinTable.catalog()).append(".");
        }
        if (!joinTable.schema().isEmpty()) {
            sb.append(joinTable.schema()).append(".");
        }
        sb.append(joinTable.name());

        return sb.toString();
    }

    private static void addColumnsFromTarget(List<String> columns, Class<?> targetClass, String alias, String prefix) {
        for (Field targetField : targetClass.getDeclaredFields()) {
            if (targetField.isAnnotationPresent(Column.class)) {
                Column targetCol = targetField.getAnnotation(Column.class);
                String colName = targetCol.name().isEmpty() ? targetField.getName() : targetCol.name();
                columns.add(alias + "." + colName + " AS " + prefix + "_" + targetField.getName());
            }
        }
    }

    private static String getPkColumnName(Class<?> clazz) {
        for (Field f : clazz.getDeclaredFields()) {
            if (f.isAnnotationPresent(Id.class)) {
                Column col = f.getAnnotation(Column.class);
                return (col != null && !col.name().isEmpty()) ? col.name() : f.getName();
            }
        }
        return "id";
    }

    private static Class<?> getGenericType(Field field) {
        if (field.getGenericType() instanceof ParameterizedType pt) {
            return (Class<?>) pt.getActualTypeArguments()[0];
        }
        return null;
    }

    private static String getAlias(String name) {
        return name.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
//        return name.replaceAll("[^a-zA-Z0-9]", "").toLowerCase() + "_ref";
    }


    private <T extends Annotation> T findAnnotation(Field field, Class<T> annotationClass) {
        if (field.isAnnotationPresent(annotationClass)) {
            return field.getAnnotation(annotationClass);
        }
        String fieldName = field.getName();
        String getterName = "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
        try {
            Method getter = field.getDeclaringClass().getMethod(getterName);
            if (getter.isAnnotationPresent(annotationClass)) {
                return getter.getAnnotation(annotationClass);
            }
        } catch (NoSuchMethodException ignored) {
            // Sem getter padrão
        }
        return null;
    }
}