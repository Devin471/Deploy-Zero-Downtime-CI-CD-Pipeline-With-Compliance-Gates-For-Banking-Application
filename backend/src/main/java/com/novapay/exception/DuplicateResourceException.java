package com.novapay.exception;

/**
 * Custom Exception for duplicate resource scenarios
 */
public class DuplicateResourceException extends RuntimeException {

    private String errorCode;

    public DuplicateResourceException(String message) {
        super(message);
        this.errorCode = "DUPLICATE_RESOURCE";
    }

    public DuplicateResourceException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
