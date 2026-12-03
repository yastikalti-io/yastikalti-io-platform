package com.yastikalti.core.web.advice;

import com.yastikalti.core.autoconfigure.YastikaltiCoreProperties;
import com.yastikalti.core.exception.BusinessException;
import com.yastikalti.core.exception.ErrorCode;
import com.yastikalti.core.exception.ResourceNotFoundException;
import com.yastikalti.core.web.response.ApiResponse;
import com.yastikalti.core.web.response.ApiResponse.ErrorDetails;
import com.yastikalti.core.web.response.ApiResponse.FieldViolation;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final YastikaltiCoreProperties properties;

    public GlobalExceptionHandler() {
        this(new YastikaltiCoreProperties());
    }

    @Autowired
    public GlobalExceptionHandler(YastikaltiCoreProperties properties) {
        this.properties = properties != null ? properties : new YastikaltiCoreProperties();
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        ErrorDetails details = ErrorDetails.of(errorCode.getCode(), ex.getMessage());
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ApiResponse.error(details, currentCorrelationId()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(ResourceNotFoundException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        ErrorDetails details = ErrorDetails.of(errorCode.getCode(), ex.getMessage());
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ApiResponse.error(details, currentCorrelationId()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        List<FieldViolation> violations = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> new FieldViolation(err.getField(), err.getDefaultMessage()))
                .toList();

        ErrorCode errorCode = ErrorCode.BAD_REQUEST;
        ErrorDetails details = ErrorDetails.withFieldErrors(
                errorCode.getCode(),
                "Doğrulama hatası oluştu.",
                violations
        );

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ApiResponse.error(details, currentCorrelationId()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleMessageNotReadable(HttpMessageNotReadableException ex) {
        String correlationId = currentCorrelationId();
        log.warn("Malformed or unreadable request body [correlationId={}]: {}", correlationId, ex.getMessage());
        ErrorCode errorCode = ErrorCode.BAD_REQUEST;
        ErrorDetails details = ErrorDetails.of(
                errorCode.getCode(),
                "İstek gövdesi okunamadı veya geçersiz formatta."
        );
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ApiResponse.error(details, correlationId));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(Exception ex) {
        String correlationId = currentCorrelationId();
        log.error("Unhandled exception occurred [correlationId={}]", correlationId, ex);
        ErrorCode errorCode = ErrorCode.INTERNAL_ERROR;
        ErrorDetails details = ErrorDetails.of(errorCode.getCode(), errorCode.getDefaultMessage());
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ApiResponse.error(details, correlationId));
    }

    private String currentCorrelationId() {
        return MDC.get(properties.getCorrelationIdMdcKey());
    }
}
