package com.yastikalti.core.web.advice;

import com.yastikalti.core.autoconfigure.YastikaltiCoreProperties;
import com.yastikalti.core.exception.ErrorCode;
import com.yastikalti.core.web.response.ApiResponse;
import com.yastikalti.core.web.response.ApiResponse.ErrorDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// JPA/ORM katmanına özgü istisnaları GlobalExceptionHandler'dan ayrı tutarak JPA kullanmayan servisleri korur.
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class JpaExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(JpaExceptionHandler.class);

    private final YastikaltiCoreProperties properties;

    public JpaExceptionHandler() {
        this(new YastikaltiCoreProperties());
    }

    @Autowired
    public JpaExceptionHandler(YastikaltiCoreProperties properties) {
        this.properties = properties != null ? properties : new YastikaltiCoreProperties();
    }

    // @Version optimistik kilitlenme çakışmalarını yakalayıp 409 Conflict yanıtı döner.
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Void>> handleOptimisticLockingFailure(ObjectOptimisticLockingFailureException ex) {
        String correlationId = MDC.get(properties.getCorrelationIdMdcKey());
        log.warn("Optimistic locking conflict [correlationId={}]: {}", correlationId, ex.getMessage());
        ErrorCode errorCode = ErrorCode.CONFLICT;
        ErrorDetails details = ErrorDetails.of(errorCode.getCode(), errorCode.getDefaultMessage());
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ApiResponse.error(details, correlationId));
    }
}
