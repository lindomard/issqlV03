package br.com.intersys.isSqlV03;


import br.com.intersys.biblioteca.Biblioteca;
import br.com.intersys.isSqlV03.model.*;
import br.com.intersys.isSqlV03.model.Cadrelpad.CadrelpadCabDTO;
import br.com.intersys.isSqlV03.model.Cadrelpad.CadrelpadCamposDTO;
import br.com.intersys.isSqlV03.outros.DadosParaPlanilhaMySql;
import br.com.intersys.isSqlV03.outros.DadosParaPlanilhaOracle;
import br.com.intersys.isSqlV03.outros.MetodosStaticos;
import br.com.intersys.isSqlV03.utils.jasperReport.GerarRelatorioJsonFileJasper;
import br.com.intersys.isSqlV03.utils.jasperReport.model.DadosDaEmpresaParaRelatorios;
import br.com.intersys.isSqlV03.utils.jasperReport.model.DadosParaConexaoModel;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.gson.Gson;
import jakarta.persistence.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.util.ReflectionUtils;

import java.io.FileWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.*;
import java.util.logging.Filter;

public class PegarDadosModel {

    List<TabelaChaveId> tabelasChaveId = new ArrayList<>();
    List<CamposDaTabela> camposDaTabelaList = new ArrayList<>();
    List<CamposJoin> camposJoinList = new ArrayList<>();
    List<TabelasJoin> tabelasJoinList = new ArrayList<>();

    int pNivel = 0;
    String mChaveId = "";

    DadosParaConexaoModel dadosParaConexaoModel = new DadosParaConexaoModel();

    public FiltrosModel fPegarFiltros(Class<?> targetClass, ParametrosDados parametrosDados
            , DadosExtrasParaComandoSql dadosExtrasParaComandoSql) {

        if (dadosExtrasParaComandoSql == null) {
            dadosExtrasParaComandoSql = new DadosExtrasParaComandoSql();
        }


        SqlJoinBuilderApp sqlJoinBuilderApp = new SqlJoinBuilderApp();
        String mComando = sqlJoinBuilderApp.buildSelectWithAllJoins("root",targetClass);
                System.out.println("comando 53 " + mComando);
        this.camposJoinList = sqlJoinBuilderApp.camposJoinsList;
//        System.out.println(mComando);

        scanFields(targetClass, new HashSet<>(), targetClass.getName());

        ValidarCamposSelecionados validarCamposSelecionados = new ValidarCamposSelecionados();



        parametrosDados.setFilterFields(validarCamposSelecionados.validarCamposSelecionados(camposDaTabelaList, parametrosDados.getFilterFields()));

        this.fVerCamposOrder(parametrosDados);
        if (parametrosDados.getOrderFields()!=null && parametrosDados.getOrderFields().size()>0) {
            parametrosDados.setFilterFields(validarCamposSelecionados.validarCamposSelecionados(camposDaTabelaList, parametrosDados.getFilterFields()));
        }
        if (parametrosDados.getFilterFields()==null || parametrosDados.getFilterFields().size()<1) {
            parametrosDados.setFilterFields(validarCamposSelecionados.validarCamposSelecionados(camposDaTabelaList, parametrosDados.getFilterFields()));

        }

        FiltrosModel filtrosModel = new FiltrosModel();
//        String caminhoRelacionamento = "";
        //      String atributoFiltro = "";
//        String valorFiltro =  "";


        GerarSqlJpa gerarSqlJpa = new GerarSqlJpa();
        gerarSqlJpa.bancoDadosPadrao = parametrosDados.getBancoPadrao();


        String mFiltrosDiretos = gerarSqlJpa.buildComfiltrosNovo( targetClass,camposJoinList, fFiltrosGenericosParaComtipo(parametrosDados));

//            gerarSqlJpa.buildComfiltros(targetClass,
        //              fFiltrosGenericosParaComtipo(parametrosDados));


        fAdicionarFieldsJoins(parametrosDados);


//        String mFiltrosDiretos = "";

/*        public static CadrelpadCabDTO fCamposDoObjeto(Class<?> pClassEntra,
                ParametrosDados parametrosDados
*/


        filtrosModel.setCamposParaSelect(new MontarSelect().montarSelect(parametrosDados.getFilterFields()));

        filtrosModel.setCamposParaSelect(
                filtrosModel.getCamposParaSelect() +
                        fAdicionarSeparadoPor(parametrosDados));
        String mInnerJoin = fAdicionarJoins(parametrosDados.getFilterFields());

/*
        for (TabelasJoin tabelasJoin : tabelasJoinList) {
            mInnerJoin += tabelasJoin.getSql();

        }
*/

        fVerJoins(parametrosDados.getFilterFields());

        filtrosModel.setComandoSql("select " + filtrosModel.getCamposParaSelect() + " from " + tabelasChaveId.get(0).getNomeTabela() + " root " + mInnerJoin + " where 1=1 " + mFiltrosDiretos);

//        filtrosModel.setComandoSql(filtrosModel.getComandoSql() +" where 1=1 "+ sqlNativo);
        filtrosModel.setComandoCount("select count(*) from (" + filtrosModel.getComandoSql() + " ) tt1 ");


        if (parametrosDados.getOrderFields() != null) {
            String mOrdem = "";
            for (OrderFields orderField : parametrosDados.getOrderFields()) {
                mOrdem += (mOrdem.length() > 0 ? "," : "") + fCampoOrdem(camposDaTabelaList, orderField);

            }

            mOrdem = (mOrdem.length() > 0 ? " order by " : "") + mOrdem;

            filtrosModel.setOrder(mOrdem);
            filtrosModel.setComandoSql(filtrosModel.getComandoSql() + " " + mOrdem);
        }
        return filtrosModel;

    }


    private void fAdicionarFieldsJoins(ParametrosDados parametrosDados) {

        for (CamposJoin camposJoin : camposJoinList) {

            if (camposJoin.getNivel() == 0) {

                String mNomeCampo = camposJoin.getCampoPai();
                int mIndexVirg = mNomeCampo.indexOf(".");
                if (mIndexVirg > -1) {
                    mNomeCampo = mNomeCampo.substring(mIndexVirg + 1, mNomeCampo.length());
                }

                TipoDoCampoModel tipoDoCampoModel = this.fCampoFilterFieldsExiste(parametrosDados, mNomeCampo);
                if (!tipoDoCampoModel.isExiste()) {

                    FilterFields filterFields = new FilterFields();
                    filterFields.setFieldName(mNomeCampo);
                    filterFields.setFieldApelido(mNomeCampo);
                    filterFields.setNomeCampoNovo(mNomeCampo);
                    filterFields.setTabela("root");
                    filterFields.setTabelaAlias("root");
                    parametrosDados.getFilterFields().add(filterFields);

                }
            }
        }

    }


    private String fAdicionarSeparadoPor(ParametrosDados parametrosDados) {

        if (parametrosDados.getSeparadoPor() != null && parametrosDados.getSeparadoPor().length() > 1) {
            TipoDoCampoModel tipoDoCampoModel = this.fCampoExiste(this.camposDaTabelaList, parametrosDados.getSeparadoPor());
            if (tipoDoCampoModel.isExiste()) {
                fAdicionarCasoNaoExite(parametrosDados, (parametrosDados.getSeparadoPor().replace(tipoDoCampoModel.getNomeDoCampoApelido(),tipoDoCampoModel.getNomeDoCampo())));
                return "," + tipoDoCampoModel.getNomeDoCampo() + " as separado_por ";
            }
        }
        return ", ' ' as separado_por";
    }

    // inicio
    private void fAdicionarCasoNaoExite(ParametrosDados parametrosDados, String pNomeCampo) {


        TipoDoCampoModel tipoDoCampoModel = this.fCampoFilterFieldsExiste(parametrosDados, pNomeCampo);
        if (!tipoDoCampoModel.isExiste()) {
            FilterFields filterFields = new FilterFields();
            filterFields.setFieldName(pNomeCampo);
            filterFields.setFieldApelido(pNomeCampo);
            filterFields.setNomeCampoNovo(pNomeCampo);
            filterFields.setTabelaAlias((pNomeCampo.indexOf(".")>-1 ? pNomeCampo.substring(0,pNomeCampo.indexOf(".")) : "").toLowerCase());
            filterFields.setTabela((pNomeCampo.indexOf(".")>-1 ? pNomeCampo.substring(0,pNomeCampo.indexOf(".")) : "").toLowerCase());
            parametrosDados.getFilterFields().add(filterFields);

        }
    }


    // termino


