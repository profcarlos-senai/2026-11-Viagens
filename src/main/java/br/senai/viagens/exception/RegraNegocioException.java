package br.senai.viagens.exception;

import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

public class RegraNegocioException extends ResponseStatusException {
    private final String codigo;
    public RegraNegocioException(HttpStatusCode status, String codigo, String mensagem) {
        super(status, mensagem);
        this.codigo=codigo;
    }
    public String getCodigo() { return codigo; }
}
