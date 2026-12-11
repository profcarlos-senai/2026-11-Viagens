package br.senai.viagens.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(RegraNegocioException.class)
    ResponseEntity<ProblemDetail> regra(RegraNegocioException e, HttpServletRequest request) {
        ProblemDetail p=problem(e.getStatusCode(),e.getReason(),request);
        p.setProperty("codigo",e.getCodigo());
        return ResponseEntity.status(e.getStatusCode()).body(p);
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ProblemDetail> status(ResponseStatusException e,HttpServletRequest request) {
        ProblemDetail p=problem(e.getStatusCode(),e.getReason(),request);
        String codigo=e instanceof RegraNegocioException regra ? regra.getCodigo() : codigoDaRegra(e.getReason(),request.getRequestURI());
        if(codigo!=null) p.setProperty("codigo",codigo);
        return ResponseEntity.status(e.getStatusCode()).body(p);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ProblemDetail> integridade(DataIntegrityViolationException e,HttpServletRequest request) {
        ProblemDetail p=problem(HttpStatus.CONFLICT,"Conflito de integridade com outro registro.",request);
        p.setProperty("codigo","RN-EX-03");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(p);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDetail> validacao(MethodArgumentNotValidException e,HttpServletRequest request) {
        ProblemDetail p=problem(HttpStatus.BAD_REQUEST,"Um ou mais campos são inválidos.",request);
        List<Object> erros=e.getBindingResult().getFieldErrors().stream()
                .map(x -> (Object) java.util.Map.of("campo",x.getField(),"mensagem",x.getDefaultMessage()==null?"valor inválido":x.getDefaultMessage())).toList();
        p.setProperty("erros",erros);
        if(!e.getBindingResult().getFieldErrors().isEmpty()) {
            String codigo=codigoValidacao(request.getRequestURI(),e.getBindingResult().getFieldErrors().getFirst().getField());
            if(codigo!=null) p.setProperty("codigo",codigo);
        }
        return ResponseEntity.badRequest().body(p);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ProblemDetail> jsonInvalido(HttpMessageNotReadableException e,HttpServletRequest request) {
        ProblemDetail p=problem(HttpStatus.BAD_REQUEST,"JSON inválido ou valor fora do formato esperado.",request);
        if(request.getRequestURI().startsWith("/api/v1/carros")) p.setProperty("codigo","RN-CA-02");
        return ResponseEntity.badRequest().body(p);
    }

    private ProblemDetail problem(HttpStatusCode status,String detail,HttpServletRequest request) {
        ProblemDetail p=ProblemDetail.forStatusAndDetail(status,detail==null?"Requisição inválida.":detail);
        p.setTitle(HttpStatus.valueOf(status.value()).getReasonPhrase());
        p.setInstance(java.net.URI.create(request.getRequestURI()));
        return p;
    }

    private String codigoDaRegra(String detalhe,String caminho) {
        if(detalhe==null) return null;
        if(detalhe.contains("unidade informada não existe")) return caminho.contains("funcionarios") ? "RN-FU-04" : "RN-CA-04";
        if(detalhe.contains("funcionário informado não existe")) return "RN-CR-01";
        if(detalhe.contains("cidade e UF")) return "RN-UN-03";
        if(detalhe.contains("unidade que possua")) return "RN-UN-04";
        if(detalhe.contains("CPF ou e-mail")) return "RN-FU-03";
        if(detalhe.contains("funcionário que seja motorista")) return "RN-FU-05";
        if(detalhe.contains("Placa já cadastrada")) return "RN-CA-03";
        if(detalhe.contains("carro que esteja associado")) return "RN-CA-05";
        if(detalhe.contains("motorista não pode ser carona") || detalhe.contains("motorista não pode constar")) return "RN-CR-03";
        if(detalhe.contains("cadastrado como carona nesta viagem")) return "RN-CR-02";
        if(detalhe.contains("período sobreposto") && detalhe.contains("funcionário")) return "RN-CR-04";
        if(detalhe.contains("etapa deve estar dentro")) return "RN-ET-02";
        if(detalhe.contains("dataSaida deve")) return "RN-ET-01";
        if(detalhe.contains("conflita com outra etapa")) return "RN-ET-03";
        if(detalhe.contains("etapa conflita")) return "RN-ET-03";
        if(detalhe.contains("etapa fora da viagem")) return "RN-VI-06";
        if(detalhe.contains("carona.")) return "RN-VI-08";
        if(detalhe.contains("carro já possui viagem")) return "RN-VI-03";
        if(detalhe.contains("motorista já possui viagem")) return "RN-VI-04";
        if(detalhe.contains("motorista já está como carona")) return "RN-CR-05";
        if(detalhe.contains("dataRetorno deve")) return "RN-VI-01";
        if(detalhe.contains("motorista informado") || detalhe.contains("carro informado")) return "RN-VI-02";
        if(detalhe.contains("etapa")) return "RN-ET-05";
        return null;
    }

    private String codigoValidacao(String caminho,String campo) {
        if(caminho.startsWith("/api/v1/unidades") && (campo.equals("cidade") || campo.equals("uf"))) return "RN-UN-01";
        if(caminho.startsWith("/api/v1/funcionarios") && campo.equals("cpf")) return "RN-FU-01";
        if(caminho.startsWith("/api/v1/funcionarios") && campo.equals("email")) return "RN-FU-02";
        if(caminho.startsWith("/api/v1/carros") && campo.equals("ano")) return "RN-CA-01";
        if(caminho.startsWith("/api/v1/carros") && campo.equals("combustivel")) return "RN-CA-02";
        if(caminho.startsWith("/api/v1/viagens") && campo.equals("ufDestino")) return "RN-VI-05";
        if(caminho.contains("/etapas") && campo.equals("uf")) return "RN-ET-04";
        return null;
    }
}