    private void fVerJoins(List<FilterFields> filterFieldsList) {
        for (FilterFields filterFields : filterFieldsList) {
            int mIndex = filterFields.getFieldApelido().indexOf(".");
            if (mIndex > 0) {
                String mTabela = filterFields.getFieldApelido().substring(0, mIndex);
                if (!fExisteTabelaJoin(mTabela)) {

                    // adicionar tabelas joins

                    if (camposJoinList != null) {
                        CamposJoin camposJoin = camposJoinList.stream()
                                .filter(camposJoins -> mTabela.equals(camposJoins.getTabelaPai()))
                                .findAny()
                                .orElse(null);
                        if (camposJoin != null) {
                            TabelasJoin tabelasJoin = new TabelasJoin();
                            tabelasJoin.setTabela(mTabela);
                            tabelasJoin.setSql(" inner join " + mTabela + " on (" + camposJoin.getTabelaPai() + "." + camposJoin.getCampoPai() + " = root." + camposJoin.getCampoFilho() + ")");
                            tabelasJoinList.add(tabelasJoin);
                        }
                    }


                    // adicionar tabelas joins

                }
            }

        }

    }

// inicio

    private boolean fExisteTabelaJoin(String pNomeTabela) {


        if (tabelasJoinList != null) {
            TabelasJoin tabelas = tabelasJoinList.stream()
                    .filter(tabela -> pNomeTabela.equals(tabela.getTabela()))
                    .findAny()
                    .orElse(null);
            if (tabelas != null) {
                return true;
            }
        }
        return false;
    }


// termino


    private void fVerCamposOrder(ParametrosDados parametrosDados) {
        if (parametrosDados.getOrderFields() != null) {
            for (OrderFields orderField : parametrosDados.getOrderFields()) {
                if (!this.fExisteFieldsFields(parametrosDados.getFilterFields(), orderField.getFieldApelido())) {
                    FilterFields filterFields = new FilterFields();
                    filterFields.setFieldApelido(orderField.getFieldApelido());
                    parametrosDados.getFilterFields().add(filterFields);
//                    fAdicionarCasoNaoExite(parametrosDados, tipoDoCampoModel.getNomeDoCampo());


                }
            }
        }


    }


    private boolean fExisteFieldsFields(List<FilterFields> filterFieldsList, String pNomeCampo) {


        if (filterFieldsList != null) {
            FilterFields campos = filterFieldsList.stream()
                    .filter(campo -> pNomeCampo.equals(campo.getFieldApelido()))
                    .findAny()
                    .orElse(null);
            if (campos != null) {
                return true;
            }
        }
        return false;
    }


    public List<NomeDoArquivoGeradoResponse> fPlanilha(Class<?> pClassEntra,
                                                       ParametrosDados parametrosDados
            , DadosExtrasParaComandoSql dadosExtrasParaComandoSql
            , DadosParaConexaoModel dadosParaConexaoModel) {

        try {
            this.dadosParaConexaoModel = dadosParaConexaoModel;
            parametrosDados.setfAcionarJoins(true);

            parametrosDados.setTipoRelatorio("csv");
            parametrosDados.setTituloRelatorio(parametrosDados.getTituloRelatorio() != null
                    && parametrosDados.getTipoRelatorio().length() > 1 ? parametrosDados.getTituloRelatorio()
                    : "Planilha");

            if (parametrosDados.getNomeRelatorio() == null || parametrosDados.getNomeRelatorio().length() < 1) {
                parametrosDados.setNomeRelatorio("planilha");
            }

//        PegarDadosModel pegarDadosModel = new PegarDadosModel();
            FiltrosModel filtrosModel = null;
            filtrosModel = fPegarFiltros(pClassEntra, parametrosDados, null);
            parametrosDados.setDefinicoesDosCamposModelList(this.camposDaTabelaList);


            if ((parametrosDados.getFilterFields() == null || parametrosDados.getFilterFields().size() < 1)) {
                List<FilterFields> filterFieldsList = new ArrayList<>();
                if (filtrosModel.getCamposDefaultParaRelatorioList() != null
                        && filtrosModel.getCamposDefaultParaRelatorioList().size() > 0) {

                    for (int i = 0; i < filtrosModel.getCamposDefaultParaRelatorioList().size(); i++) {
                        FilterFields filterFields = new FilterFields();
                        filterFields.setFieldApelido(filtrosModel.getCamposDefaultParaRelatorioList().get(i).getNomeCampoApelido());
                        filterFields.setFieldName(filtrosModel.getCamposDefaultParaRelatorioList().get(i).getNomeCampoOriginal());
                        filterFields.setTamanho(0.00);
                        filterFieldsList.add(filterFields);
                    }
                } else {
                    for (int i = 0; i < filtrosModel.getDefinicoesDosCampos().size(); i++) {
                        if (!filtrosModel.getDefinicoesDosCampos().get(i).isCalculado() &&
                                ((filtrosModel.getDefinicoesDosCampos().get(i).getNivel() < 1) ||
                                        (filtrosModel.getDefinicoesDosCampos().get(i).isOneToOne()
                                                && filtrosModel.getDefinicoesDosCampos().get(i).getNivel() == 1))) {


                            FilterFields filterFields = new FilterFields();
                            filterFields.setFieldApelido(
                                    (filtrosModel.getDefinicoesDosCampos().get(i).getNovoNome() != null &&
                                            filtrosModel.getDefinicoesDosCampos().get(i).getNovoNome().length() > 0 ?
                                            filtrosModel.getDefinicoesDosCampos().get(i).getNovoNome() : filtrosModel.getDefinicoesDosCampos().get(i).getNomeCampoApelido()));

                            filterFields.setTamanho(0.0);


                            filterFieldsList.add(filterFields);
                        }
                    }


                }


                parametrosDados.setFilterFields(filterFieldsList);
                filtrosModel = fPegarFiltros(pClassEntra, parametrosDados, null);


            }

            filtrosModel.setmFrom(" from (" + filtrosModel.getComandoSql() + ") t55");


            DadosPlanilha dadosPlanilha;
            if (dadosParaConexaoModel.getDbeUrl().contains("oracle")) {
                dadosPlanilha = DadosParaPlanilhaOracle.CamposParaPlaninhaOracle(
                        this.camposDaTabelaList, parametrosDados.getFilterFields(),
                        pClassEntra.getAnnotation(Table.class).name()
                        , filtrosModel.getmFrom()
                        , parametrosDados.getUserNameOrigem()
                );

            } else {
                dadosPlanilha = DadosParaPlanilhaMySql.CamposParaPlaninhaMySql(
                        this.camposDaTabelaList, parametrosDados.getFilterFields(),
                        pClassEntra.getAnnotation(Table.class).name()
                        , filtrosModel.getmFrom()
                        , parametrosDados.getUserNameOrigem()
                );
            }


            dadosPlanilha.setComandoSql(dadosPlanilha.getComandoSql().replace(pClassEntra.getAnnotation(Table.class).name().toString() + ".", ""));
            filtrosModel.setDadosParaPlanilha(dadosPlanilha.getComandoSql());


            String mPastaRelatorio = System.getProperty("user.dir")
                    + System.getProperty("file.separator") + "RELATORIO" + System.getProperty("file.separator");

            Biblioteca.fPastaExiste(mPastaRelatorio);

            String mNomeArqCsv = Biblioteca.fNomeVago(mPastaRelatorio + parametrosDados.getNomeRelatorio() + "." + parametrosDados.getTipoRelatorio());

            List<NomeDoArquivoGeradoResponse> nomeDoArquivoGeradoResponseList =
                    new ArrayList<>();

            NomeDoArquivoGeradoResponse nomeDoArquivoGeradoResponse = new NomeDoArquivoGeradoResponse();
            nomeDoArquivoGeradoResponse.setNomeDoArquivoGerado(mNomeArqCsv);
            nomeDoArquivoGeradoResponseList.add(nomeDoArquivoGeradoResponse);


            // segunda fase

            Connection conn = null;

//            System.out.println("url " + dadosParaConexaoModel.getDbeUrl());
//            System.out.println("usuario " + dadosParaConexaoModel.getDbeUsuario());
//            System.out.println("senha  " + dadosParaConexaoModel.getDbeSenha());

            if (dadosParaConexaoModel.getDbeUrl().indexOf("mysql") > 0) {
                fGerarMySqlPorSqlResult(dadosParaConexaoModel, dadosPlanilha.getComandoSql(), mNomeArqCsv);

/*
                    Class.forName("com.mysql.jdbc.Driver");
                conn = DriverManager.getConnection(dadosParaConexaoModel.getDbeUrl(),
                        dadosParaConexaoModel.getDbeUsuario(), dadosParaConexaoModel.getDbeSenha());

                String mArquivoScript = Biblioteca.fNomeVago(mPastaRelatorio + "script.sql");




                FileWriter writer = new FileWriter(mArquivoScript);

                writer.write(dadosPlanilha.getComandoSql());
                writer.close();



                String mComando = "mysql -h " + Biblioteca.fPegarHostNameMysql(dadosParaConexaoModel.getDbeUrl()) + " -u " + dadosParaConexaoModel.getDbeUsuario()
                        + " -p" + dadosParaConexaoModel.getDbeSenha() + " " + dadosParaConexaoModel.getDbeDatabase()
                        + " -sN < "+mArquivoScript+" > " + mNomeArqCsv;

                RespostaComMensagemResponse respostaComMensagemResponse = new RespostaComMensagemResponse();
                boolean mResposta = fExecutarSqlLdrEsperando(mComando, respostaComMensagemResponse);

                Biblioteca.fDeletarArquivo(mArquivoScript);

                if (!respostaComMensagemResponse.isOk()) {
                    System.out.println(respostaComMensagemResponse.getMensagemErro());


                }
*/

            } else {
                Class.forName("oracle.jdbc.driver.OracleDriver");
                conn = DriverManager.getConnection(dadosParaConexaoModel.getDbeUrl(),
                        dadosParaConexaoModel.getDbeUsuario(), dadosParaConexaoModel.getDbeSenha());

                String arquivoSQL = Biblioteca.fNomeVago(mPastaRelatorio + "gerar_arquivo.sql");


                FileWriter writer = new FileWriter(arquivoSQL);
                writer.write("SET TERMOUT OFF\n");
                writer.write("SET FEEDBACK OFF\n");
                writer.write("SET HEADING OFF\n");
                writer.write("SET LINESIZE 32767\n");
                writer.write("SET PAGESIZE 0;\n");
                writer.write("SET TRIMSPOOL ON\n");
                writer.write("SPOOL " + mNomeArqCsv + "\n");
                writer.write(filtrosModel.getComandoSql() + ";\n");
                writer.write("SPOOL OFF\n");
                writer.write("exit;\n");
                writer.close();


                fImportarDiretamenteNoOracleAguardar(mNomeArqCsv, arquivoSQL);


            }


            return nomeDoArquivoGeradoResponseList;
        } catch (Exception ex) {
            System.out.println("erro ex " + ex.getMessage());
            return null;
        }

        // termino segunda fase


    }

