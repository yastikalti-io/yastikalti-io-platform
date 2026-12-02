package com.yastikalti.core.exception;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resourceName, Object id) {
        super(ErrorCode.NOT_FOUND, "%s bulunamadı: id=%s".formatted(resourceName, id));
    }
}