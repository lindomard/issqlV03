package br.com.intersys.isSqlV03.utils.jasperReport;

import br.com.intersys.biblioteca.Biblioteca;
import br.com.intersys.isSqlV03.model.*;
import br.com.intersys.isSqlV03.outros.MetodosStaticos;
import br.com.intersys.isSqlV03.utils.jasperReport.model.DadosDaEmpresaParaRelatorios;
import br.com.intersys.isSqlV03.utils.jasperReport.model.DadosParaConexaoModel;
import com.google.gson.Gson;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.export.JRCsvExporter;
import net.sf.jasperreports.engine.export.JRXmlExporter;
import net.sf.jasperreports.engine.export.ooxml.JRDocxExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.*;
import org.springframework.util.ResourceUtils;
import org.springframework.util.StringUtils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.*;

public class GerarRelatorioJsonFileJasper {

    /*
    int mPageHeight = 595; // retrato
    int mPageWidth = 595; // retrato
    int mcolumnWidth = 555; // landscape
    String mOrientation = "";
    int mTamPadrao = 555;


 */

    boolean noDataPrint = true;
    int mPageHeight = 842; // landscape
    int mPageWidth = 842; // landscape
    int mcolumnWidth = 802; // landscape
    int mTamPadrao = 802;
    String mOrientation = "NOTEPAD";




    int mtamIncrem = 0;
    int mtamArredondamento = 0;

    int mColuna = 0;
    int mTamanho;
    int mTop = 0;
    int mTamGeral = 0;
    int mQtdCampos = 0;
    int mQtdCamposAjustavel = 0;
    int mArredPendente = 0;

    List<String> mGrupos = new ArrayList<>();

    String mBorda = " radius=\"10\"";
    String mSemBorda = "";
    boolean fSalvarJson = true;

    double mFator = 6;
    String mSpace17 = "\n" + Biblioteca.fInsere(" ", " ", 17);
    String mSpace21 = "\n" + Biblioteca.fInsere(" ", " ", 21);

    String mSpace25 = "\n" + Biblioteca.fInsere(" ", " ", 25);
    String mSpace29 = "\n" + Biblioteca.fInsere(" ", " ", 29);

    String mSpace33 = "\n" + Biblioteca.fInsere(" ", " ", 33);
    String mSpace37 = "\n" + Biblioteca.fInsere(" ", " ", 37);
    int mHeightBandPadrao = 13;
    int mHeightBandDuplo = 26;
    int mHeightField = 12;
    int mHeightFieldDuplo = 26;