    private boolean fGerarMySqlPorSqlResult(DadosParaConexaoModel dadosParaConexaoModel, String pComandoSql, String
            pNomeSaida) {

        try {

            FileWriter writer = new FileWriter(pNomeSaida);


            Connection conn = null;

            conn = DriverManager.getConnection(dadosParaConexaoModel.getDbeUrl(),
                    dadosParaConexaoModel.getDbeUsuario(), dadosParaConexaoModel.getDbeSenha());


            Statement stmt = (Statement) conn.createStatement();
            ResultSet rs = stmt.executeQuery(pComandoSql);

            while (rs.next()) {
                writer.write(rs.getString("linha") + "\n");
            }
            rs.close();
            stmt.close();

            writer.close();
            conn.close();
            return true;


        } catch (Exception ex) {
            return false;
        }


    }

// gerar mysql termino

// executar oracle inicio


    private boolean fImportarDiretamenteNoOracleAguardar(String pNomeSaida, String pArqSql) {

        boolean mResposta = true;
        String mComando = "";
        int posArroba = dadosParaConexaoModel.getDbeUrl().indexOf("@");
        if (posArroba > -1) {
            mComando = dadosParaConexaoModel.getDbeUrl().substring(posArroba, dadosParaConexaoModel.getDbeUrl().length());
        }


        mComando = "sqlplus.exe " + dadosParaConexaoModel.getDbeUsuario()
                + "/" + dadosParaConexaoModel.getDbeSenha() +
                Biblioteca.fPegarServiceNameOracle(dadosParaConexaoModel.getDbeUrl())
                + " "
                + "@" + pArqSql;


        RespostaComMensagemResponse respostaComMensagemResponse = new RespostaComMensagemResponse();
        mResposta = fExecutarSqlLdrEsperando(mComando, respostaComMensagemResponse);

        if (!respostaComMensagemResponse.isOk()) {
            System.out.println(respostaComMensagemResponse.getMensagemErro());


        }


        return mResposta;
    }


    public boolean fExecutarSqlLdrEsperando(String pComando, RespostaComMensagemResponse
            respostaComMensagemResponse) {
        respostaComMensagemResponse.setOk(true);
        pComando = pComando.replace("\\", "/");
        try {
            String[] executeCmd = {"cmd ", "/c", "\"" + pComando + "\""};

            final ProcessBuilder pb = new ProcessBuilder(Arrays.asList(executeCmd));
            final Process p;

            p = pb.start();
            int processComplete = p.waitFor();

            if (processComplete == 0) {

            }

        } catch (Exception e) {
            respostaComMensagemResponse.setOk(false);
            respostaComMensagemResponse.setMensagemErro(e.getMessage());
            return false;
        }
        return true;

    }

    public List<NomeDoArquivoGeradoResponse> fRelatorio(Class<?> pClassEntra,
                                                        ParametrosDados parametrosDados
            , DadosExtrasParaComandoSql dadosExtrasParaComandoSql
            , DadosDaEmpresaParaRelatorios dadosDaEmpresaParaRelatorios
            , DadosParaConexaoModel dadosParaConexaoModel

    ) {
        this.dadosParaConexaoModel = dadosParaConexaoModel;
        parametrosDados.setfAcionarJoins(true);

        parametrosDados.setTipoRelatorio("pdf");
        parametrosDados.setTituloRelatorio(parametrosDados.getTituloRelatorio() != null
                && parametrosDados.getTipoRelatorio().length() > 1 ? parametrosDados.getTituloRelatorio()
                : "relatorio.jrxml");

        if (parametrosDados.getNomeRelatorio() == null || parametrosDados.getNomeRelatorio().length() < 1) {
            parametrosDados.setNomeRelatorio("relatorio.jrxml");
        }

        FiltrosModel filtrosModel = null;
        filtrosModel = fPegarFiltros(pClassEntra, parametrosDados, null);
        parametrosDados.setDefinicoesDosCamposModelList(this.camposDaTabelaList);


        if ((parametrosDados.getFilterFields() == null || parametrosDados.getFilterFields().size() < 1)) {
            List<FilterFields> filterFieldsList = new ArrayList<>();
            if (filtrosModel.getCamposDefaultParaRelatorioList() != null
                    && filtrosModel.getCamposDefaultParaRelatorioList().size() > 0) {

                for (int i = 0; i < filtrosModel.getCamposDefaultParaRelatorioList().size(); i++) {
                    FilterFields filterFields = new FilterFields();
                    filterFields.setFieldApelido(filtrosModel.getCamposDefaultParaRelatorioList().get(i).getNomeCampoApelido());
                    filterFields.setFieldName(filtrosModel.getCamposDefaultParaRelatorioList().get(i).getNomeCampoOriginal());
                    filterFields.setTamanho(0.0);


                    filterFieldsList.add(filterFields);
                }
            } else {
                for (int i = 0; i < filtrosModel.getDefinicoesDosCampos().size(); i++) {
                    if (!filtrosModel.getDefinicoesDosCampos().get(i).isCalculado() &&
                            ((filtrosModel.getDefinicoesDosCampos().get(i).getNivel() < 1) ||
                                    (filtrosModel.getDefinicoesDosCampos().get(i).isOneToOne()
                                            && filtrosModel.getDefinicoesDosCampos().get(i).getNivel() == 1))) {


                        FilterFields filterFields = new FilterFields();
                        filterFields.setFieldApelido(
                                (filtrosModel.getDefinicoesDosCampos().get(i).getNovoNome() != null &&
                                        filtrosModel.getDefinicoesDosCampos().get(i).getNovoNome().length() > 0 ?
                                        filtrosModel.getDefinicoesDosCampos().get(i).getNovoNome() : filtrosModel.getDefinicoesDosCampos().get(i).getNomeCampoApelido()));
                        filterFields.setTamanho(0.0);


                        filterFieldsList.add(filterFields);
                    }
                }


            }
/*
            FilterFields filterFields = new FilterFields();
            filterFields.setFieldApelido("separadoPor");

            filterFields.setTamanho(0.0);

            parametrosDados.setFilterFields(filterFieldsList);

 */
            filtrosModel = fPegarFiltros(pClassEntra, parametrosDados, null);


        }


        /*
        filtrosModel.setComandoSql("select t4.* from ("
                + filtrosModel.getComandoSql() + " ) t4 where 1=1 "
                + filtrosModel.getFiltrosDiretos()
                + filtrosModel.getFiltrosIndiretos());


        if (filtrosModel.getOrder() != null) {
            filtrosModel.setComandoSql(filtrosModel.getComandoSql() + filtrosModel.getOrder());
        }
*/

        filtrosModel.setmFrom(" from (" + filtrosModel.getComandoSql() + ") t55");


        DadosPlanilha dadosPlanilha = MetodosStaticos.CamposParaRelatorio(
                this.camposDaTabelaList, parametrosDados.getFilterFields(),
                pClassEntra.getAnnotation(Table.class).name()
                , filtrosModel.getmFrom()
                , parametrosDados.getUserNameOrigem()
        );

        dadosPlanilha.setComandoSql(dadosPlanilha.getComandoSql().replace(pClassEntra.getAnnotation(Table.class).name().toString() + ".", ""));
        filtrosModel.setDadosParaPlanilha(dadosPlanilha.getComandoSql());
        GerarRelatorioJsonFileJasper gerarRelatorioJasper = new GerarRelatorioJsonFileJasper();


        parametrosDados.setComandoParaRelatoriosEPlanilhaSql(dadosPlanilha.getComandoSql());


        List<NomeDoArquivoGeradoResponse> nomeDoArquivoGeradoResponseList =
                new ArrayList<>();


        NomeDoArquivoGeradoResponse nomeDoArquivoGeradoResponse = new NomeDoArquivoGeradoResponse();

        String mNomeDoArquivo = parametrosDados.getNomeRelatorio();
        nomeDoArquivoGeradoResponse.setNomeDoArquivoGerado(mNomeDoArquivo);
        nomeDoArquivoGeradoResponseList.add(nomeDoArquivoGeradoResponse);


        nomeDoArquivoGeradoResponseList =
                gerarRelatorioJasper.fGerarRelatorio(parametrosDados, null
                        , dadosDaEmpresaParaRelatorios
                        , dadosParaConexaoModel

                );


        return nomeDoArquivoGeradoResponseList;

    }

