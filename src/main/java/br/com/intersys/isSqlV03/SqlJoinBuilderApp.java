package br.com.intersys.isSqlV03;


import br.com.intersys.isSqlV03.model.CamposJoin;
import jakarta.persistence.*;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.List;

public class SqlJoinBuilderApp {

    List<CamposJoin> camposJoinsList = new ArrayList<>();

    public String buildSelectWithAllJoins(Class<?> entityClass) {
        String mainTable = getTableName(entityClass);
        String mainAlias = "p";
        String mainPkColumn = getPrimaryKeyColumnName(entityClass);

        StringBuilder selectClause = new StringBuilder("SELECT\n    ").append(mainAlias).append(".*");
        List<String> joinClauses = new ArrayList<>();

        for (Field field : entityClass.getDeclaredFields()) {

            // 1. Owner @OneToOne / @ManyToOne (Possui @JoinColumn na própria entidade)
            if (field.isAnnotationPresent(JoinColumn.class)) {
                JoinColumn joinCol = field.getAnnotation(JoinColumn.class);
                Class<?> targetClass = field.getType();
                String targetTable = getTableName(targetClass);
                String alias = field.getName().toLowerCase();

                String mainFkColumn = joinCol.name();
                String targetRefColumn = joinCol.referencedColumnName().isEmpty()
                        ? getPrimaryKeyColumnName(targetClass)
                        : joinCol.referencedColumnName();

                selectClause.append(",\n    ").append(alias).append(".*");

                joinClauses.add(String.format("LEFT JOIN %s %s ON %s.%s = %s.%s",
                        targetTable, alias, mainAlias, mainFkColumn, alias, targetRefColumn));
//                LEFT JOIN gw.cadloc cadloc ON cadloc.l_id = p.cp_id_loc
                System.out.println("linha 43" + joinClauses.get(joinClauses.size()-1));
                 camposJoinsList.add(new CamposJoin(mainTable+" "+ mainAlias,targetTable+" "+alias,mainAlias+"."+mainFkColumn,alias+"."+targetRefColumn,joinClauses.get(joinClauses.size()-1)  +"linha43"));


                fMostrar("linha 43");


//                    public CamposJoin(String tabelaPai, String tabelaFilho, String campoPai, String campoFilho, String sql) {


                }

            // 2. ManyToMany com @JoinTable (Tabela Pivô)
            else if (field.isAnnotationPresent(JoinTable.class)) {
                JoinTable joinTable = field.getAnnotation(JoinTable.class);
                Class<?> targetClass = getGenericType(field);
                String targetTable = getTableName(targetClass);

                String pivoAlias = field.getName().toLowerCase() + "_pivo";
                String targetAlias = field.getName().toLowerCase();

                selectClause.append(",\n    ").append(targetAlias).append(".*");

                for (JoinColumn jc : joinTable.joinColumns()) {
                    String refCol = jc.referencedColumnName().isEmpty() ? mainPkColumn : jc.referencedColumnName();
                    joinClauses.add(String.format("LEFT JOIN %s %s ON %s.%s = %s.%s",
                            joinTable.name(), pivoAlias, mainAlias, refCol, pivoAlias, jc.name()));


                    camposJoinsList.add(new CamposJoin( mainTable+" "+mainAlias, joinTable.name()+" "+pivoAlias,mainAlias+"."+refCol,pivoAlias+"."+jc.name(),joinClauses.get(joinClauses.size()-1)  +"linha67"));

                    System.out.println("linha 67" + joinClauses.get(joinClauses.size()-1));
                    fMostrar("linha 67");



                }

                for (JoinColumn ijc : joinTable.inverseJoinColumns()) {
                    String targetPk = getPrimaryKeyColumnName(targetClass);
                    String refCol = ijc.referencedColumnName().isEmpty() ? targetPk : ijc.referencedColumnName();
                    joinClauses.add(String.format("LEFT JOIN %s %s ON %s.%s = %s.%s",
                            targetTable, targetAlias, pivoAlias, ijc.name(), targetAlias, refCol));

                    camposJoinsList.add(new CamposJoin(joinTable.name()+" "+pivoAlias, targetTable+" "+targetAlias,pivoAlias+"."+ijc.name(), targetAlias+"."+refCol,joinClauses.get(joinClauses.size()-1) +"linha76"));


                    System.out.println("linha 76" + joinClauses.get(joinClauses.size()-1));
                    fMostrar("linha 76");


                }
            }

            // 3. Inverse @OneToOne / @OneToMany (Mapeado por 'mappedBy')
            else if (hasMappedBy(field)) {
                String mappedByFieldName = getMappedBy(field);
                Class<?> targetClass = field.getType().equals(List.class) ? getGenericType(field) : field.getType();
                String targetTable = getTableName(targetClass);
                String alias = field.getName().toLowerCase();

                selectClause.append(",\n    ").append(alias).append(".*");

                // Busca a coluna real inspecionando a entidade de destino
                JoinMapping mapping = resolveMappedByJoin(targetClass, mappedByFieldName, mainPkColumn);

                joinClauses.add(String.format("LEFT JOIN %s %s ON %s.%s = %s.%s",
                        targetTable, alias, alias, mapping.targetFkColumn, mainAlias, mapping.mainReferencedColumn));
                camposJoinsList.add(new CamposJoin(mainTable+" "+ mainAlias,targetTable+" "+alias,mainTable+"."+mapping.mainReferencedColumn,alias+"."+mapping.targetFkColumn,joinClauses.get(joinClauses.size()-1)  +"linha97"));
                System.out.println("linha 97" + joinClauses.get(joinClauses.size()-1));
                fMostrar("linha 97");

            }
        }




        StringBuilder sql = new StringBuilder();
        sql.append(selectClause).append("\nFROM\n    ").append(mainTable).append(" ").append(mainAlias).append("\n");

        for (String join : joinClauses) {
            sql.append(join).append("\n");
        }

        return sql.toString();
    }

