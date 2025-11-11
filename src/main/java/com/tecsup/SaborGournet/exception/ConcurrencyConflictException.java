package com.tecsup.SaborGournet.exception;

public class ConcurrencyConflictException extends RuntimeException {
    public ConcurrencyConflictException(String message, Throwable cause) { super(message, cause); }
}