    private static String getAlias(String name) {
        return name.replaceAll("[^a-zA-Z0-9]", "").toLowerCase() ;
    }

    public void scanFields(Class<?> clazz, Set<Class<?>> visited, String className) {
        // Prevent infinite loops if entities have bidirectional relationships


        if (clazz == null || visited.contains(clazz) || clazz.getName().startsWith("java.")) {
            return;
        }

        visited.add(clazz);

//        System.out.println("\n=== Inspecting Class: " + clazz.getSimpleName() + " ===");

        if (clazz.isAnnotationPresent(Table.class)) {

            Table table = clazz.getAnnotation(Table.class);
            if (!table.name().isEmpty()) {
                if (tabelasChaveId.size() < pNivel + 1) {
                    tabelasChaveId.add(new TabelaChaveId(table.name(),getAlias(className), getAlias(className), mChaveId));
                } else {
                    tabelasChaveId.get(pNivel).setNomeTabela(table.name());
                    tabelasChaveId.get(pNivel).setNomeTabelaField(getAlias(className));
                    tabelasChaveId.get(pNivel).setNomeTabelaAlias(getAlias(className));
                    tabelasChaveId.get(pNivel).setChaveId(mChaveId);
                }

            }

        }


//        String[] tabelas = new String[1];


        // 1. Spring's ReflectionUtils extracts all fields from this class and its superclasses
        ReflectionUtils.doWithFields(clazz, field -> {


            // Check if it has @JsonIgnore just to prove we are ignoring the restriction
            String annotationStatus = field.isAnnotationPresent(JsonIgnore.class) ? " [@JsonIgnore Bypassed]" : "";
//            System.out.println(" - Field: " + field.getName() + " (Type: " + field.getType().getSimpleName() + ")" + annotationStatus + " nivel " + pNivel);

            // 2. Check if the field is a Collection holding a child entity (e.g., List<Product>)

//            System.out.println("is primitive " + field.getType().isPrimitive());
//            System.out.println("get name " + field.getType().getName());
//            System.out.println("get type name " + field.getType().getName());


            if (Collection.class.isAssignableFrom(field.getType()) && !field.getType().equals(Byte[].class)
                    && !field.getType().equals(byte[].class)) {
                if (field.getGenericType() instanceof ParameterizedType parameterizedType) {
                    Class<?> actualChildClass = (Class<?>) parameterizedType.getActualTypeArguments()[0];

                    // Recursive call to scan the child/relationship class fields


                    pNivel++;
                    scanFields(actualChildClass, visited, field.getName() );
                    pNivel--;
                    //                  tabelas.remove(pNivel);
                }

            }
            // 3. Optional: Check if the field is a direct single child entity object (not a primitive/wrapper/string)
            else if (!field.getType().isPrimitive()
                    && !field.getType().getName().contains("byte")
                    && !field.getType().getName().contains("Byte")
                    && !field.getType().getName().equals("[B")
                    && !field.getType().getName().startsWith("java.")) {


                pNivel++;
                scanFields(field.getType(), visited, field.getName());
                pNivel--;

            } else {
                fSetarDadosDaTabela(field);
            }
        });

        if (clazz.isAnnotationPresent(Table.class)) {

            Table table = clazz.getAnnotation(Table.class);

            if (!table.name().isEmpty()) {
                if (tabelasChaveId.size() < pNivel + 1) {
                    tabelasChaveId.add(new TabelaChaveId(table.name(), className, className, mChaveId));
                } else {
                    tabelasChaveId.get(pNivel).setNomeTabela(table.name());
                    tabelasChaveId.get(pNivel).setNomeTabelaField(className);
                    tabelasChaveId.get(pNivel).setNomeTabelaAlias(className);
                    tabelasChaveId.get(pNivel).setChaveId(mChaveId);
                }

            }

        }

    }


    private static String getTableName(Class<?> clazz) {
        if (clazz.isAnnotationPresent(Table.class)) {
            Table table = clazz.getAnnotation(Table.class);
            String catalog = table.catalog();
            String name = table.name();
            return catalog.isEmpty() ? name : catalog + "." + name;
        }
        return clazz.getSimpleName().toLowerCase();
    }

    private static String getRelationshipType(Field field) {
        if (field.isAnnotationPresent(ManyToOne.class)) return "MANY_TO_ONE";
        if (field.isAnnotationPresent(OneToOne.class)) return "ONE_TO_ONE";
        return "UNKNOWN";
    }

    private void fAdicionarJoinsNovo(Class<?> clazz) {

        String sourceTable = getTableName(clazz);
//        System.out.println("ENTIDADE: " + clazz.getSimpleName() + " (Tabela: " + sourceTable + ")");

        boolean hasJoins = false;

        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(JoinColumn.class)) {
                hasJoins = true;
                JoinColumn joinColumn = field.getAnnotation(JoinColumn.class);
                Class<?> targetClass = field.getType();
                String targetTable = getTableName(targetClass);

                String relType = getRelationshipType(field);
                String fkColumn = joinColumn.name();
                String refColumn = joinColumn.referencedColumnName();

                //System.out.println("  └── [JOIN DIRETO]");
//                System.out.println("      Tipo: " + relType);
//                System.out.println("      Atributo: " + field.getName());
//                System.out.println("      SQL Join: " + sourceTable + "." + fkColumn + " = " + targetTable + "." + refColumn);
            } else if (field.isAnnotationPresent(OneToOne.class)) {
                OneToOne oneToOne = field.getAnnotation(OneToOne.class);
                if (!oneToOne.mappedBy().isEmpty()) {
                    hasJoins = true;
                    Class<?> targetClass = field.getType();
                    String targetTable = getTableName(targetClass);

//                    System.out.println("  └── [JOIN BIDIRECIONAL]");
                    //                  System.out.println("      Tipo: ONE_TO_ONE (mapeado por: " + oneToOne.mappedBy() + ")");
//                    System.out.println("      Atributo: " + field.getName());
//                    System.out.println("      Tabela Relacionada: " + targetTable);
                }
            }
        }
