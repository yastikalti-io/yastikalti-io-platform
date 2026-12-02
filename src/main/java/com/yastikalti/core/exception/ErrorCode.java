package com.yastikalti.core.exception;

import org.springframework.http.HttpStatus;

// Tüm servislerde ortak kullanılacak standart hata kodları ve varsayılan Türkçe mesajları.
public enum ErrorCode {
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "CORE_400", "Geçersiz istek."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "CORE_401", "Kimlik doğrulaması gerekli."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "CORE_403", "Bu işlem için yetkiniz bulunmuyor."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "CORE_404", "Aranan kayıt bulunamadı."),
    CONFLICT(HttpStatus.CONFLICT, "CORE_409", "Kayıt üzerinde çakışan bir güncelleme tespit edildi."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "CORE_500", "Beklenmeyen bir hata oluştu.");

    private final HttpStatus status;
    private final String code;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String code, String defaultMessage) {
        this.status = status;
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}