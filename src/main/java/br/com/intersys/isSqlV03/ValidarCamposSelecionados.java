package br.com.intersys.isSqlV03;




import br.com.intersys.isSqlV03.model.CamposDaTabela;
import br.com.intersys.isSqlV03.model.FilterFields;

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
                            , camposDaTabela.getMask()));

                }


            }
        } else {

            for (int i = 0; i < filterFieldsList.size(); i++) {

                if (!this.fCampoExiste(camposDaTabelaList, filterFieldsList.get(i))) {
                    filterFieldsList.remove(i);
                }


            }

        }

        return filterFieldsList;
    }


    private boolean fCampoExiste(List<CamposDaTabela> camposDaTabelaList, FilterFields filterFields) {

        if (camposDaTabelaList != null) {
            CamposDaTabela campos = camposDaTabelaList.stream()
                    .filter(campo ->  filterFields.getFieldApelido().equals(campo.getNomeCompletoCampo())
                    && campo.geteTransient()==false)
                    .findAny()
                    .orElse(null);
            if (campos != null) {
                filterFields.setFieldName(campos.getNomeCampo());;
                return true;
            }
        }
        return false;
    }


}
