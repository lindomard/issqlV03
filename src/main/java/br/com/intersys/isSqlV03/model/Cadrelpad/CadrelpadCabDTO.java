package br.com.intersys.isSqlV03.model.Cadrelpad;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public class CadrelpadCabDTO {

    private Long rpcId;

    private Long rpcIdUsr = 0L;

    private String rpcForm = "_";

    private String rpcNome = "_";

    private Date rpcDathorInc;

    private Long rpcCodusrInc = 0L;

    private String rpcOrigemInc;

    private Date rpcDathorUeve;

    private Long rpcCodusrUeve = 0L;

    private String rpcOrigemUeve;

    private Long rpcRelPaisagem = 0L;

    private Long rpcRelatorio = 0L;

    private Set<CadrelpadCamposDTO> cadrelpadCampos  = new HashSet<>();

    private Set<CadrelpadFiltrarDTO> cadrelpadFiltrar  = new HashSet<>();


    public Long getRpcId() {
        return rpcId;
    }

    public void setRpcId(Long rpcId) {
        this.rpcId = rpcId;
    }

    public Long getRpcIdUsr() {
        return rpcIdUsr;
    }

    public void setRpcIdUsr(Long rpcIdUsr) {
        this.rpcIdUsr = rpcIdUsr;
    }

    public String getRpcForm() {
        return rpcForm;
    }

    public void setRpcForm(String rpcForm) {
        this.rpcForm = rpcForm;
    }

    public String getRpcNome() {
        return rpcNome;
    }

    public void setRpcNome(String rpcNome) {
        this.rpcNome = rpcNome;
    }

    public Date getRpcDathorInc() {
        return rpcDathorInc;
    }

    public void setRpcDathorInc(Date rpcDathorInc) {
        this.rpcDathorInc = rpcDathorInc;
    }

    public Long getRpcCodusrInc() {
        return rpcCodusrInc;
    }

    public void setRpcCodusrInc(Long rpcCodusrInc) {
        this.rpcCodusrInc = rpcCodusrInc;
    }

    public String getRpcOrigemInc() {
        return rpcOrigemInc;
    }

    public void setRpcOrigemInc(String rpcOrigemInc) {
        this.rpcOrigemInc = rpcOrigemInc;
    }

    public Date getRpcDathorUeve() {
        return rpcDathorUeve;
    }

    public void setRpcDathorUeve(Date rpcDathorUeve) {
        this.rpcDathorUeve = rpcDathorUeve;
    }

    public Long getRpcCodusrUeve() {
        return rpcCodusrUeve;
    }

    public void setRpcCodusrUeve(Long rpcCodusrUeve) {
        this.rpcCodusrUeve = rpcCodusrUeve;
    }

    public String getRpcOrigemUeve() {
        return rpcOrigemUeve;
    }

    public void setRpcOrigemUeve(String rpcOrigemUeve) {
        this.rpcOrigemUeve = rpcOrigemUeve;
    }

    public Long getRpcRelPaisagem() {
        return rpcRelPaisagem;
    }

    public void setRpcRelPaisagem(Long rpcRelPaisagem) {
        this.rpcRelPaisagem = rpcRelPaisagem;
    }

    public Long getRpcRelatorio() {
        return rpcRelatorio;
    }

    public void setRpcRelatorio(Long rpcRelatorio) {
        this.rpcRelatorio = rpcRelatorio;
    }

    public Set<CadrelpadCamposDTO> getCadrelpadCampos() {
        return cadrelpadCampos;
    }

    public void setCadrelpadCampos(Set<CadrelpadCamposDTO> cadrelpadCampos) {
        this.cadrelpadCampos = cadrelpadCampos;
    }

    public Set<CadrelpadFiltrarDTO> getCadrelpadFiltrar() {
        return cadrelpadFiltrar;
    }

    public void setCadrelpadFiltrar(Set<CadrelpadFiltrarDTO> cadrelpadFiltrar) {
        this.cadrelpadFiltrar = cadrelpadFiltrar;
    }
}
