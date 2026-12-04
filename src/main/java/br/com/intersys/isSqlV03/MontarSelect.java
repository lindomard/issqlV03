package br.com.intersys.isSqlV03;



import br.com.intersys.isSqlV03.model.FilterFields;

import java.util.List;

public class MontarSelect {


    public String montarSelect(List<FilterFields> filterFieldsList) {
        String mCamposSelect = "";
        String mVirg = "";
        for (FilterFields filterFields : filterFieldsList) {
            mCamposSelect += mVirg + filterFields.getFieldName()+" as "+filterFields.getNomeCampoNovo() ;
            mVirg = " , ";
        }


        return mCamposSelect;
    }

}