    public List<NomeDoArquivoGeradoResponse> fGerarRelatorio(
            ParametrosDados parametrosDados, List<?> dadostabela
            , DadosDaEmpresaParaRelatorios dadosDaEmpresaParaRelatorios
            , DadosParaConexaoModel dadosParaConexaoModel


    ) {

        mPageHeight = parametrosDados.getPageHeight();
        mPageWidth = parametrosDados.getPageWidth();
        mcolumnWidth = parametrosDados.getColumnWidth();
        mTamPadrao = parametrosDados.getTamPadrao();
        mOrientation = parametrosDados.getOrientation();






        List<NomeDoArquivoGeradoResponse> nomeDoArquivoGeradoLista = new ArrayList<>();

        String mNomeRelatorio = "";

//         String mNomeArquivo = "";
        String mNomeArquivo = fGerarRelatorioNovo(parametrosDados);

        if (this.fSalvarJson) {
            Gson gson = new Gson();


            StringBuilder sb = new StringBuilder();
            sb.append(gson.toJson(dadostabela));
            String mNomeJson = Biblioteca.fRetiraraExtensaodoArquivo(mNomeArquivo) + ".JSON";
            Biblioteca.fSalvarEmDisco(mNomeJson, sb);
//            System.out.println("Arquivo json Salvo como " + mNomeJson);

        }


        try {
            File file = ResourceUtils.getFile(mNomeArquivo);


            NomeDoArquivoGeradoResponse nomeDoArquivoGeradoResponse = new NomeDoArquivoGeradoResponse();
            nomeDoArquivoGeradoResponse.setNomeDoArquivoGerado(mNomeArquivo);


            nomeDoArquivoGeradoLista.add(nomeDoArquivoGeradoResponse);


            mNomeRelatorio = Biblioteca.fRetiraraExtensaodoArquivo(mNomeArquivo);

            if (!Biblioteca.arquivoExiste(mNomeArquivo)) {
                return null;
            }
            String path = ResourceUtils.getFile(mNomeArquivo).getAbsolutePath();
            JasperReport jasperReport = JasperCompileManager.compileReport(path);

            Map<String, Object> params = new HashMap<String, Object>();

            params.put("observacoesCriteritos", "Obs");




            params.put("contNome", "Empresa: " + dadosDaEmpresaParaRelatorios.getRazao()
                    + (dadosDaEmpresaParaRelatorios.getDenom() != null
                    && !dadosDaEmpresaParaRelatorios.getDenom().equals(dadosDaEmpresaParaRelatorios.getRazao()) ? ""
                    : " - " + dadosDaEmpresaParaRelatorios.getDenom())
                    + " id " + dadosDaEmpresaParaRelatorios.getId());
            params.put("contCidadeUf", "Cidade: " + dadosDaEmpresaParaRelatorios.getCidade() + " - "
                    + dadosDaEmpresaParaRelatorios.getUf());

            params.put("contCnpjIe", "CNPJ: " + dadosDaEmpresaParaRelatorios.getCnpj() + " Inscrição Estadual: "
                    + dadosDaEmpresaParaRelatorios.getIe());

            params.put("observacoesCriteritos", "Obs");

            params.put("contNome", "Empresa: " + dadosDaEmpresaParaRelatorios.getRazao()
                    + (dadosDaEmpresaParaRelatorios.getDenom() != null
                    && !dadosDaEmpresaParaRelatorios.getDenom().equals(dadosDaEmpresaParaRelatorios.getRazao()) ? ""
                    : " - " + dadosDaEmpresaParaRelatorios.getDenom())
                    + " id " + dadosDaEmpresaParaRelatorios.getId());
            params.put("contCidadeUf", "Cidade: " + dadosDaEmpresaParaRelatorios.getCidade() + " - "
                    + dadosDaEmpresaParaRelatorios.getUf());

            params.put("contCnpjIe", "CNPJ: " + dadosDaEmpresaParaRelatorios.getCnpj() + " Inscrição Estadual: "
                    + dadosDaEmpresaParaRelatorios.getIe());

            try {



                Connection conn = null;

//                System.out.println("url " + dadosParaConexaoModel.getDbeUrl());
//                System.out.println("usuario " + dadosParaConexaoModel.getDbeUsuario());
//                System.out.println("senha  " + dadosParaConexaoModel.getDbeSenha());

                if (dadosParaConexaoModel.getDbeUrl().indexOf("mysql")>0) {
                    Class.forName("com.mysql.jdbc.Driver");
                } else {
                    Class.forName("oracle.jdbc.driver.OracleDriver");
                }
                conn = DriverManager.getConnection(dadosParaConexaoModel.getDbeUrl(),
                        dadosParaConexaoModel.getDbeUsuario(), dadosParaConexaoModel.getDbeSenha());

                JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, conn);


                if (parametrosDados.getTipoRelatorio() == null) {
                    mNomeRelatorio = Biblioteca.fRetornarNomeVago(mNomeRelatorio + ".pdf");
                    JasperExportManager.exportReportToPdfFile(jasperPrint, mNomeRelatorio);

                } else if (parametrosDados.getTipoRelatorio().equalsIgnoreCase("html")) {
                    mNomeRelatorio = Biblioteca.fRetornarNomeVago(mNomeRelatorio + ".html");
                    JasperExportManager.exportReportToHtmlFile(jasperPrint, mNomeRelatorio);
                } else if (parametrosDados.getTipoRelatorio().equalsIgnoreCase("docx")) {
                    mNomeRelatorio = Biblioteca.fRetornarNomeVago(mNomeRelatorio + ".docx");
                    JRDocxExporter exporter = new JRDocxExporter();
                    exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    File exportReportFile = new File(mNomeRelatorio);
                    exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(exportReportFile));
                    exporter.exportReport();
                } else if (parametrosDados.getTipoRelatorio().equalsIgnoreCase("xlsx")
                        || parametrosDados.getTipoRelatorio().equalsIgnoreCase("xls")) {
                    mNomeRelatorio = Biblioteca.fRetornarNomeVago(mNomeRelatorio + ".xlsx");

                    JRXlsxExporter exporter = new JRXlsxExporter();
                    exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    File outputFile = new File(mNomeRelatorio);
                    exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputFile));
                    SimpleXlsxReportConfiguration configuration = new SimpleXlsxReportConfiguration();
                    configuration.setDetectCellType(true);// Set configuration as you like it!!
                    configuration.setCollapseRowSpan(false);
                    exporter.setConfiguration(configuration);
                    exporter.exportReport();
                } else if (parametrosDados.getTipoRelatorio().equalsIgnoreCase("csv")) {
                    mNomeRelatorio = Biblioteca.fRetornarNomeVago(mNomeRelatorio + ".csv");

                    JRCsvExporter exporter = new JRCsvExporter();
                    exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    exporter.setExporterOutput(
                            new SimpleWriterExporterOutput(new FileOutputStream(new File("\"" + mNomeRelatorio + "\""))));
                    SimpleCsvExporterConfiguration configuration = new SimpleCsvExporterConfiguration();
                    // configuration.setWriteBOM(Boolean.TRUE);
                    exporter.setConfiguration(configuration);
                    exporter.exportReport();

                } else if (parametrosDados.getTipoRelatorio().equalsIgnoreCase("xml")) {
                    mNomeRelatorio = Biblioteca.fRetornarNomeVago(mNomeRelatorio + ".xml");

                    JRXmlExporter exporter = new JRXmlExporter();
                    exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    exporter.setExporterOutput(new SimpleXmlExporterOutput(mNomeRelatorio));
                    exporter.exportReport();

                } else {
                    mNomeRelatorio = Biblioteca.fRetornarNomeVago(mNomeRelatorio + ".pdf");
                    JasperExportManager.exportReportToPdfFile(jasperPrint, mNomeRelatorio);
                }

                NomeDoArquivoGeradoResponse nomeDoArquivoGeradoResponse2 = new NomeDoArquivoGeradoResponse();
                nomeDoArquivoGeradoResponse2.setNomeDoArquivoGerado(mNomeRelatorio);


                nomeDoArquivoGeradoLista.add(nomeDoArquivoGeradoResponse2);


            } catch (Exception e) {

                System.out.println("comando 362[ " +parametrosDados.getComandoParaRelatoriosEPlanilhaSql()+"]");
                System.out.println("erro no relatorio  " + e.getMessage() + "["
                        + Arrays.toString(e.getStackTrace()) + "]");

                return nomeDoArquivoGeradoLista;
            }


        } catch (Exception e) {
            System.out.println("erro na chamada 206 " + e.getMessage());
            System.out.println("erro na chamada 206 " + Arrays.toString(e.getStackTrace()));

            System.out.println("erro na chamada 180 " + Arrays.toString(e.getStackTrace()));
        }

        return nomeDoArquivoGeradoLista;
    }


    private String fGerarRelatorioNovo(ParametrosDados parametrosDados) {


        String mPastaRelatorio =  System.getProperty("user.dir")
                + System.getProperty("file.separator")+"RELATORIO"+ System.getProperty("file.separator");

        Biblioteca.fPastaExiste(mPastaRelatorio);


        String mNomeArqCsv = mPastaRelatorio  + parametrosDados.getNomeRelatorio();


//        System.out.println("mensagem 445 " + mNomeArqCsv);

        String[] camposSelecionadosParaRelatorio = null;
        if (parametrosDados.getCamposParaFiltros() != null &&
                parametrosDados.getCamposParaFiltros().length() > 0) {
            camposSelecionadosParaRelatorio =
                    parametrosDados.getCamposParaFiltros().split(",");
        }

        while (true) {
            if (Biblioteca.arquivoExiste(mNomeArqCsv)) {
                if (!Biblioteca.fDeletarArquivo(mNomeArqCsv)) {
                    mNomeArqCsv = Biblioteca.fRetornarNomeVago(mNomeArqCsv);
                }
            } else {
                break;
            }
        }
        try {

            FileWriter fw = new FileWriter(mNomeArqCsv, true);
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
            bw.write(mSpace17
                    + "<jasperReport xmlns=\"http://jasperreports.sourceforge.net/jasperreports\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://jasperreports.sourceforge.net/jasperreports http://jasperreports.sourceforge.net/xsd/jasperreport.xsd\""
                    + " name=\"" + Biblioteca.fRetiraraExtensaodoArquivo(parametrosDados.getNomeRelatorio())
                    + "\" pageWidth=\""+mPageWidth +"\" pageHeight=\"" + mPageHeight + "\""+
                    (noDataPrint ? " whenNoDataType=\"NoDataSection\"" : "")
                    +" columnWidth=\""

                    +mcolumnWidth
                    +"\"" + mOrientation +" leftMargin=\"20\" rightMargin=\"20\" topMargin=\"20\" bottomMargin=\"20\""
                    + fGerarUuid("5e184380-24b4-4682-b67d-d456003c9e52") + ">");


//            bw.write(mSpace17+"<query language=\"SQL\"><![CDATA[select * from gw_002cadastro.cadatvimob]]></query>\t\n");


            bw.write(mSpace17 + "<property name=\"ireport.zoom\" value=\"1.0\"/>");
            bw.write(mSpace17 + "<property name=\"ireport.x\" value=\"0\"/>");
            bw.write(mSpace17 + "<property name=\"ireport.y\" value=\"0\"/>");
            bw.write(mSpace17 + "<property name=\"com.jaspersoft.studio.data.defaultdataadapter\" value=\"DataAdapter_oracle.jrdax\"/>");


            bw.write(mSpace17 + "<parameter name=\"observacoesCriteritos\" class=\"java.lang.String\">");
            bw.write(mSpace21 + "	<parameterDescription><![CDATA[observacoesCriteritos]]></parameterDescription>");
            bw.write(mSpace17 + "</parameter>");

            bw.write(mSpace21 + "<parameter name=\"contNome\" class=\"java.lang.String\">");
            bw.write(mSpace21 + "<parameterDescription><![CDATA[contNome]]></parameterDescription>");
            bw.write(mSpace17 + "</parameter>");
            bw.write(mSpace17 + "<parameter name=\"contCidadeUf\" class=\"java.lang.String\">");
            bw.write(mSpace21 + "<parameterDescription><![CDATA[contCidadeUf]]></parameterDescription>");
            bw.write(mSpace17 + "</parameter>");
            bw.write(mSpace17 + "<parameter name=\"contCnpjIe\" class=\"java.lang.String\">");
            bw.write(mSpace21 + "<parameterDescription><![CDATA[contCnpjIe]]></parameterDescription>");
            bw.write(mSpace17 + "</parameter>");


            bw.write("\n<queryString language=\"SQL\"><![CDATA["
                    + parametrosDados.getComandoParaRelatoriosEPlanilhaSql() +
                    "]]></queryString>\n");

            for (FilterFields filterField : parametrosDados.getFilterFields()) {
                CamposDaTabela camposDaTabela = fExisteCampo(filterField, parametrosDados.getDefinicoesDosCamposModelList());
                if (camposDaTabela!=null) {
                    fAdicionarField(bw, camposDaTabela);
                }

            }



/*
            for (CamposDaTabela definicoesDosCamposModel : parametrosDados.getDefinicoesDosCamposModelList()) {
                if (!fExisteCampo(definicoesDosCamposModel, parametrosDados.getFilterFields())) {
                    continue;
                }
                   fAdicionarField(bw, definicoesDosCamposModel);
            }


 */
            if (parametrosDados.getSeparadoPor() != null
                    && !parametrosDados.getSeparadoPor().equals("Sem Separar")
                    && parametrosDados.getSeparadoPor().length() > 0) {
//

                CamposDaTabela def = new CamposDaTabela();
                def.setNovoNome("separado_por");
                def.setDataType("java.lang.String");
                fAdicionarField(bw, def);
  //

                bw.write(mSpace17 + "<group name=\"separadoPor\">");
                bw.write(mSpace21 + "<groupExpression><![CDATA[$F{separado_por}]]></groupExpression>");
                bw.write(mSpace21 + "<groupHeader>");

                bw.write(mSpace25 + "<band height=\"" + mHeightBandPadrao + "\">");

                bw.write(mSpace29 + "<rectangle" + mBorda + ">");

                bw.write(mSpace33
                        + "<reportElement x=\"0\" y=\"0\" width=\"" + mcolumnWidth+"\" height=\"13\" backcolor=\"#CCCCCC\"" +
                        fGerarUuid("e0365263-f6fb-46a7-8f4a-58e8baf83a0a") + "/>");
                bw.write(mSpace29 + "</rectangle>");

                bw.write(mSpace29 + "<textField>");

                bw.write(mSpace33 + "<reportElement x=\"0\" y=\"1\" width=\""+ (mcolumnWidth-2)+"\" height=\"" + mHeightField
                        + "\" " + fGerarUuid("de7ce65c-c0b1-403f-9526-40cb50e2c181") + "/>");

                bw.write(mSpace33 + "<textElement textAlignment=\"Center\" verticalAlignment=\"Middle\">");

                bw.write(mSpace37 + "<font size=\"7\" isBold=\"true\"/>");

                bw.write(mSpace33 + "</textElement>");


                bw.write(mSpace33 + "<textFieldExpression><![CDATA[$F{separado_por}]]></textFieldExpression>");

                bw.write(mSpace29 + "</textField>");
                bw.write(mSpace25 + "</band>");

                bw.write(mSpace21 + "</groupHeader>");

                bw.write(mSpace17 + "</group>");
            }
            bw.write(mSpace17 + "<background>");

            bw.write(mSpace21 + "<band splitType=\"Stretch\"/>");

            bw.write(mSpace17 + "</background>");

            bw.write(mSpace17 + "<title>");

            bw.write(mSpace21 + "<band height=\"67\" splitType=\"Stretch\">");

            bw.write(mSpace25 + "<rectangle" + mBorda + ">");

            bw.write(mSpace29
                    + "<reportElement x=\"0\" y=\"0\" width=\""+(mcolumnWidth)+"\" height=\"65\" backcolor=\"#F0F0F0\"" + fGerarUuid("6d86bc6b-4054-4865-af87-cbc9547601bb") + "/>");

            bw.write(mSpace25 + "</rectangle>");
            bw.write(mSpace25 + "<staticText>");
            bw.write(mSpace29
                    + "<reportElement x=\"1\" y=\"1\" width=\""+(mcolumnWidth)+"\" height=\"15\"" + fGerarUuid("cef33ea7-cdf3-4165-9ddb-a270da7a04ee") + "/>");
            bw.write(mSpace29 + "<textElement textAlignment=\"Center\">");
            bw.write(mSpace33 + "<font isBold=\"true\"/>");
            bw.write(mSpace29 + "</textElement>");

            DadosDaEmpresaParaRelatorios dadosDaEmpresaParaRelatorios = new DadosDaEmpresaParaRelatorios();

            bw.write(mSpace29 + "<text><![CDATA[" + dadosDaEmpresaParaRelatorios.getRazao() + "]]></text>");

            bw.write(mSpace25 + "</staticText>");
            bw.write(mSpace25 + "<textField>");
            bw.write(mSpace29
                    + "<reportElement x=\"1\" y=\"16\" width=\""+(mcolumnWidth)+"\" height=\"15\"" + fGerarUuid("2c71e67a-4b32-4ee7-9f13-ca6b90b0f395") + "/>");
            bw.write(mSpace29 + "<textElement textAlignment=\"Center\" verticalAlignment=\"Middle\">");

            bw.write(mSpace33 + "<font isBold=\"true\"/>");
            bw.write(mSpace29 + "</textElement>");

            bw.write(mSpace29 + "<textFieldExpression><![CDATA[$P{contNome}]]></textFieldExpression>");

            bw.write(mSpace25 + "</textField>");

            bw.write(mSpace25 + "<textField>");

            bw.write(mSpace29
                    + "<reportElement x=\"1\" y=\"32\" width=\""+(mcolumnWidth)+"\" height=\"15\"" + fGerarUuid("98446716-3fa7-4e2c-bc12-94929342be0d") + "/>");

            bw.write(mSpace29 + "<textElement textAlignment=\"Center\" verticalAlignment=\"Middle\">");

            bw.write(mSpace33 + "<font isBold=\"true\"/>");
            bw.write(mSpace29 + "</textElement>");
            bw.write(mSpace29 + "<textFieldExpression><![CDATA[$P{contCidadeUf}]]></textFieldExpression>");

            bw.write(mSpace25 + "</textField>");
            bw.write(mSpace25 + "<textField>");

            bw.write(mSpace29
                    + "<reportElement x=\"1\" y=\"48\" width=\""+(mcolumnWidth)+"\" height=\"15\"" + fGerarUuid("e2685471-f105-4a08-bd4b-f58dc3f23feb") + "/>");
            bw.write(mSpace29 + "<textElement textAlignment=\"Center\" verticalAlignment=\"Middle\">");

            bw.write(mSpace33 + "<font isBold=\"true\"/>");

            bw.write(mSpace29 + "</textElement>");

            bw.write(mSpace29 + "<textFieldExpression><![CDATA[$P{contCnpjIe}]]></textFieldExpression>");
            bw.write(mSpace25 + "</textField>");
            bw.write(mSpace21 + "</band>");
            bw.write(mSpace17 + "</title>");

            bw.write(mSpace17 + "<pageHeader>");

            bw.write(mSpace21 + "<band height=\"35\" splitType=\"Stretch\">");

            bw.write(mSpace25 + "<rectangle" + mBorda + ">");

            bw.write(mSpace29
                    + "<reportElement x=\"0\" y=\"0\" width=\""+(mcolumnWidth)+"\" height=\"30\" forecolor=\"#9999FF\" backcolor=\"#CCFFCC\"" + fGerarUuid("17b574b6-86b0-4946-acac-4491ab92eb31") + "/>");

            bw.write(mSpace25 + "</rectangle>");

            String mLogoMarca = Biblioteca.PASTALOGOMARCAS
                    + "logo0.jpg";
            if (Biblioteca.arquivoExiste(mLogoMarca)) {

                bw.write(mSpace25 + "<image>");

                bw.write(mSpace29
                        + "<reportElement x=\"1\" y=\"1\" width=\"65\" height=\"27\"" + fGerarUuid("eae7d1f2-499c-453d-8a9f-f6928a03b26a") + "/>");

                bw.write(mSpace29
                        + "<imageExpression><![CDATA[\""
                        + Biblioteca.PASTALOGOMARCAS
                        + "/logo0.jpg\"]]></imageExpression>");
                bw.write(mSpace25 + "</image>");
            }

            bw.write(mSpace25 + "<staticText>");
            bw.write(mSpace29
                    + "<reportElement x=\"69\" y=\"1\" width=\""+(mcolumnWidth-111)+"\" height=\"15\"" + fGerarUuid("4480d380-9841-46f1-a424-d6464f982d08") + "/>");

            bw.write(mSpace29 + "<textElement textAlignment=\"Center\">");
            bw.write(mSpace33 + "<font isBold=\"true\"/>");
            bw.write(mSpace29 + "</textElement>");
            bw.write(mSpace29 + "<text><![CDATA[" +
                    dadosDaEmpresaParaRelatorios.getAplicacao() +
                    "]]></text>");
            bw.write(mSpace25 + "</staticText>");
            bw.write(mSpace25 + "<textField pattern=\"dd/MM/yyyy HH:mm:ss\">");
            bw.write(mSpace29
                    + "<reportElement x=\"360\" y=\"15\" width=\"61\" height=\"15\"" + fGerarUuid("00a767e5-1a31-4bf4-81d7-73e9127b4298") + "/>");
            bw.write(mSpace29 + "<textFieldExpression><![CDATA[new java.util.Date()]]></textFieldExpression>");
            bw.write(mSpace25 + "</textField>");
            bw.write(mSpace25 + "<staticText>");
            bw.write(mSpace29
                    + "<reportElement x=\"69\" y=\"15\" width=\"279\" height=\"15\"" + fGerarUuid("50630829-fd7d-410a-9018-f316cc3e3574") + "/>");
            bw.write(mSpace29 + "<text><![CDATA[" + parametrosDados.getTituloRelatorio() + "]]></text>");

            bw.write(mSpace25 + "</staticText>");
            bw.write(mSpace25 + "<textField>");
            bw.write(mSpace29
                    + "<reportElement x=\""+(mcolumnWidth-158)+"\" y=\"15\" width=\"72\" height=\"15\"" + fGerarUuid("98b69701-7ec3-4662-a64a-d70ea511f2a5") + "/>");
            bw.write(mSpace29 + "<textElement textAlignment=\"Right\"/>");
            bw.write(mSpace29
                    + "<textFieldExpression><![CDATA[\"Pagina \"+$V{PAGE_NUMBER}+\" de\"]]></textFieldExpression>");
            bw.write(mSpace25 + "</textField>");

            bw.write(mSpace25 + "<textField evaluationTime=\"Report\">");
            bw.write(mSpace29
                    + "<reportElement x=\""+(mcolumnWidth-71)+"\" y=\"15\" width=\"40\" height=\"15\"" + fGerarUuid("522cf7dd-3dd5-48c3-aa6b-78de0851d720") + "/>");
            bw.write(mSpace29 + "<textFieldExpression><![CDATA[\" \" + $V{PAGE_NUMBER}]]></textFieldExpression>");
            bw.write(mSpace25 + "</textField>");
            bw.write(mSpace21 + "</band>");


            bw.write(mSpace17 + "</pageHeader>");

            bw.write(mSpace17 + "<columnHeader>");
            bw.write(mSpace21 + "<band height=\"" + (mHeightBandDuplo
                    + (fExisteCabecalhoGrupo(parametrosDados) ? 27 : 0))
                    + "\">");
            mTop = 0;

            fAdicionarColumnHeaderDuploGrupo(bw, parametrosDados);

            fAdicionarColumnHeaderDuplo(bw, parametrosDados);
            bw.write(mSpace21 + "</band>");
            bw.write(mSpace21 + "</columnHeader>");

            bw.write(mSpace17 + "<detail>");
            bw.write(mSpace21 + "<band height=\"" + mHeightBandPadrao + "\" splitType=\"Stretch\">");

            fAdicionarDetail(bw, parametrosDados);

            bw.write(mSpace21 + "</band>");
            bw.write(mSpace17 + "</detail>");

            bw.write(mSpace17 + "<pageFooter>");
            bw.write(mSpace21 + "<band height=\"12\" splitType=\"Stretch\">");

            bw.write(mSpace21 + "<rectangle" + mBorda + ">");

            bw.write(mSpace25
                    + "<reportElement x=\"0\" y=\"0\" width=\""+(mcolumnWidth)+"\" height=\"12\"" + fGerarUuid("5ef9e7c2-e469-4dab-86bb-5d107ea67306") + "/>");

            bw.write(mSpace21 + "</rectangle>");

            bw.write(mSpace21 + "<textField pattern=\"dd/MM/yyyy HH:mm:ss\">");
            bw.write(mSpace25 + "<reportElement x=\"257\" y=\"1\" width=\"100\" height=\"10\"/>");

            bw.write(mSpace29 + "<textElement verticalAlignment=\"Middle\">");
            bw.write(mSpace33 + "<font size=\"6\"/>");
            bw.write(mSpace29 + "</textElement>");

            bw.write(mSpace29 + "<textFieldExpression><![CDATA[new java.util.Date()]]></textFieldExpression>");

            bw.write(mSpace29 + "</textField>");

            bw.write(mSpace29 + "<staticText>");

            bw.write(mSpace29 + "<reportElement x=\"208\" y=\"1\" width=\"49\" height=\"10\"/>");
            bw.write(mSpace29 + "<textElement verticalAlignment=\"Middle\">");
            bw.write(mSpace29 + "<font size=\"6\"/>");

            bw.write(mSpace29 + "</textElement>");
            bw.write(mSpace29 + "<text><![CDATA[Emitido em:]]></text>");

            bw.write(mSpace25 + "</staticText>");

            bw.write(mSpace21 + "</band>");

            bw.write(mSpace21 + "</pageFooter>");

            bw.write(mSpace17 + "<summary>");

            bw.write(mSpace21 + "<band height=\"142\" splitType=\"Stretch\">");

            bw.write(mSpace21 + "<rectangle" + mBorda + ">");

            bw.write(mSpace29 + "<reportElement x=\"0\" y=\"0\" width=\""+(mcolumnWidth)+"\" height=\"97\"/>");
            bw.write(mSpace25 + "</rectangle>");
            bw.write(mSpace25 + "<textField>");
            bw.write(mSpace29 + "<reportElement x=\"1\" y=\"1\" width=\""+(mcolumnWidth-43)+"\" height=\"86\"/>");
            bw.write(mSpace29 + "<textElement>");
            bw.write(mSpace33 + "<font size=\"6\"/>");
            bw.write(mSpace29 + "</textElement>");
            bw.write(mSpace29 + "<textFieldExpression><![CDATA[$P{observacoesCriteritos}]]></textFieldExpression>");
            bw.write(mSpace29 + "</textField>");
            bw.write(mSpace25 + "</band>");

            bw.write(mSpace17 + "</summary>");
            if (noDataPrint==true) {
                bw.write(mSpace17 + "<noData>");
                bw.write(mSpace17 + "<band height=\"130\">");
                bw.write(mSpace17 + "<staticText>");
                bw.write(mSpace17 + "<reportElement x=\"0\" y=\"0\" width=\"780\" height=\"15\"/>");
                bw.write(mSpace17 + "<box>");
                bw.write(mSpace17 + "<bottomPen lineWidth=\"1.0\" lineColor=\"#CCCCCC\"/>");
                bw.write(mSpace17 + "</box>");
                bw.write(mSpace17 + "<textElement />");
                bw.write(mSpace17 + "<text><![CDATA["+
                        (parametrosDados.getObsRelVazio().length()>0
                                ? parametrosDados.getObsRelVazio() : parametrosDados.getNomeRelatorio()+" Sem Dados Para Este Relatorio!")
                        +"]]> </text>");
                bw.write(mSpace17 + "</staticText>");
                bw.write(mSpace17 + "</band>");
                bw.write(mSpace17 + "</noData>");














            }








            bw.write(mSpace17 + "</jasperReport>");


            bw.flush();
            bw.close();


        } catch (Exception e) {
            System.out.println("ERRO 760 Nao Foi Possivel Gerar o Relatorio " + mNomeArqCsv);

            System.out.println("erro 766 " + Arrays.toString(e.getStackTrace()));
        }

        return mNomeArqCsv;
    }

    private String fGerarUuid(String pId) {
        return " uuid=\"" + pId + "\"";

    }



    private CamposDaTabela fExisteCampo(FilterFields filterFields, List<CamposDaTabela> definicoesDosCamposList) {

        if (filterFields.getNomeCampoNovo()==null) {
            return null;
        }
        String mNomeCampo = filterFields.getNomeCampoNovo();
        if (definicoesDosCamposList != null) {
            CamposDaTabela campos = definicoesDosCamposList.stream()
                    .filter(campo -> mNomeCampo.toLowerCase().equals(campo.getNovoNome().toLowerCase()))
                    .findAny()
                    .orElse(null);
            if (campos != null) {
                if (!StringUtils.isEmpty(filterFields.getFieldDescricao())) {

                    campos.setTamRelatorioPerc(filterFields.getTamanho());
                }
                if (!StringUtils.isEmpty(filterFields.getFieldDescricao())) {
                    campos.setDescricao(filterFields.getFieldDescricao());
                }

                if (!StringUtils.isEmpty(filterFields.getAliqn())) {
                    campos.setAlinhamento(filterFields.getAliqn());}

                if (!StringUtils.isEmpty(campos.getMask())) {
                    filterFields.setMask(campos.getMask());
                }


                return campos;
            }
        }


        return null;
    }
    
    
    
    /*
    private boolean fExisteCampo(CamposDaTabela definicoesDosCamposModelNovo, List<FilterFields> filterFieldsList) {

        if (definicoesDosCamposModelNovo.getNomeCampoApelido()==null) {
            return false;
        }
        String mNomeCampo = definicoesDosCamposModelNovo.getNovoNome();
        if (filterFieldsList != null) {
            FilterFields campos = filterFieldsList.stream()
                    .filter(campo -> mNomeCampo.toLowerCase().equals(campo.getNomeCampoNovo().toLowerCase()))
                    .findAny()
                    .orElse(null);
            if (campos != null) {
                if (!StringUtils.isEmpty(campos.getFieldDescricao())) {

                    definicoesDosCamposModelNovo.setTamRelatorioPerc(campos.getTamanho());
                }
                if (!StringUtils.isEmpty(campos.getFieldDescricao())) {
                    definicoesDosCamposModelNovo.setDescricao(campos.getFieldDescricao());
                }

                if (!StringUtils.isEmpty(campos.getAliqn())) {
                    definicoesDosCamposModelNovo.setAlinhamento(campos.getAliqn());
                }

                if (!StringUtils.isEmpty(campos.getMask())) {
                    definicoesDosCamposModelNovo.setMask(campos.getMask());
                }


                return true;
            }
        }


        return false;
    }
*/
    private void fAdicionarField(BufferedWriter bw, CamposDaTabela definicoesDosCamposModel) {
        try {

            bw.write(mSpace17 + "<field name=\"" +
                    fNomeDoCampo(definicoesDosCamposModel.getNomeCampo(), definicoesDosCamposModel.getNovoNome())

                    + "\" class=\""
                    + fRetornaTipoDoCampo(definicoesDosCamposModel.getDataType()) + "\">");
            bw.write(mSpace21 + "<fieldDescription><![CDATA[" +
                    fNomeDoCampo(definicoesDosCamposModel.getNomeCampo(), definicoesDosCamposModel.getNovoNome())
                    + "]]></fieldDescription>");
            bw.write(mSpace17 + "</field>");
        } catch (Exception e) {
            System.out.println("erro 450b " + Arrays.toString(e.getStackTrace()));

        }

    }

    private String fRetornaTipoDoCampo(String TipoDoCampo) {
        String mTipoDoCampo = TipoDoCampo.toLowerCase();
//        System.out.println("tipo do campo 968 " + TipoDoCampo);
        if (mTipoDoCampo.equals("long") || mTipoDoCampo.equals("integer") || mTipoDoCampo.equals("boolean")
                || mTipoDoCampo.equals("java.lang.Long")
                || mTipoDoCampo.equals("class java.lang.long")) {
            return "java.lang.Long";
        } else if (mTipoDoCampo.equals("double")
                || mTipoDoCampo.equals("number")

                || mTipoDoCampo.equals("2dec")
                || mTipoDoCampo.equals("3dec")

                || mTipoDoCampo.equals("class java.lang.double")
                || mTipoDoCampo.equals("java.lang.double")) {
            return "java.lang.Double";
        } else if ( mTipoDoCampo.equals("class java.math.bigdecimal")
                || mTipoDoCampo.equals("bigdecimal")
                || mTipoDoCampo.equals("java.math.bigdecimal")) {
            return "java.math.BigDecimal";
        } else if (mTipoDoCampo.equals("datetime")
                || mTipoDoCampo.equals("date")
                || mTipoDoCampo.equals("java.util.date")
                || mTipoDoCampo.equals("class java.util.date")
                || mTipoDoCampo.equals("class java.time.localdate")
                || mTipoDoCampo.equals("class java.time.localdatetime")
                || mTipoDoCampo.equals("java.time.localdate")
                || mTipoDoCampo.equals("java.time.localdatetime")


        ) {
//            System.out.println("retornou java.sql.Timestamp tipo do campo 968[" + TipoDoCampo+"]");
            return "java.sql.Timestamp";
        } else {
            //System.out.println("retornou java.lang.String tipo do campo 968[" + TipoDoCampo+"]");
            return "java.lang.String";
        }

    }

    private String fNomeDoCampo(String pNome, String pNomeNovo) {
        return (pNomeNovo.length() > 0 ? pNomeNovo : pNome);

    }

    private boolean fExisteCabecalhoGrupo(ParametrosDados parametrosDados) {


        for (FilterFields filterField : parametrosDados.getFilterFields()) {
            CamposDaTabela camposDaTabela = fExisteCampo(filterField, parametrosDados.getDefinicoesDosCamposModelList());
            if (camposDaTabela!=null && camposDaTabela.getGrupoCab() >0)  {
                return true;
            }
        }
        return false;

    }

    private void fAdicionarColumnHeaderDuploGrupo(BufferedWriter bw, ParametrosDados parametrosDados) {

        this.fZerarVariaveis();

        for (FilterFields filterField : parametrosDados.getFilterFields()) {
            CamposDaTabela definicoesDosCamposModel = fExisteCampo(filterField, parametrosDados.getDefinicoesDosCamposModelList());
            if (definicoesDosCamposModel==null) {
                continue;
            }
            if (definicoesDosCamposModel.getGrupoCab() > 0) {
                fAdicionarGrupo(Biblioteca.fValString(definicoesDosCamposModel.getGrupoCab())
                        , definicoesDosCamposModel.getNomeGrupoCab());
            }

            if (definicoesDosCamposModel.getTamRelatorioPixel()==0 &&
                    definicoesDosCamposModel.getTamRelatorioPerc()>0 ) {
                definicoesDosCamposModel.setTamRelatorioPixel(
                        MetodosStaticos.fConverterPercentualEmPixel(this.mPageHeight,definicoesDosCamposModel.getTamRelatorioPerc()));
            }

            if (definicoesDosCamposModel.getTamRelatorioPixel()>0 &&
                    definicoesDosCamposModel.getTamRelatorioPerc()==0 ) {
                definicoesDosCamposModel.setTamRelatorioPerc(
                        MetodosStaticos.fConverterPixelEmPerc(this.mPageHeight,definicoesDosCamposModel.getTamRelatorioPixel()));
            }



            mTamGeral += definicoesDosCamposModel.getTamRelatorioPixel();

            mQtdCampos++;
            mQtdCamposAjustavel = mQtdCamposAjustavel + (definicoesDosCamposModel.getTamRelatorioFixo() == true ? 0 : 1);

        }



        /*

        for (CamposDaTabela definicoesDosCamposModel : parametrosDados.getDefinicoesDosCamposModelList()) {

            if (!fExisteCampo(definicoesDosCamposModel, parametrosDados.getFilterFields())) {
                continue;
            }
            if (definicoesDosCamposModel.getGrupoCab() > 0) {
                fAdicionarGrupo(Biblioteca.fValString(definicoesDosCamposModel.getGrupoCab())
                        , definicoesDosCamposModel.getNomeGrupoCab());
            }

            if (definicoesDosCamposModel.getTamRelatorioPixel()==0 &&
                definicoesDosCamposModel.getTamRelatorioPerc()>0 ) {
                definicoesDosCamposModel.setTamRelatorioPixel(
                        MetodosStaticos.fConverterPercentualEmPixel(this.mPageHeight,definicoesDosCamposModel.getTamRelatorioPerc()));
            }

            if (definicoesDosCamposModel.getTamRelatorioPixel()>0 &&
                    definicoesDosCamposModel.getTamRelatorioPerc()==0 ) {
                definicoesDosCamposModel.setTamRelatorioPerc(
                        MetodosStaticos.fConverterPixelEmPerc(this.mPageHeight,definicoesDosCamposModel.getTamRelatorioPixel()));
            }



            mTamGeral += definicoesDosCamposModel.getTamRelatorioPixel();

            mQtdCampos++;
            mQtdCamposAjustavel = mQtdCamposAjustavel + (definicoesDosCamposModel.getTamRelatorioFixo() == true ? 0 : 1);

        }


         */
        if (mGrupos == null || mGrupos.size()==0 )  {
            return;
        }

        mtamIncrem = mTamPadrao - mTamGeral;
        try {
            if (mtamIncrem != 0 && mQtdCamposAjustavel != 0) {
                mtamIncrem = (int) (mtamIncrem / mQtdCamposAjustavel);
                mtamArredondamento = mTamPadrao - (mTamGeral + (mtamIncrem * mQtdCamposAjustavel));

            }
        } catch (Exception e) {

            System.out.println("erro 240 ao calcular tamanhoo " + e.getMessage());
        }

        try {

            mArredPendente = mtamArredondamento;



            for (FilterFields filterField : parametrosDados.getFilterFields()) {
                CamposDaTabela definicoesDosCamposModel = fExisteCampo(filterField, parametrosDados.getDefinicoesDosCamposModelList());
                if (definicoesDosCamposModel == null) {
                    continue;
                }
                mTamGeral += definicoesDosCamposModel.getTamRelatorioPixel();
            }


            /*
            for (CamposDaTabela definicoesDosCamposModel : parametrosDados.getDefinicoesDosCamposModelList()) {


                if (!fExisteCampo(definicoesDosCamposModel, parametrosDados.getFilterFields())) {
                    continue;
                }

                mTamGeral += definicoesDosCamposModel.getTamRelatorioPixel();

            }



             */
            for (int i = 0; i < mGrupos.size(); i++) {
                mTamanho = 0;


                for (FilterFields filterField : parametrosDados.getFilterFields()) {
                    CamposDaTabela definicoesDosCamposModel = fExisteCampo(filterField, parametrosDados.getDefinicoesDosCamposModelList());
                    if (definicoesDosCamposModel == null || definicoesDosCamposModel.getGrupoCab() != Biblioteca.fValint(mGrupos.get(i)))  {
                        continue;
                    }





                    mTamanho += definicoesDosCamposModel.getTamRelatorioPixel();

                    if (definicoesDosCamposModel.getTamRelatorioFixo() != true) {
                        mTamanho = mTamanho + mtamIncrem + mArredPendente;
                        mArredPendente = 0;

                    }
                    if (mTamanho < 0) {
//                        System.out.println("304 negativo " + mTamanho);
                        mTamanho = 1;
                    }
                }

                bw.write(mSpace21 + "<rectangle" + mBorda + ">");
                bw.write(mSpace25 + "<reportElement x=\"" + (mColuna) + "\" y=\"" + (mTop) + "\" width=\"" +
                        fTestarvalor(mTamanho)
                        + "\" height=\"" + mHeightFieldDuplo + "\"" + fGerarUuid("4b4d9002-6b66-411d-93fc-3538c5c19038") + "/>");
                bw.write(mSpace21 + "</rectangle>");
                mColuna += mTamanho;

            }


            mArredPendente = mtamArredondamento;

            mColuna = 0;


            for (int i = 0; i < mGrupos.size(); i++) {
                mTamanho = 0;

                String mTextoGrupo = "";


                for (FilterFields filterField : parametrosDados.getFilterFields()) {
                    CamposDaTabela definicoesDosCamposModel = fExisteCampo(filterField, parametrosDados.getDefinicoesDosCamposModelList());
                    if (definicoesDosCamposModel == null || definicoesDosCamposModel.getGrupoCab() != Biblioteca.fValint(mGrupos.get(i)))  {
                        continue;
                    }


                    mTamanho += (MetodosStaticos.fConverterPercentualEmPixel(mPageHeight, definicoesDosCamposModel.getTamRelatorioPerc()));


                    if (definicoesDosCamposModel.getTamRelatorioFixo() != true) {
                        mTamanho = mTamanho + mtamIncrem + mArredPendente;
                        mArredPendente = 0;

                    }
                    mTextoGrupo += definicoesDosCamposModel.getNomeGrupoCab() + " ";

                }
                if (mTamanho < 0) {
//                    System.out.println("334 negativo " + mTamanho);
                    mTamanho = 1;
                }

                bw.write(mSpace21 + "<staticText>");
                bw.write(mSpace21 + "<reportElement x=\"" + (mColuna + 1) + "\" y=\"" + (mTop + 1) + "\" width=\""
                        + fTestarvalor(mTamanho - 2) + "\" height=\"" + (mHeightFieldDuplo - 2) + "\"/>");
                bw.write(mSpace21 + "<textElement textAlignment=\"Center\">");
                bw.write(mSpace21 + "<font size=\"8\"/>");
                bw.write(mSpace21 + "<paragraph lineSpacing=\"Single\"/>");
                bw.write(mSpace21 + "</textElement>");
                bw.write(mSpace21 + "<text><![CDATA[" +
                        Biblioteca.removerAcentos(
                                mTextoGrupo) + "]]></text>");
                bw.write(mSpace21 + "</staticText>");
                mColuna += mTamanho;

            }
            mTop += 27;

        } catch (Exception e) {
            System.out.println("erro 313 " + Arrays.toString(e.getStackTrace()));

        }

    }


    private void fAdicionarColumnHeaderDuplo(BufferedWriter bw, ParametrosDados parametrosDados) {


        this.fZerarVariaveis();

        for (FilterFields filterField : parametrosDados.getFilterFields()) {
            CamposDaTabela definicoesDosCamposModel = fExisteCampo(filterField, parametrosDados.getDefinicoesDosCamposModelList());
            if (definicoesDosCamposModel == null )  {
                continue;
            }

            mTamGeral += MetodosStaticos.fConverterPercentualEmPixel(mPageHeight, definicoesDosCamposModel.getTamRelatorioPerc());

            mQtdCampos++;
            mQtdCamposAjustavel = mQtdCamposAjustavel + (definicoesDosCamposModel.getTamRelatorioFixo() == true ? 0 : 1);

        }
        mtamIncrem = mTamPadrao - mTamGeral;
        try {
            if (mtamIncrem != 0 && mQtdCamposAjustavel != 0) {
                mtamIncrem = (int) (mtamIncrem / mQtdCamposAjustavel);
                mtamArredondamento = mTamPadrao - (mTamGeral + (mtamIncrem * mQtdCamposAjustavel));

            }
        } catch (Exception e) {
            System.out.println("erro 416 ao calcular tamanhoo " + e.getMessage());
        }

        try {

            mArredPendente = mtamArredondamento;

            for (FilterFields filterField : parametrosDados.getFilterFields()) {
                CamposDaTabela definicoesDosCamposModel = fExisteCampo(filterField, parametrosDados.getDefinicoesDosCamposModelList());
                if (definicoesDosCamposModel == null )  {
                    continue;
                }


                mTamGeral += definicoesDosCamposModel.getTamRelatorioPixel();

            }


            for (FilterFields filterField : parametrosDados.getFilterFields()) {
                CamposDaTabela definicoesDosCamposModel = fExisteCampo(filterField, parametrosDados.getDefinicoesDosCamposModelList());
                if (definicoesDosCamposModel == null )  {
                    continue;
                }


//                mTamanho = definicoesDosCamposModel.getTamRelatorioPixel();
                mTamanho = (MetodosStaticos.fConverterPercentualEmPixel(mPageHeight, definicoesDosCamposModel.getTamRelatorioPixel()));


                if (definicoesDosCamposModel.getTamRelatorioFixo() != true) {
                    mTamanho = mTamanho + mtamIncrem + mArredPendente;
                    mArredPendente = 0;

                }
                if (mTamanho < 0) {
//                    System.out.println("304 negativo " + mTamanho);
                    mTamanho = 0;
                }

                bw.write(mSpace21 + "<rectangle" + mBorda + ">");
                bw.write(mSpace25 + "<reportElement x=\"" + (mColuna) + "\" y=\"" + (mTop) + "\" width=\"" +
                        fTestarvalor(mTamanho)
                        + "\" height=\"" + mHeightFieldDuplo + "\"" + fGerarUuid("4b4d9002-6b66-411d-93fc-3538c5c19038") + "/>");
                bw.write(mSpace21 + "</rectangle>");
                mColuna += mTamanho;

            }

            mArredPendente = mtamArredondamento;

            mColuna = 0;

            for (FilterFields filterField : parametrosDados.getFilterFields()) {
                CamposDaTabela definicoesDosCamposModel = fExisteCampo(filterField, parametrosDados.getDefinicoesDosCamposModelList());
                if (definicoesDosCamposModel == null )  {
                    continue;
                }

                mTamanho = (MetodosStaticos.fConverterPercentualEmPixel(mPageHeight, definicoesDosCamposModel.getTamRelatorioPerc()));


                if (definicoesDosCamposModel.getTamRelatorioFixo() != true) {
                    mTamanho = mTamanho + mtamIncrem + mArredPendente;
                    mArredPendente = 0;

                }

                if (mTamanho < 0) {
//                    System.out.println("334 negativo " + mTamanho);
                    mTamanho = 1;
                }
                bw.write(mSpace21 + "<staticText>");
                bw.write(mSpace21 + "<reportElement x=\"" + (mColuna + 1) + "\" y=\"" + (mTop + 1) + "\" width=\""
                        + fTestarvalor(mTamanho - 2) + "\" height=\"" + (mHeightFieldDuplo - 2) + "\"/>");
                bw.write(mSpace21 + "<textElement textAlignment=\"Center\">");
                bw.write(mSpace21 + "<font size=\"8\"/>");
                bw.write(mSpace21 + "<paragraph lineSpacing=\"Single\"/>");
                bw.write(mSpace21 + "</textElement>");
                bw.write(mSpace21 + "<text><![CDATA[" +
                        Biblioteca.removerAcentos(
                                definicoesDosCamposModel.getDescricao()) + "]]></text>");
                bw.write(mSpace21 + "</staticText>");
                mColuna += mTamanho;

            }

        } catch (Exception e) {
            System.out.println("erro 313 " + Arrays.toString(e.getStackTrace()));

        }

    }


    private void fAdicionarDetail(BufferedWriter bw, ParametrosDados parametrosDados) {

        int mColuna = 0;
        int mTamanho;
        int mTop = 0;
        int mArredPendente = 0;
        try {
            mArredPendente = mtamArredondamento;


            for (FilterFields filterField : parametrosDados.getFilterFields()) {
                CamposDaTabela definicoesDosCamposModel = fExisteCampo(filterField, parametrosDados.getDefinicoesDosCamposModelList());
                if (definicoesDosCamposModel == null )  {
                    continue;
                }

                mTamanho = (MetodosStaticos.fConverterPercentualEmPixel(mPageHeight, definicoesDosCamposModel.getTamRelatorioPerc()));


                if (definicoesDosCamposModel.getTamRelatorioFixo() != true) {
                    mTamanho = mTamanho + mtamIncrem + mArredPendente;
                    mArredPendente = 0;

                }


                bw.write(mSpace17 + "<rectangle" + mSemBorda + ">");
                bw.write(mSpace21 + "<reportElement "
                        + " stretchType=\"RelativeToBandHeight\" "

                        + "x=\"" + mColuna + "\" y=\"" + mTop + "\" width=\"" + fTestarvalor(mTamanho)
                        + "\" height=\"" + mHeightField + "\"/>");

                bw.write(mSpace17 + "</rectangle>");
                mColuna += mTamanho;
            }
            mColuna = 0;
            mArredPendente = mtamArredondamento;


            for (FilterFields filterField : parametrosDados.getFilterFields()) {
                CamposDaTabela definicoesDosCamposModel = fExisteCampo(filterField, parametrosDados.getDefinicoesDosCamposModelList());
                if (definicoesDosCamposModel == null )  {
                    continue;
                }

                mTamanho =  (MetodosStaticos.fConverterPercentualEmPixel(mPageHeight, definicoesDosCamposModel.getTamRelatorioPerc()));

                if (definicoesDosCamposModel.getTamRelatorioFixo() != true) {
                    mTamanho = mTamanho + mtamIncrem + mArredPendente;
                    mArredPendente = 0;

                }
/*
                if (definicoesDosCamposModel.getNomeCampo().equals("esx_vl_doc")) {
                    System.out.println("achado" + definicoesDosCamposModel.getNomeCampoApelido());
                }

 */
                String mautoExpand = " isStretchWithOverflow=\"true\" ";
                if (definicoesDosCamposModel.getTamRelatorioFixo()==false) {
                    mautoExpand = " isStretchWithOverflow=\"true\" ";
                } else {
                    mautoExpand = "";

                }
                    if (definicoesDosCamposModel.getMask().length() > 0) {
                    bw.write(mSpace17 +
                            fFormatarMascara(mautoExpand, (definicoesDosCamposModel.getMask().equals("diaSemana") ? "" :
                                            definicoesDosCamposModel.getMask())

                                    , definicoesDosCamposModel.getDataType()));

                } else {
                    bw.write(mSpace17 +
                            fFormatarMascara(mautoExpand, definicoesDosCamposModel.getMask()
                                    , definicoesDosCamposModel.getDataType()));

                }

                if (definicoesDosCamposModel.getTamRelatorioFixo()==false) {

                    if (mTamanho < 0) {
//                        System.out.println("448 negativo " + mTamanho);
                        mTamanho = 1;
                    }

                    bw.write(mSpace21 + "<reportElement "
                            + " stretchType=\"RelativeToBandHeight\" "

                            + "x=\"" + (mColuna + 1) + "\" y=\"" + (mTop + 1) + "\" width=\""
                            + fTestarvalor(mTamanho - 2) + "\" height=\"" + (mHeightField - 2) + "\""
                            + "/>");

                } else {

                    bw.write(mSpace21 + "<reportElement x=\"" + (mColuna + 1) + "\" y=\"" + (mTop + 1) + "\" width=\""
                            + fTestarvalor(mTamanho - 2) + "\" height=\"" + (mHeightField - 2) + "\"/>");

                }

                bw.write(mSpace17 + "<box leftPadding=\"4\"  rightPadding=\"4\">");
                bw.write(mSpace17 + "</box>");

                bw.write(mSpace21 + "<textElement textAlignment=\""
                        + fAlinhamento(definicoesDosCamposModel.getAlinhamento()) + "\" verticalAlignment=\"Middle\">");
                bw.write(mSpace21 + "<font size=\"6\"/>");
                bw.write(mSpace21 + "</textElement>");

                if (definicoesDosCamposModel.getMask().equals("diaSemana")) {
                    bw.write(mSpace21 + "<textFieldExpression><![CDATA[" +
                            "$F{" +
                            fNomeDoCampo(definicoesDosCamposModel.getNomeCampo(), definicoesDosCamposModel.getNovoNome())
                            +"} == null || $F{"
                            + fNomeDoCampo(definicoesDosCamposModel.getNomeCampo(), definicoesDosCamposModel.getNovoNome())
                                +"} <0 "
                               +" || $F{"
                        + fNomeDoCampo(definicoesDosCamposModel.getNomeCampo(), definicoesDosCamposModel.getNovoNome())
                                +"} >6 "
                                +" ? \"\" : "
                            +" new String[]{\"domingo\",\"segunda-feira\",\"terça-feira\",\"quarta-feira\",\"quinta-feira\",\"sexta-feira\",\"sábado\"} [$F{"
                         +   fNomeDoCampo(definicoesDosCamposModel.getNomeCampo(), definicoesDosCamposModel.getNovoNome())
                            + "}.intValue()]]]></textFieldExpression>");


                } else {
                    bw.write(mSpace21 + "<textFieldExpression><![CDATA[$F{" +
                            fNomeDoCampo(definicoesDosCamposModel.getNomeCampo(), definicoesDosCamposModel.getNovoNome())
                            + "}]]></textFieldExpression>");
                }


//                bw.write(mSpace17 + "<property name=\"net.sf.jasperreports.style.box.leftPadding\" value=\"30\"/>");
                bw.write(mSpace17 + "</textField>");
                mColuna += mTamanho;
            }

        } catch (Exception e) {
            System.out.println("erro 406 " + Arrays.toString(e.getStackTrace()));

        }

    }

    private void fZerarVariaveis() {
        mtamIncrem = 0;
        mtamArredondamento = 0;
        mColuna = 0;
        mTamanho = 0;
        mTamGeral = 0;
        mQtdCampos = 0;
        mQtdCamposAjustavel = 0;
        mArredPendente = 0;
    }

    private void fAdicionarGrupo(String pGrupo, String pCabecalho) {


        boolean fJaExiste = false;
        for (int i = 0; i < mGrupos.size(); i++) {
            if (mGrupos.get(i).equals(pGrupo)) {
                fJaExiste = true;
                break;
            }
        }
        if (!fJaExiste) {
            mGrupos.add(pGrupo);
        }
    }


    private int fTestarvalor(int pValor) {
        return (pValor < 1 ? 1 : pValor);

    }

    private String fFormatarMascara(String pComplemento, String pMask, String pTipoCampo) {

        String mRetorno = "";

        if (pMask.length() > 0) {
            if (pMask.equals("date")) {
                mRetorno = "<textField pattern=\"dd/MM/yyyy\">";
            } else if (pMask.equals("datetime")) {
                mRetorno = "<textField pattern=\"dd/MM/yyyy HH:mm:ss\">";
            }

            else if (pMask.equals("valor2Dec")) {
                mRetorno = "<textField isStretchWithOverflow=\"true\" pattern=\"#,##0.00\">";

            } else if (pMask.equals("valor3Dec")) {
                mRetorno = "<textField isStretchWithOverflow=\"true\" pattern=\"#,##0.000\">";

            } else if (pMask.equals("valor4Dec")) {
                mRetorno = "<textField isStretchWithOverflow=\"true\" pattern=\"#,##0.0000\">";
            } else if (pMask.equals("valor5Dec")) {
                mRetorno = "<textField isStretchWithOverflow=\"true\" pattern=\"#,##0.00000\">";

            } else if (pMask.equals("valor6Dec")) {
                mRetorno = "<textField isStretchWithOverflow=\"true\" pattern=\"#,##0.000000\">";

            } else if (pMask.equals("valor7Dec")) {
                mRetorno = "<textField isStretchWithOverflow=\"true\" pattern=\"#,##0.0000000\">";

            } else if (pMask.equals("valor8Dec")) {
                mRetorno = "<textField isStretchWithOverflow=\"true\" pattern=\"#,##0.00000000\">";

            } else if (pMask.equals("valor9Dec")) {
                mRetorno = "<textField isStretchWithOverflow=\"true\" pattern=\"#,##0.000000000\">";

            } else if (pMask.equals("date")) {
                mRetorno = "<textField pattern=\"dd/MM/yyyy\">";
            } else if (pMask.equals("datetime")) {
                mRetorno = "<textField pattern=\"dd/MM/yyyy HH:mm:ss\">";
            } else {
                mRetorno =  "<textField " + pComplemento +" pattern=\"" + pMask + "\">";
            }
        } else if (pTipoCampo.equals("java.util.Date")
                || pTipoCampo.equals("class java.util.Date")
                || pTipoCampo.equals("class java.time.LocalDate")
                || pTipoCampo.equals("class java.time.LocalDateTime")
                || pTipoCampo.equals("java.time.LocalDate")
                || pTipoCampo.equals("java.time.LocalDateTime")


        ) {

            mRetorno = "<textField pattern=\"dd/MM/yyyy HH:mm:ss\">";
        } else if (pTipoCampo.equals("java.lang.Float")
                || pTipoCampo.equals("java.lang.Double")
                || pTipoCampo.equals("class java.lang.Float")
                || pTipoCampo.equals("class java.lang.Double")

                || pTipoCampo.equals("BigigDecimal")
                || pTipoCampo.equals("java.math.BigDecimal")
                || pTipoCampo.equals("class java.lang.double")


        ) {
            mRetorno = "<textField isStretchWithOverflow=\"true\" pattern=\"#,##0.##\">";

        } else {
            mRetorno = "<textField>";

        }
//        System.out.println("retorno " + pTipoCampo + " ret " + mRetorno);
        return mRetorno;

    }

    private String fAlinhamento(String palinhamento) {
        if (palinhamento.equals(MetodosStaticos.campoRel_AlinhaCentro) ||
                palinhamento.equals("C")
        ) {
            return "Center";
        } else if (palinhamento.equals(MetodosStaticos.campoRel_AlinhaDireito) ||
                palinhamento.equals("D")) {
            return "Right";
        } else {
            return "Left";
        }
    }






}