/*
        if (!hasJoins) {
            System.out.println("  └── Sem relacionamentos de JOIN diretos declarados nesta entidade.");
        }
*/
        System.out.println();
    }


    private CamposJoin fPreencherCondicoesOneToOne(Field field) {
        CamposJoin camposJoin = new CamposJoin();

        try {
            Class<?> nextClass = getTargetClass(field);
            String mappedByVal = field.getAnnotation(OneToOne.class).mappedBy();
            Field mappedField = nextClass.getDeclaredField(mappedByVal);

            if (mappedField.isAnnotationPresent(JoinColumn.class)) {
                JoinColumn jc = mappedField.getAnnotation(JoinColumn.class);
                camposJoin.setCampoFilho(jc.name()); // Chave estrangeira física na tabela filha (ex: CID_ID_LOC)
                camposJoin.setCampoPai(jc.referencedColumnName().isEmpty() ? getPkColumnName(nextClass)
                        : jc.referencedColumnName());
            }

        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }

        return camposJoin;

    }

    private String getPkColumnName(Class<?> clazz) {
        for (Field f : clazz.getDeclaredFields()) {
            if (f.isAnnotationPresent(Id.class) && f.isAnnotationPresent(Column.class)) {
                return f.getAnnotation(Column.class).name();
            }
        }
        return "ID";
    }

    private Class<?> getTargetClass(Field field) {
        if (java.util.Collection.class.isAssignableFrom(field.getType())) {
            ParameterizedType pt = (ParameterizedType) field.getGenericType();
            return (Class<?>) pt.getActualTypeArguments()[0];
        }
        return field.getType();
    }


    private void fVerTipoJoins(Field field, CamposJoin camposJoin) {
        camposJoin.seteOnetoOne(field.isAnnotationPresent(OneToOne.class));
        camposJoin.seteManytoMany(field.isAnnotationPresent(ManyToMany.class));
        camposJoin.seteManytoOne(field.isAnnotationPresent(ManyToOne.class));
        camposJoin.seteOnetoMany(field.isAnnotationPresent(OneToMany.class));
        camposJoin.setTabelaPaiField(field.getName());


    }

    public void fSetarDadosDaTabela(Field field) {

        Column col = field.getAnnotation(Column.class);

        try {
            Gson gson = new Gson();
            DadosDoCampo dadosDoCampo = null;

            try {
                String mDefinicao = (col.columnDefinition()==null || col.columnDefinition().length()<1)
                ? "{ 'descricao':'Nome','definicao':'VARCHAR','tamanhoRelPixel':'50','tamanhoRelFixo':'3','ordemRel':'2','ordemPesqPor':'2','ordemLista':'2','alinha':'C' }"
                        : col.columnDefinition();
                dadosDoCampo = gson.fromJson(mDefinicao, DadosDoCampo.class);

            } catch (Exception e) {

            }
            if (dadosDoCampo == null) {
                dadosDoCampo = new DadosDoCampo();

            }

            DadosTipoDoCampo dadosTipoDoCampo =
                    MetodosStaticos.fAtributosCampos(dadosDoCampo.getDefinicao());

            CamposDaTabela camposDaTabela = new CamposDaTabela();
            camposDaTabela.setNomeCampoApelido(field.getName());
            camposDaTabela.setNomeCampo(col.name());
            camposDaTabela.setNovoNome("");

            List<CamposJoin> camposJoinList1 = new ArrayList<>();
            for (CamposJoin camposJoin : camposJoinList) {
                camposJoinList1.add(camposJoin);


            }

            camposDaTabela.setCamposJoinList(camposJoinList1);

            camposDaTabela.setOneToOne(camposDaTabela.getCamposJoinList() != null
                    && camposDaTabela.getCamposJoinList().size() > 0 && camposDaTabela.getCamposJoinList().get(0).geteOnetoOne());

            camposDaTabela.setOneToMany(camposDaTabela.getCamposJoinList() != null
                    && camposDaTabela.getCamposJoinList().size() > 0 && camposDaTabela.getCamposJoinList().get(0).geteOnetoMany());

            camposDaTabela.setManyToMany(camposDaTabela.getCamposJoinList() != null
                    && camposDaTabela.getCamposJoinList().size() > 0 && camposDaTabela.getCamposJoinList().get(0).geteManytoMany());

            camposDaTabela.setManyToOne(camposDaTabela.getCamposJoinList() != null
                    && camposDaTabela.getCamposJoinList().size() > 0 && camposDaTabela.getCamposJoinList().get(0).geteManytoOne());


            camposDaTabela.seteTransient(field.isAnnotationPresent(Transient.class));
            camposDaTabela.setNomeTabela(tabelasChaveId.get(pNivel).getNomeTabela());


            camposDaTabela.setNovoNome(pNivel < 1 ? camposDaTabela.getNomeCampo() : tabelasChaveId.get(pNivel).getNomeTabelaAlias() + camposDaTabela.getNomeCampo());

            String mNomeCompleto = "";
            for (int i = 1; i <= pNivel; i++) {
                mNomeCompleto += (mNomeCompleto.length()>0 ? "." : "")+ tabelasChaveId.get(i).getNomeTabelaAlias() ;


            }

            camposDaTabela.setNomeTabelaAlias(mNomeCompleto.length()>0 ? mNomeCompleto : "root");
            camposDaTabela.setNomeCompletoCampo(mNomeCompleto+(mNomeCompleto.length()>0 ? "." : "")
                    + camposDaTabela.getNomeCampoApelido());


            camposDaTabela.seteFormula(false);
            camposDaTabela.seteChavePrimaria(field.isAnnotationPresent(Id.class));
            if (field.isAnnotationPresent(Id.class)) {
                mChaveId = col.name();
                tabelasChaveId.get(pNivel).setChaveId(mChaveId);
            }
//            camposDaTabela.setDataType( dadosTipoDoCampo.getmTipo());
            camposDaTabela.setDataType(field.getType().toString());
            camposDaTabela.setTamanho(dadosTipoDoCampo.getpTam());
            camposDaTabela.setQtdDec(dadosTipoDoCampo.getpQtdDec());
            camposDaTabela.setDescricao(dadosDoCampo.getDescricao());
            camposDaTabela.setNivel(pNivel);

            camposDaTabela.setMask(dadosDoCampo.getMask());
            camposDaTabela.setAlinhamento(dadosDoCampo.getAlinha());
            camposDaTabela.setTamRelatorioPerc(dadosDoCampo.getTamanhoPerc());
            camposDaTabela.setTamRelatorioPixel(dadosDoCampo.getTamanhoRelPixel());
            camposDaTabela.setTamRelatorioFixo(dadosDoCampo.getTamanhoPercFixo() == 1);


            camposDaTabela.setAceitaLike(MetodosStaticos.fCampoEString(field.getType().toString()) ? "S" : "N");

            camposDaTabela.setOrdemFieldsFiltros(camposDaTabelaList.size());

            camposDaTabela.setOrdemLista(dadosDoCampo.getOrdemLista());
            camposDaTabela.setOrdemRelatorio(dadosDoCampo.getOrdemRel());
            camposDaTabela.setOrdemPesqPor(dadosDoCampo.getOrdemPesqPor());


            camposDaTabelaList.add(camposDaTabela);

//            camposJoinList.clear();
//            System.out.println("nome do campo ok " + camposDaTabela.getNomeCampo());

        } catch (Exception ex) {
            System.out.println("erro 142" + ex.getMessage());
            return;
        }


    }

    private void fAdicionarCamposCasoNaoExista(String pNomeCampo, String pNomeTabelaReferencia) {
        CamposDaTabela camposDaTabela = new CamposDaTabela();
        camposDaTabela.setNomeCampo(pNomeCampo);
//        camposDaTabela.setNomeCompletoCampo((pNomeTabelaReferencia.length()>0 ? pNomeTabelaReferencia+"." : "")+ pNomeCampo);
        camposDaTabela.setNomeCompletoCampo(pNomeCampo);

        if (!this.fExisteCampoNaLista(camposDaTabelaList, camposDaTabela.getNomeCompletoCampo())) {
            camposDaTabelaList.add(camposDaTabela);
        }
    }


    private String fPegarNomeTabelaDoField(Field field) {


        Class<?> fieldType = field.getType();

        // If the field is a collection (e.g., List<ChildClass>), get the generic type parameter
        if (Collection.class.isAssignableFrom(fieldType)) {
            ParameterizedType stringListType = (ParameterizedType) field.getGenericType();
            fieldType = (Class<?>) stringListType.getActualTypeArguments()[0];
        }

        // Search for the @Table annotation on the target class type
        while (fieldType != null && fieldType != Object.class) {
            if (fieldType.isAnnotationPresent(Table.class)) {
                return fieldType.getAnnotation(Table.class).name();
            }
            fieldType = fieldType.getSuperclass();
        }

        return fieldType != null ? fieldType.getSimpleName() : "Unknown Table";


    }


    private String fPegarNomeTabelaDoFieldCatalog(Field field) {


        Class<?> fieldType = field.getType();

        // If the field is a collection (e.g., List<ChildClass>), get the generic type parameter
        if (Collection.class.isAssignableFrom(fieldType)) {
            ParameterizedType stringListType = (ParameterizedType) field.getGenericType();
            fieldType = (Class<?>) stringListType.getActualTypeArguments()[0];
        }

        // Search for the @Table annotation on the target class type
        while (fieldType != null && fieldType != Object.class) {
            if (fieldType.isAnnotationPresent(Table.class)) {
                return fieldType.getAnnotation(Table.class).catalog();
            }
            fieldType = fieldType.getSuperclass();
        }

        return fieldType != null ? fieldType.getSimpleName() : "Unknown Table";


    }