    private void fMostrar(String pLinha ) {

        int index = camposJoinsList.size()-1;
        System.out.println(" tabela pai [" + camposJoinsList.get(index).getTabelaPai()
                +"] tabela filho ["+ camposJoinsList.get(index).getTabelaFilho()
                +"] campo pai ["+ camposJoinsList.get(index).getCampoPai()
                +"] campo filho ["+ camposJoinsList.get(index).getCampoFilho()
                +pLinha+"]");



    }
    private class JoinMapping {
        String targetFkColumn;
        String mainReferencedColumn;

        JoinMapping(String targetFkColumn, String mainReferencedColumn) {
            this.targetFkColumn = targetFkColumn;
            this.mainReferencedColumn = mainReferencedColumn;
        }
    }

    private JoinMapping resolveMappedByJoin(Class<?> targetClass, String mappedByFieldName, String mainDefaultPk) {
        Field targetField = findField(targetClass, mappedByFieldName);

        if (targetField != null) {
            // Verifica @JoinColumn na entidade de destino
            if (targetField.isAnnotationPresent(JoinColumn.class)) {
                JoinColumn jc = targetField.getAnnotation(JoinColumn.class);
                String targetFk = jc.name();
                String mainRef = jc.referencedColumnName().isEmpty() ? mainDefaultPk : jc.referencedColumnName();
                return new JoinMapping(targetFk, mainRef);
            }

            // Verifica @PrimaryKeyJoinColumn (Chave Primária Compartilhada)
            if (targetField.isAnnotationPresent(PrimaryKeyJoinColumn.class)) {
                PrimaryKeyJoinColumn pkjc = targetField.getAnnotation(PrimaryKeyJoinColumn.class);
                String targetFk = pkjc.name().isEmpty() ? getPrimaryKeyColumnName(targetClass) : pkjc.name();
                String mainRef = pkjc.referencedColumnName().isEmpty() ? mainDefaultPk : pkjc.referencedColumnName();
                return new JoinMapping(targetFk, mainRef);
            }
        }

        // Fallback: Se a anotação não for explícita, assume a PK da tabela destino
        String targetPk = getPrimaryKeyColumnName(targetClass);
        return new JoinMapping(targetPk, mainDefaultPk);
    }

    private Field findField(Class<?> clazz, String fieldName) {
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private String getTableName(Class<?> clazz) {
        if (clazz != null && clazz.isAnnotationPresent(Table.class)) {
            Table table = clazz.getAnnotation(Table.class);
            if (!table.catalog().isEmpty()) return table.catalog() + "." + table.name();
            if (!table.schema().isEmpty()) return table.schema() + "." + table.name();
            return table.name();
        }
        return clazz != null ? camelToSnake(clazz.getSimpleName()) : "tabela_desconhecida";
    }

    private String getPrimaryKeyColumnName(Class<?> clazz) {
        if (clazz == null) return "id";

        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(Id.class)) {
                if (field.isAnnotationPresent(Column.class) && !field.getAnnotation(Column.class).name().isEmpty()) {
                    return field.getAnnotation(Column.class).name();
                }
                return camelToSnake(field.getName());
            }
        }
        return "id";
    }

    private boolean hasMappedBy(Field field) {
        if (field.isAnnotationPresent(OneToOne.class)) return !field.getAnnotation(OneToOne.class).mappedBy().isEmpty();
        if (field.isAnnotationPresent(OneToMany.class)) return !field.getAnnotation(OneToMany.class).mappedBy().isEmpty();
        return false;
    }

    private String getMappedBy(Field field) {
        if (field.isAnnotationPresent(OneToOne.class)) return field.getAnnotation(OneToOne.class).mappedBy();
        if (field.isAnnotationPresent(OneToMany.class)) return field.getAnnotation(OneToMany.class).mappedBy();
        return "";
    }

    private Class<?> getGenericType(Field field) {
        if (field.getGenericType() instanceof ParameterizedType pt) {
            return (Class<?>) pt.getActualTypeArguments()[0];
        }
        return field.getType();
    }

    private String camelToSnake(String str) {
        return str.replaceAll("([a-z])([A-Z]+)", "$1_$2").toLowerCase();
    }
}