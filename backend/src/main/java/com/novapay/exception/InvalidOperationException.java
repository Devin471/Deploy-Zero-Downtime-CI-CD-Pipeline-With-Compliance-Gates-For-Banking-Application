package com.novapay.exception;

/**
 * Custom Exception for invalid operations
 */
public class InvalidOperationException extends RuntimeException {

    private String errorCode;

    public InvalidOperationException(String message) {
        super(message);
        this.errorCode = "INVALID_OPERATION";
    }

    public InvalidOperationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