// nome da chave id

    private String fPegarNomeChaveId(Field field) {


        Class<?> fieldType = field.getType();

        // If the field is a collection (e.g., List<ChildClass>), get the generic type parameter
        if (Collection.class.isAssignableFrom(fieldType)) {
            ParameterizedType stringListType = (ParameterizedType) field.getGenericType();
            fieldType = (Class<?>) stringListType.getActualTypeArguments()[0];
        }

        // Search for the @Table annotation on the target class type
        try {
            while (fieldType != null && fieldType != Object.class) {

                for (Field field2 : fieldType.getDeclaredFields()) {
                    if (field2.isAnnotationPresent(Id.class)) {
                        Column col = field2.getAnnotation(Column.class);
                        return col.name();
//                        return field2.getNomeCampo();
                    }

                }
            }


            return fieldType != null ? fieldType.getSimpleName() : "Unknown Table";
        } catch (Exception e) {
            System.out.println("erro 362 " + e.getMessage());
            return "";
        }

    }

    private String fTabelasPrimarias(List<TabelaChaveId> tabelasChaveId, int pNivel) {
        String mRetorno = "";
        if (pNivel < 1) {
            return "";
        } else {
            for (int i = 1; i <= pNivel; i++) {
                mRetorno += tabelasChaveId.get(i).getNomeTabela() + ",";
            }
        }
        return mRetorno;
    }

    private String fCondicoesPrimarias(List<TabelaChaveId> tabelasChaveId, int pNivel) {
        String mRetorno = "";
        if (pNivel < 1) {
            return "";
        } else {
            for (int i = 1; i <= pNivel; i++) {
                mRetorno += tabelasChaveId.get(i - 1).getNomeTabela() + "." +
                        (i < 2 ? tabelasChaveId.get(i - 1).getChaveId() :
                                tabelasChaveId.get(i - 1).getChaveIdRefer()) + "="
                        + tabelasChaveId.get(i).getNomeTabela() + "." +
                        tabelasChaveId.get(i).getChaveIdRefer();
            }
        }
        return mRetorno + (mRetorno.length() > 1 ? " and " : "");
    }


    private TipoDoCampoModel fCampoExiste(List<CamposDaTabela> camposDaTabelaList, String pNomeCampo) {


        TipoDoCampoModel tipoDoCampoModel = new TipoDoCampoModel();

        if (camposDaTabelaList != null) {
            CamposDaTabela campos = camposDaTabelaList.stream()
                    .filter(campo -> pNomeCampo.toLowerCase().equals(campo.getNomeCompletoCampo().toLowerCase())
                            && campo.geteTransient() == false)
                    .findAny()
                    .orElse(null);
            if (campos != null) {
                tipoDoCampoModel.setExiste(true);
                tipoDoCampoModel.setTipoDoCampo(campos.getDataType());
                tipoDoCampoModel.setNomeDoCampo(campos.getNomeCampo());
                tipoDoCampoModel.setNomeDoCampoApelido(campos.getNomeCampoApelido());

            }
        }
        return tipoDoCampoModel;
    }

    private TipoDoCampoModel fCampoFilterFieldsExiste(ParametrosDados parametrosDados, String pNomeCampo) {

        TipoDoCampoModel tipoDoCampoModel = new TipoDoCampoModel();

        if (parametrosDados.getFilterFields() != null) {
            FilterFields campos = parametrosDados.getFilterFields().stream()
                    .filter(campo -> pNomeCampo.equals(campo.getFieldName()))
                    .findAny()
                    .orElse(null);
            if (campos != null) {
                tipoDoCampoModel.setExiste(true);
            }
        }
        return tipoDoCampoModel;
    }


