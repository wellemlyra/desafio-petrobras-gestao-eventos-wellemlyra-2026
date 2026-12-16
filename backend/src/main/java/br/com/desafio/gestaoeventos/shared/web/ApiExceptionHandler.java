package br.com.desafio.gestaoeventos.shared.web;

import br.com.desafio.gestaoeventos.event.application.EventNotFoundException;
import br.com.desafio.gestaoeventos.event.domain.InvalidEventException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(EventNotFoundException.class)
    ProblemDetail notFound(EventNotFoundException exception, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "Evento não encontrado", exception.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalidBody(MethodArgumentNotValidException exception, HttpServletRequest request) {
        List<FieldViolation> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldViolation(error.getField(), error.getDefaultMessage()))
                .toList();
        return invalid(request, "Revise os campos informados.", errors);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ProblemDetail invalidParameters(HandlerMethodValidationException exception, HttpServletRequest request) {
        List<FieldViolation> errors = exception.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> new FieldViolation(
                                result.getMethodParameter().getParameterName(),
                                error.getDefaultMessage())))
                .toList();
        return invalid(request, "Revise os parâmetros da consulta.", errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail invalidConstraint(ConstraintViolationException exception, HttpServletRequest request) {
        List<FieldViolation> errors = exception.getConstraintViolations().stream()
                .map(violation -> new FieldViolation(violation.getPropertyPath().toString(), violation.getMessage()))
                .toList();
        return invalid(request, "Revise os parâmetros da consulta.", errors);
    }

    @ExceptionHandler({
            InvalidEventException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    ProblemDetail badRequest(Exception exception, HttpServletRequest request) {
        String detail = exception instanceof InvalidEventException
                ? exception.getMessage()
                : "O corpo ou os parâmetros da requisição são inválidos.";
        return problem(HttpStatus.BAD_REQUEST, "Requisição inválida", detail, request);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail conflict(ObjectOptimisticLockingFailureException exception, HttpServletRequest request) {
        return problem(
                HttpStatus.CONFLICT,
                "Conflito de atualização",
                "Este evento foi alterado por outra operação. Recarregue os dados e tente de novo.",
                request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail integrity(DataIntegrityViolationException exception, HttpServletRequest request) {
        log.warn("Restrição de integridade ao processar {}", request.getRequestURI());
        return problem(
                HttpStatus.CONFLICT,
                "Dados inconsistentes",
                "Não foi possível gravar o evento com os dados informados.",
                request);
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail unexpected(Exception exception, HttpServletRequest request) {
        log.error("Falha inesperada em {}", request.getRequestURI(), exception);
        return problem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno",
                "Não foi possível concluir a operação. Tente novamente.",
                request);
    }

    private static ProblemDetail invalid(HttpServletRequest request, String detail, List<FieldViolation> errors) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Dados inválidos", detail, request);
        problem.setProperty("errors", errors);
        return problem;
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}
