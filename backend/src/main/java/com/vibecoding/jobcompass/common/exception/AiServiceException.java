package com.vibecoding.jobcompass.common.exception;

public class AiServiceException extends RuntimeException {

    private final String code;
    private final Integer upstreamStatus;

    public AiServiceException(String message) {
        this("C2001", message, null, null);
    }

    public AiServiceException(String code, String message) {
        this(code, message, null, null);
    }

    public AiServiceException(String code, String message, Integer upstreamStatus, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.upstreamStatus = upstreamStatus;
    }

    public String getCode() {
        return code;
    }

    public Integer getUpstreamStatus() {
        return upstreamStatus;
    }
}