// inicio

    public <T> Response fDataIntegratyViolationSave(T dadosDoObj, DataIntegrityViolationException exception) {

        Response response = new Response();


        try {
            if (exception.getCause().getCause().toString().indexOf("Duplicate entry") > 0) {
                response.setError("Nome ja Existente! ");
//                        + entity.getRpcForm() + "/" + entity.getRpcNome());
                response.setMessageProgramador(exception.getMessage());
                return response;
            } else if (exception.getCause().getCause().toString().indexOf("Data too long for column") > 0) {
                String mMensagem = exception.getCause().getCause().toString();
                String mNomeCampo = Biblioteca.fPegarPrimeiroValorEntreAspas(mMensagem);

                response.setError(this.fValidarDataTruncate(dadosDoObj, mNomeCampo));


                System.out.println(exception.getMessage());
                //              dadosMelhorarRespostaRetorna.setRespostaProgramador(this.fValidarDataTruncate(dadosDoObj, mNomeCampo));

                return response;

            } else if (exception.getCause().getCause().toString().indexOf("foreign key constraint fails") > 0) {
                DadosMelhorarRespostaEnvia dadosMelhorarRespostaEnvia = new DadosMelhorarRespostaEnvia();

                dadosMelhorarRespostaEnvia.setTexto(exception.getCause().getCause().toString());
                dadosMelhorarRespostaEnvia.setTitulo("Alteracao ou Inclusao");
                dadosMelhorarRespostaEnvia.setDadosId("Chave Id ");
                //+ entity.getRpcId());
//                dadosMelhorarRespostaEnvia.setDadostabela(dadosDoObj);
                dadosMelhorarRespostaEnvia.setTextoDefault("Código do Filho Não Encontrado!");

                DadosMelhorarRespostaRetorna dadosMelhorarRespostaRetorna =
                        fMelhorarRespostaForeingKeyAlterando(dadosMelhorarRespostaEnvia);


                response.setError(dadosMelhorarRespostaRetorna.getResposta());
                response.setMessageProgramador(dadosMelhorarRespostaRetorna.getRespostaProgramador());

                return response;

            }


//            System.out.println("console message " + exception.getMessage());
//            System.out.println("console cause " + exception.getCause());
            response.setError("erro ao gravar cadrelpad");
            response.setMessageProgramador(exception.getMessage());

            return response;


        } catch (
                Exception ex) {


            response.setError("Erro ao trocar schema para: " + ex.getMessage());
            response.setMessageProgramador(exception.getMessage());

            return response;

        }


        // data integration termino

    }

    private <T> String fValidarDataTruncate(T dadosDoObj, String pNomeCampo) {
        String mResposta = "";
        Method method = null;
        Object mValorDoCampo = null;

        String pNomeCampoCommonCase = Biblioteca.fPrimeiraDoGetterESetter(Biblioteca.fRetornaCommomCase(pNomeCampo));
        try {


            method = dadosDoObj.getClass().getMethod(
                    "get" + pNomeCampoCommonCase,
                    null);

            mValorDoCampo = method.invoke(dadosDoObj, null);


        } catch (Exception ex) {
            mValorDoCampo = "Não Capturado";
        }
        Field[] fields = dadosDoObj.getClass().getDeclaredFields();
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
                mResposta = pNomeCampoCommonCase + "/" + dadosDoCampo.getDescricao() + " Valor " + mValorDoCampo
                        + " tamanho " + mValorDoCampo.toString().length()
                        + (mTamanho > 0 ? " - Tamanho Maximo Permitido " + mTamanho : " Maior que o esperado")
                        + ". é invalido!"
                        + " tipo do campo " + fieldType.getTypeName();
                break;
            }
        }
        return mResposta;
    }


    private DadosMelhorarRespostaRetorna fMelhorarRespostaForeingKeyAlterando(DadosMelhorarRespostaEnvia
                                                                                      dadosMelhorarRespostaEnvia) {
        DadosMelhorarRespostaRetorna dadosMelhorarRespostaRetorna = new DadosMelhorarRespostaRetorna();
        dadosMelhorarRespostaRetorna.setResposta(dadosMelhorarRespostaEnvia.getTextoDefault());
        String mResposta = "";

        String mDatabaseTabela = fPegarDatabase(dadosMelhorarRespostaEnvia.getTexto());
        if (mDatabaseTabela.length() < 1) {
            return dadosMelhorarRespostaRetorna;
        }
        String mTab02Pai = fPegarTabela01(dadosMelhorarRespostaEnvia.getTexto());
        if (mTab02Pai.length() < 1) {
            return dadosMelhorarRespostaRetorna;
        }
        String mTab01Filho = fPegarTabela02(dadosMelhorarRespostaEnvia.getTexto());
        if (mTab01Filho.length() < 1) {
            return dadosMelhorarRespostaRetorna;
        }


        String mNomeForeingKey = fPegarNomeForeingKey(dadosMelhorarRespostaEnvia.getTexto());
        if (mNomeForeingKey.length() < 1) {
            return dadosMelhorarRespostaRetorna;
        }

        String[] mTab02PaiCampos = fPegarNomeCampoTab01(dadosMelhorarRespostaEnvia.getTexto());
        if (mTab02PaiCampos.length < 1) {
            return dadosMelhorarRespostaRetorna;
        }

        String[] mTab01FilhoCampos = fPegarNomeCampoTab02(dadosMelhorarRespostaEnvia.getTexto());
        if (mTab01FilhoCampos.length < 1) {
            return dadosMelhorarRespostaRetorna;
        }


//        System.out.println("Database " + mDatabaseTabela);
//        System.out.println("mTab01 " + mTab02Pai);
//        System.out.println("mTab02 " + mTab01Filho);
//        System.out.println("mForeing Key " + mNomeForeingKey);
//        for (int i = 0; i < mTab02PaiCampos.length; i++) {
        //          System.out.println("Campos Tabela 01 " + mTab02PaiCampos[i]);
        //    }

//        for (int i = 0; i < mTab01FilhoCampos.length; i++) {
//            System.out.println("Campos Tabela 02 " + mTab01FilhoCampos[i]);
//        }


        String pNomeCampoCommonCase = Biblioteca.fPrimeiraDoGetterESetter(Biblioteca.fRetornaCommomCase(mTab02PaiCampos[0]));

        mResposta = "Ao gravar na tabela " + mTab02Pai + " Não foi encontrado na tabela " + mTab01Filho + " o filho do campo " + pNomeCampoCommonCase;
/*
        mResposta = fNomeTabela(mTab01Filho) +

                "(" + mTab01Filho + ") " + dadosMelhorarRespostaEnvia.getDadosId() + " Não pode ser " + dadosMelhorarRespostaEnvia.getTitulo()
                + " porque esta sendo usado na " + fNomeTabela(mTab02Pai) + "(" + mTab02Pai + ")";
*/
        dadosMelhorarRespostaRetorna.setResposta(mResposta);

        return dadosMelhorarRespostaRetorna;


    }

    private String fPegarDatabase(String pTexto) {
        String mProcura = "constraint fails (";
        int mPosIni = (pTexto.indexOf(mProcura));
        if (mPosIni < 0) {
            return "";
        } else {
            String mTexto = pTexto.substring(mPosIni + mProcura.length(), pTexto.length());
            int mPosPonto = mTexto.indexOf(".");
            if (mPosPonto < 0) {
                return "";
            }
            mTexto = mTexto.substring(0, mPosPonto).replace("`", "");
            return mTexto;
        }
    }

    private String fPegarNomeForeingKey(String pTexto) {
        String mProcura = "CONSTRAINT";
        int mPosIni = (pTexto.indexOf(mProcura));
        if (mPosIni < 0) {
            return "";
        } else {
            String mTexto = pTexto.substring(mPosIni + mProcura.length(), pTexto.length());
            mProcura = " FOREIGN KEY";
            int mPosPonto = mTexto.indexOf(mProcura);
            if (mPosPonto < 0) {
                return "";
            }
            mTexto = mTexto.substring(0, mPosPonto).replace("`", "");
            return mTexto;
        }
    }


    private String fPegarTabela01(String pTexto) {
        String mProcura = "constraint fails (";
        int mPosIni = (pTexto.indexOf(mProcura));
        if (mPosIni < 0) {
            return "";
        } else {
            String mTexto = pTexto.substring(mPosIni + mProcura.length(), pTexto.length());
            int mPosPonto = mTexto.indexOf(".");
            if (mPosPonto < 0) {
                return "";
            }
            mTexto = mTexto.substring(mPosPonto + 1, mTexto.length());
            int mPosVirg = mTexto.indexOf(",");
            if (mPosVirg < 0) {
                return "";
            }
            mTexto = mTexto.substring(0, mPosVirg - 1).replace("`", "");
            return mTexto;
        }
    }


    private String fPegarTabela02(String pTexto) {
        String mProcura = "REFERENCES ";
        int mPosIni = (pTexto.indexOf(mProcura));
        if (mPosIni < 0) {
            return "";
        } else {
            String mTexto = pTexto.substring(mPosIni + mProcura.length(), pTexto.length());
            int mPosPonto = mTexto.indexOf(" (");
            if (mPosPonto < 0) {
                return "";
            }
            mTexto = mTexto.substring(0, mPosPonto - 1).replace("`", "");
            return mTexto;
        }
    }


    private String[] fPegarNomeCampoTab01(String pTexto) {
        String mProcura = "FOREIGN KEY (";
        int mPosIni = (pTexto.indexOf(mProcura));
        if (mPosIni < 0) {
            return null;
        } else {
            String mTexto = pTexto.substring(mPosIni + mProcura.length(), pTexto.length());
            mProcura = ")";
            int mPosPonto = mTexto.indexOf(mProcura);
            if (mPosPonto < 0) {
                return null;
            }
            mTexto = mTexto.substring(0, mPosPonto).replace("`", "");
            return mTexto.split(",");
/*
            java.sql.SQLIntegrityConstraintViolationException: Cannot delete or update a parent row: a foreign key
            constraint fails (`gw_002cadastro`.`cadclas_pessoas`, CONSTRAINT `cadclas_pessoas_grupo` FOREIGN KEY (`cc_id_grupo`)
            REFERENCES `cadgru_pessoas` (`gp_id`))";
  */
        }
    }

    // FIELDS tab02 inicio
    private String[] fPegarNomeCampoTab02(String pTexto) {
        String mProcura = "REFERENCES ";
        int mPosIni = (pTexto.indexOf(mProcura));
        if (mPosIni < 0) {
            return null;
        } else {
            String mTexto = pTexto.substring(mPosIni + mProcura.length(), pTexto.length());
            mProcura = "(";
            int mPosPonto = mTexto.indexOf(mProcura);
            if (mPosPonto < 0) {
                return null;
            }

            mTexto = mTexto.substring(mPosPonto + 1, mTexto.length());
            mProcura = ")";
            mPosPonto = mTexto.indexOf(mProcura);
            if (mPosPonto < 0) {
                return null;
            }

            mTexto = mTexto.substring(0, mPosPonto).replace("`", "");

            return mTexto.split(",");
        }
    }


    private Response fMelhorarRespostaForeingKeyExcluindo(DadosMelhorarRespostaEnvia dadosMelhorarRespostaEnvia) {
        Response response = new Response();
        DadosMelhorarRespostaRetorna dadosMelhorarRespostaRetorna = new DadosMelhorarRespostaRetorna();
        dadosMelhorarRespostaRetorna.setResposta(dadosMelhorarRespostaEnvia.getTextoDefault());
        String mResposta = "";

        String mDatabaseTabela = fPegarDatabase(dadosMelhorarRespostaEnvia.getTexto());
        if (mDatabaseTabela.length() < 1) {
            response.setError(dadosMelhorarRespostaRetorna.getResposta());
            response.setMessageProgramador(dadosMelhorarRespostaRetorna.getRespostaProgramador());
            return response;
        }
        String mTab02Pai = fPegarTabela01(dadosMelhorarRespostaEnvia.getTexto());
        if (mTab02Pai.length() < 1) {
            response.setError(dadosMelhorarRespostaRetorna.getResposta());
            response.setMessageProgramador(dadosMelhorarRespostaRetorna.getRespostaProgramador());
            return response;
        }
        String mTab01Filho = fPegarTabela02(dadosMelhorarRespostaEnvia.getTexto());
        if (mTab01Filho.length() < 1) {
            response.setError(dadosMelhorarRespostaRetorna.getResposta());
            response.setMessageProgramador(dadosMelhorarRespostaRetorna.getRespostaProgramador());
            return response;
        }


        String mNomeForeingKey = fPegarNomeForeingKey(dadosMelhorarRespostaEnvia.getTexto());
        if (mNomeForeingKey.length() < 1) {
            response.setError(dadosMelhorarRespostaRetorna.getResposta());
            response.setMessageProgramador(dadosMelhorarRespostaRetorna.getRespostaProgramador());
            return response;
        }

        String[] mTab02PaiCampos = fPegarNomeCampoTab01(dadosMelhorarRespostaEnvia.getTexto());
        if (mTab02PaiCampos.length < 1) {
            response.setError(dadosMelhorarRespostaRetorna.getResposta());
            response.setMessageProgramador(dadosMelhorarRespostaRetorna.getRespostaProgramador());
            return response;
        }

        String[] mTab01FilhoCampos = fPegarNomeCampoTab02(dadosMelhorarRespostaEnvia.getTexto());
        if (mTab01FilhoCampos.length < 1) {
            response.setError(dadosMelhorarRespostaRetorna.getResposta());
            response.setMessageProgramador(dadosMelhorarRespostaRetorna.getRespostaProgramador());
            return response;
        }


        System.out.println("Database " + mDatabaseTabela);
        System.out.println("mTab01 " + mTab02Pai);
        System.out.println("mTab02 " + mTab01Filho);
        System.out.println("mForeing Key " + mNomeForeingKey);
        for (int i = 0; i < mTab02PaiCampos.length; i++) {
            System.out.println("Campos Tabela 01 " + mTab02PaiCampos[i]);
        }

        for (int i = 0; i < mTab01FilhoCampos.length; i++) {
            System.out.println("Campos Tabela 02 " + mTab01FilhoCampos[i]);
        }

        mResposta = fNomeTabela(mTab01Filho) +

                "(" + mTab01Filho + ") " + dadosMelhorarRespostaEnvia.getDadosId() + " Não pode ser " + dadosMelhorarRespostaEnvia.getTitulo()
                + " porque esta sendo usado na " + fNomeTabela(mTab02Pai) + "(" + mTab02Pai + ")";

        dadosMelhorarRespostaRetorna.setResposta(mResposta);

        response.setError(dadosMelhorarRespostaRetorna.getResposta());
        response.setMessageProgramador(dadosMelhorarRespostaRetorna.getRespostaProgramador());
        return response;


    }

    private String fNomeTabela(String pNomeTabela) {
        return pNomeTabela;


    }


    public <T> Response fDataIntegratyViolationDelete(T dadosDoObj, DataIntegrityViolationException exception) {

        Response response = new Response();


        try {
            DadosMelhorarRespostaEnvia dadosMelhorarRespostaEnvia = new DadosMelhorarRespostaEnvia();

            dadosMelhorarRespostaEnvia.setTexto(exception.getCause().getCause().toString());
            dadosMelhorarRespostaEnvia.setTitulo("Exclusao de Registros");
            dadosMelhorarRespostaEnvia.setDadosId("Chave Id ");
            dadosMelhorarRespostaEnvia.setTextoDefault("Excluir os Filhos Primeiro!");

            response =
                    fMelhorarRespostaForeingKeyExcluindo(dadosMelhorarRespostaEnvia);


            return response;


        } catch (
                Exception ex) {


            response.setError("Erro ao delear registros: " + ex.getMessage());
            response.setMessageProgramador(exception.getMessage());

            return response;

        }


        // data integration termino

    }


    private void fSalvarEmTexto(ParametrosDados parametrosDados) {
        StringBuilder sb = new StringBuilder();
        for (CamposDaTabela camposDaTabela : camposDaTabelaList) {
            sb.append(camposDaTabela.getNomeCampo()+" completo " + camposDaTabela.getNomeCompletoCampo() + " tabela "+camposDaTabela.getNomeTabela()+"\n" );

        }
        Biblioteca.fSalvarStringBuildtoFile(sb,"c:/sge/relcampos.txt");

    }
    private List<FiltrosGenericosComTipoDoCampo> fFiltrosGenericosParaComtipo(ParametrosDados parametrosDados) {

        this.fSalvarEmTexto(parametrosDados);




        List<FiltrosGenericosComTipoDoCampo> filtrosGenericosList = new ArrayList<>();

        //      String mFiltrosDiretos = "";
        //    String mFiltrosIndiretos = "";
        for (int i = 0; i < parametrosDados.getFiltrosGenericosList().size(); i++) {
            TipoDoCampoModel tipoDoCampoModel = this.fCampoExiste(this.camposDaTabelaList, parametrosDados.getFiltrosGenericosList().get(i).getNomeDoCampo());
            if (tipoDoCampoModel.isExiste()) {
                filtrosGenericosList.add(
                        new FiltrosGenericosComTipoDoCampo(
                                parametrosDados.getFiltrosGenericosList().get(i).getNomeDoCampo()
                                , parametrosDados.getFiltrosGenericosList().get(i).getCondicao()
                                , parametrosDados.getFiltrosGenericosList().get(i).getValor()
                                , parametrosDados.getFiltrosGenericosList().get(i).getGrupoDados()
                                , parametrosDados.getFiltrosGenericosList().get(i).getTipoLigacao()
                                , tipoDoCampoModel.getTipoDoCampo(), tipoDoCampoModel.getNomeDoCampo())
                );
            }
        }


        return filtrosGenericosList;


    }


        public CadrelpadCabDTO fCamposDoObjeto(Class<?> pClassEntra,
                                               ParametrosDados parametrosDados

                , DadosExtrasParaComandoSql dadosExtrasParaComandoSql) {


    //        List<FiltrosGenericosComTipoDoCampo> filtrosGenericosComTipoDoCampoList



            if (this.camposDaTabelaList.size() < 1) {
                scanFields(pClassEntra, new HashSet<>(), pClassEntra.getName());

            }


            List<FiltrosGenericosComTipoDoCampo> filtrosGenericosList =
                    fFiltrosGenericosParaComtipo(parametrosDados);
            GerarSqlJpa gerarSqlJpa = new GerarSqlJpa();
            List<CamposJoin> camposJoinList = new ArrayList<>();
            String mFiltrosDiretos = gerarSqlJpa.buildComfiltrosNovo(pClassEntra,
                    camposJoinList,
                    filtrosGenericosList);


            FiltrosModel filtrosModel = new FiltrosModel();
            filtrosModel.setFiltrosDiretos(mFiltrosDiretos);

            CadrelpadCabDTO cadrelpadCabDTO = new CadrelpadCabDTO();
            Set<CadrelpadCamposDTO> cadrelpadCamposDTOList = new HashSet<>();

            Long mOrdem = 0l;
            CadrelpadCamposDTO cadrelpadCamposDTO = null;
            for (CamposDaTabela definicoesDosCampo : filtrosModel.getDefinicoesDosCampos()) {
                cadrelpadCamposDTO = new CadrelpadCamposDTO();
                mOrdem++;

                cadrelpadCamposDTO.setTfpcOrdem(mOrdem);
                cadrelpadCamposDTO.setTfpcNomeCampo(definicoesDosCampo.getNomeCampo());
                cadrelpadCamposDTO.setTfpcDescricaoOri(definicoesDosCampo.getDescricao());
                cadrelpadCamposDTO.setTfpcOrdemLista((long) definicoesDosCampo.getOrdemLista());
                cadrelpadCamposDTO.setTfpcOrdemPesqpor((long) definicoesDosCampo.getOrdemPesqPor());
                cadrelpadCamposDTO.setTfpcAlign(definicoesDosCampo.getAlinhamento());
                cadrelpadCamposDTO.setTfpcOrdemRel((long) definicoesDosCampo.getOrdemRelatorio());
                cadrelpadCamposDTO.setTfpcOrdemRelResult((long) definicoesDosCampo.getOrdemRelResult());
                cadrelpadCamposDTO.setTfpcOrdemRelResultDesc((long) definicoesDosCampo.getOrdemRelResultDesc());
                cadrelpadCamposDTO.setTfpcOrdemResCons((long) definicoesDosCampo.getOrdemResCons());
                cadrelpadCamposDTO.setTfpcMask(definicoesDosCampo.getMask());
                cadrelpadCamposDTO.setTfpcOrdemResConsDesc((long) definicoesDosCampo.getOrdemResConsDesc());
                cadrelpadCamposDTO.setTfpcQtddec((long) definicoesDosCampo.getQtdDec());
                cadrelpadCamposDTO.setTfpcTamanho((long) definicoesDosCampo.getTamanho());
                cadrelpadCamposDTO.setTfpcTipoCampo(definicoesDosCampo.getDataType());
                cadrelpadCamposDTOList.add(cadrelpadCamposDTO);

            }
            cadrelpadCabDTO.setCadrelpadCampos(cadrelpadCamposDTOList);

            return cadrelpadCabDTO;

        }

    private String fCampoOrdem(List<CamposDaTabela> camposDaTabelaList, OrderFields orderFields) {

        String mRetorno = "";
        TipoDoCampoModel tipoDoCampoModel = new TipoDoCampoModel();

        if (camposDaTabelaList != null) {
            CamposDaTabela campos = camposDaTabelaList.stream()
                    .filter(campo -> orderFields.getFieldApelido().equals(campo.getNomeCompletoCampo())
                            && campo.geteTransient() == false)
                    .findAny()
                    .orElse(null);
            if (campos != null) {
                mRetorno = campos.getNomeCampo() + (orderFields.getDescending() == 1 ? " DESC " : "");
                tipoDoCampoModel.setExiste(true);
                tipoDoCampoModel.setTipoDoCampo(campos.getDataType());
            }
        }
        return mRetorno;
    }

