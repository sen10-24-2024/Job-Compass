package com.vibecoding.jobcompass.common.api;

import com.vibecoding.jobcompass.common.web.RequestIdContext;

import java.time.OffsetDateTime;

public class ApiResponse<T> {

    private String code;
    private String message;
    private T data;
    private String requestId;
    private OffsetDateTime timestamp;

    public ApiResponse() {
    }

    public ApiResponse(String code, String message, T data, String requestId, OffsetDateTime timestamp) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.requestId = requestId;
        this.timestamp = timestamp;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>("0", "OK", data, RequestIdContext.getRequestId(), OffsetDateTime.now());
    }

    public static <T> ApiResponse<T> success() {
        return success(null);
    }

    public static <T> ApiResponse<T> fail(String code, String message) {
        return new ApiResponse<>(code, message, null, RequestIdContext.getRequestId(), OffsetDateTime.now());
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public OffsetDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(OffsetDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
