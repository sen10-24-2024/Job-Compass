package com.vibecoding.jobcompass.common.exception;

public class AiTimeoutException extends AiServiceException {

    public AiTimeoutException(String message) {
        super("C2002", message);
    }

    public AiTimeoutException(String message, Throwable cause) {
        super("C2002", message, 504, cause);
    }
}
