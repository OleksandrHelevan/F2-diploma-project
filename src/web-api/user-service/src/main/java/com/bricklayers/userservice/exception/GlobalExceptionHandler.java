package com.bricklayers.userservice.exception;

import com.bricklayers.userservice.service.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestValueException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.Map;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  GlobalExceptionHandler
  @version  1.0.0
  @since 12.12.2026
*/
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final MessageService messages;

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ProblemDetail> handleBusiness(BusinessException e, HttpServletRequest request) {
        ErrorCode errorCode = e.getErrorCode();
        if (errorCode.status().is5xxServerError()) {
            log.error("{} on {}", errorCode, request.getRequestURI(), e);
        } else {
            log.debug("{} on {}: {}", errorCode, request.getRequestURI(), e.getMessage());
        }
        return respond(problem(errorCode, messages.get(e.getMessageKey(), e.getMessageArgs()),
                request.getRequestURI()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException e, HttpServletRequest request) {
        return respond(problem(ErrorCode.ACCESS_DENIED, messages.get(ErrorCode.ACCESS_DENIED.detailKey()),
                request.getRequestURI()));
    }

    @ExceptionHandler(PropertyReferenceException.class)
    ResponseEntity<ProblemDetail> handleUnknownProperty(PropertyReferenceException e, HttpServletRequest request) {
        return respond(problem(ErrorCode.INVALID_REQUEST,
                messages.get("error.request.unknown-property", e.getPropertyName()), request.getRequestURI()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ProblemDetail> handleDataIntegrity(DataIntegrityViolationException e, HttpServletRequest request) {
        log.warn("Data integrity violation on {}", request.getRequestURI(), e);
        return respond(problem(ErrorCode.CONFLICT, messages.get("error.data-integrity"), request.getRequestURI()));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ProblemDetail> handleOptimisticLock(OptimisticLockingFailureException e, HttpServletRequest request) {
        return respond(problem(ErrorCode.CONFLICT, messages.get("error.optimistic-lock"), request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> handleUnexpected(Exception e, HttpServletRequest request) {
        log.error("Unexpected error on {}", request.getRequestURI(), e);
        return respond(problem(ErrorCode.INTERNAL_ERROR, messages.get(ErrorCode.INTERNAL_ERROR.detailKey()),
                request.getRequestURI()));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        List<Map<String, Object>> errors = e.getBindingResult().getFieldErrors().stream()
                .map(GlobalExceptionHandler::toError)
                .toList();
        ProblemDetail problem = problem(ErrorCode.VALIDATION_FAILED,
                messages.get("error.validation.fields", errors.size()), path(request));
        problem.setProperty("errors", errors);
        return ResponseEntity.status(problem.getStatus()).body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException e,
                                                                            HttpHeaders headers, HttpStatusCode status,
                                                                            WebRequest request) {
        List<Map<String, Object>> errors = e.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> Map.<String, Object>of(
                                "field", String.valueOf(result.getMethodParameter().getParameterName()),
                                "message", String.valueOf(error.getDefaultMessage()))))
                .toList();
        ProblemDetail problem = problem(ErrorCode.VALIDATION_FAILED,
                messages.get("error.validation.parameters", errors.size()), path(request));
        problem.setProperty("errors", errors);
        return ResponseEntity.status(problem.getStatus()).body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        ResponseEntity<Object> response = super.handleExceptionInternal(e, body, headers, statusCode, request);
        if (response != null && response.getBody() instanceof ProblemDetail problem
                && (problem.getProperties() == null || !problem.getProperties().containsKey("code"))) {
            ErrorCode errorCode = ErrorCode.fromStatus(statusCode.value());
            problem.setTitle(messages.get(errorCode.titleKey()));
            problem.setDetail(frameworkDetail(e, errorCode));
            ProblemDetails.decorate(problem, errorCode, path(request));
        }
        return response;
    }

    private String frameworkDetail(Exception e, ErrorCode errorCode) {
        return switch (e) {
            case HttpMessageNotReadableException ignored -> messages.get("error.request.unreadable");
            case TypeMismatchException mismatch -> messages.get("error.request.type-mismatch",
                    String.valueOf(mismatch.getPropertyName()));
            case MissingServletRequestParameterException missing -> messages.get("error.request.missing-parameter",
                    missing.getParameterName());
            case MissingRequestValueException ignored -> messages.get("error.request.missing-value");
            case HttpRequestMethodNotSupportedException method -> messages.get("error.request.method-not-supported",
                    method.getMethod());
            case HttpMediaTypeNotSupportedException media -> messages.get("error.request.unsupported-media-type",
                    String.valueOf(media.getContentType()));
            case HttpMediaTypeNotAcceptableException ignored -> messages.get("error.request.not-acceptable");
            case NoResourceFoundException ignored -> messages.get("error.request.not-found");
            case NoHandlerFoundException ignored -> messages.get("error.request.not-found");
            default -> messages.get(errorCode.detailKey());
        };
    }

    private ProblemDetail problem(ErrorCode errorCode, String detail, String path) {
        return ProblemDetails.of(errorCode, messages.get(errorCode.titleKey()), detail, path);
    }

    private static Map<String, Object> toError(FieldError error) {
        return Map.of(
                "field", error.getField(),
                "message", String.valueOf(error.getDefaultMessage()),
                "rejectedValue", String.valueOf(error.getRejectedValue()));
    }

    private static ResponseEntity<ProblemDetail> respond(ProblemDetail problem) {
        return ResponseEntity.status(problem.getStatus()).body(problem);
    }

    private static String path(WebRequest request) {
        return request instanceof ServletWebRequest servletRequest
                ? servletRequest.getRequest().getRequestURI()
                : null;
    }
}