// inicio


    private boolean fExisteCampoNaLista(List<CamposDaTabela> camposDaTabelaList, String pNomeCampo) {

        TipoDoCampoModel tipoDoCampoModel = new TipoDoCampoModel();

        if (camposDaTabelaList != null) {
            CamposDaTabela campos = camposDaTabelaList.stream()
                    .filter(campo -> pNomeCampo.equals(campo.getNomeCampo())
                            && campo.geteTransient() == false)
                    .findAny()
                    .orElse(null);
            if (campos != null) {
                return true;
            }
        }
        return false;
    }

// termino

    private String fAdicionarJoins(List<FilterFields> filterFieldsList) {

        ArrayList<String> tabelas = new ArrayList<>();

        String mRetorno = "";
        for (FilterFields filter : filterFieldsList) {
            if (!tabelas.contains(filter.getTabelaAlias().toLowerCase()) ) {
                mRetorno += (filter.getTabela() == "root" ? "" :
                        fPegarSqlDoJoin( filter.getTabelaAlias().toLowerCase()));
//                fPegarSqlDoJoin(filter.getTabelaAlias()==null ? filter.getTabela() : filter.getTabela() ));
                tabelas.add(filter.getTabelaAlias().toLowerCase());
            }
        }
        return mRetorno;

    }

    private String fPegarSqlDoJoin(String pNomeTabela) {


        if (camposJoinList == null) {
            return "";
        } else {

            CamposJoin joins = camposJoinList.stream()
                    .filter(join -> pNomeTabela.equalsIgnoreCase(fPegarSomenteNomeTabela(join.getTabelaFilho())))
                    .findAny()
                    .orElse(null);
            if (joins != null) {
                return " "+joins.getSql()+" ";
            }
        }
        return "";

    }

    private String fPegarSomenteNomeTabela(String pNomeTabela) {
        int mIndex = pNomeTabela.indexOf(" ");
        pNomeTabela = mIndex > -1 ? pNomeTabela.substring(mIndex+1, pNomeTabela.length()) : pNomeTabela;
        mIndex = pNomeTabela.indexOf(".");
        pNomeTabela = mIndex > -1 ? pNomeTabela.substring(mIndex + 1, pNomeTabela.length()) : pNomeTabela;
        return pNomeTabela;
    }

/*

    private String fPegarSomenteNomeTabela(String pNomeTabela) {
        int mIndex = pNomeTabela.indexOf(" ");
        pNomeTabela = mIndex > -1 ? pNomeTabela.substring(0, mIndex) : pNomeTabela;
        mIndex = pNomeTabela.indexOf(".");
        pNomeTabela = mIndex > -1 ? pNomeTabela.substring(mIndex + 1, pNomeTabela.length()) : pNomeTabela;
        return pNomeTabela;
    }

 */
}
