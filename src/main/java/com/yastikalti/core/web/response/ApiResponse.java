package com.yastikalti.core.web.response;

import java.time.Instant;
import java.util.List;

// Tüm servis yanıtlarını tek bir standart zarfta (başarı durumu, veri, hata ve correlation ID) taşıyan kayıt.
public record ApiResponse<T>(
        boolean success,
        T data,
        ErrorDetails error,
        String correlationId,
        Instant timestamp
) {

    // Başarılı işlem verisi ve correlation ID ile standart ApiResponse nesnesi üretir.
    public static <T> ApiResponse<T> success(T data, String correlationId) {
        return new ApiResponse<>(true, data, null, correlationId, Instant.now());
    }

    // Hata detayları ve correlation ID ile standart hata yanıtı üretir.
    public static <T> ApiResponse<T> error(ErrorDetails error, String correlationId) {
        return new ApiResponse<>(false, null, error, correlationId, Instant.now());
    }

    // Hata kodunu, açıklamayı ve varsa alan bazlı doğrulama ihlallerini taşıyan kayıt.
    public record ErrorDetails(
            String code,
            String message,
            List<FieldViolation> fieldErrors
    ) {
        // Alan hatası içermeyen temel bir ErrorDetails nesnesi oluşturur.
        public static ErrorDetails of(String code, String message) {
            return new ErrorDetails(code, message, List.of());
        }

        // Alan bazlı doğrulama ihlalleriyle birlikte ErrorDetails nesnesi oluşturur.
        public static ErrorDetails withFieldErrors(String code, String message, List<FieldViolation> fieldErrors) {
            return new ErrorDetails(code, message, fieldErrors);
        }
    }

    // Hatalı gelen istek alanını ve o alana ait doğrulama mesajını temsil eden kayıt.
    public record FieldViolation(
            String field,
            String message
    ) {
    }
}