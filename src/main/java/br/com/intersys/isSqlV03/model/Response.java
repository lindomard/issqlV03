package br.com.intersys.isSqlV03.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.io.OutputStream;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Response {


    private String messageProgramador;
    private String success;
    private String error;
    private String jSonRest;

    private Long idNumber;
    private String idString;
    private Long status;
    private Boolean notFound = null;

    private Object objeto;
    private OutputStream objetoStream;

    public String getMessageProgramador() {
        return messageProgramador;
    }

    public void setMessageProgramador(String messageProgramador) {
        this.messageProgramador = messageProgramador;
    }

    public String getSuccess() {
        return success;
    }

    public void setSuccess(String success) {
        this.success = success;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getjSonRest() {
        return jSonRest;
    }

    public void setjSonRest(String jSonRest) {
        this.jSonRest = jSonRest;
    }

    public Long getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(Long idNumber) {
        this.idNumber = idNumber;
    }

    public String getIdString() {
        return idString;
    }

    public void setIdString(String idString) {
        this.idString = idString;
    }

    public Long getStatus() {
        return status;
    }

    public void setStatus(Long status) {
        this.status = status;
    }

    public Object getObjeto() {
        return objeto;
    }

    public void setObjeto(Object objeto) {
        this.objeto = objeto;
    }


    public OutputStream getObjetoStream() {
        return objetoStream;
    }

    public void setObjetoStream(OutputStream objetoStream) {
        this.objetoStream = objetoStream;
    }

    public Boolean getNotFound() {
        return notFound;
    }

    public void setNotFound(Boolean notFound) {
        this.notFound = notFound;
    }

}
