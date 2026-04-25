package com.lan.gestioncobros.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public class ApiError {

    private OffsetDateTime timestamp;
    private int status;
    private String code;
    private String detail;
    private String path;
    private List<Map<String, String>> errors;

    public ApiError(int status, String code, String detail, String path) {
        this.timestamp = OffsetDateTime.now();
        this.status = status;
        this.code = code;
        this.detail = detail;
        this.path = path;
    }

    public OffsetDateTime getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public String getDetail() {
        return detail;
    }

    public String getPath() {
        return path;
    }

    public void setErrors(List<Map<String, String>> errors) {
        this.errors = errors;
    }

    public List<Map<String, String>> getErrors() {
        return errors == null ? List.of() : errors;
    }
}