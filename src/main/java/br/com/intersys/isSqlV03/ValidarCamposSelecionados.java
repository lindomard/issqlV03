package br.com.intersys.isSqlV03;




import br.com.intersys.isSqlV03.model.CamposDaTabela;
import br.com.intersys.isSqlV03.model.FilterFields;
import net.sf.jasperreports.engine.util.JsonUtil;

import java.util.ArrayList;
import java.util.List;

public class ValidarCamposSelecionados {

    public List<FilterFields> validarCamposSelecionados(List<CamposDaTabela> camposDaTabelaList, List<FilterFields> filterFieldsList) {
        if (filterFieldsList==null) {
            filterFieldsList = new ArrayList<>();
        }
        if (filterFieldsList.size() < 1) {
            for (CamposDaTabela camposDaTabela : camposDaTabelaList) {
                if (camposDaTabela.getNivel() == 0 && camposDaTabela.geteTransient()==false) {


                    filterFieldsList.add(new FilterFields(camposDaTabela.getNomeCampoApelido()
                            , camposDaTabela.getNomeCampo()
                            , Double.valueOf(camposDaTabela.getTamanho())
                            , camposDaTabela.getDescricao()
                            , camposDaTabela.getAlinhamento()
                            , camposDaTabela.getMask()
                            , (camposDaTabela.getNivel()==0 ? "root" : camposDaTabela.getNomeTabela())
                            , camposDaTabela.getNomeTabelaAlias()
                            , (camposDaTabela.getNivel()==0 ? "" : camposDaTabela.getNomeTabela())+camposDaTabela.getNomeCampo()
                            )
                    );

                }


            }
        } else {

            for (int i = 0; i < filterFieldsList.size(); i++) {

                if (!this.fCampoExiste(camposDaTabelaList, filterFieldsList.get(i))) {

                    filterFieldsList.remove(i);
                    i--;
                }


            }

        }
        return filterFieldsList;
    }


    private boolean fCampoExiste(List<CamposDaTabela> camposDaTabelaList, FilterFields filterFields) {


        if (camposDaTabelaList != null) {
            CamposDaTabela campos = camposDaTabelaList.stream()
                    .filter(campo ->  filterFields.getFieldApelido().toLowerCase().equals(campo.getNomeCompletoCampo().toLowerCase())
                    && campo.geteTransient()==false)
                    .findAny()
                    .orElse(null);
            if (campos != null) {
                filterFields.setFieldName(campos.getNomeCampo());;
                filterFields.setTabela(campos.getNivel()==0 ? "root" : campos.getNomeTabela());;
                filterFields.setTabelaAlias(campos.getNomeTabelaAlias());
                filterFields.setNomeCampoNovo((campos.getNivel()==0 ? "" : campos.getNomeTabelaAlias())+campos.getNomeCampo());

                return true;
            }
        }
        return false;
    }


}
