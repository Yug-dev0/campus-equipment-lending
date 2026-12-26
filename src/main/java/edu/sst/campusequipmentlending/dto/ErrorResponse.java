package edu.sst.campusequipmentlending.dto;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ErrorResponse {

    private Integer status;
    private String message;
    private String path;
    private Map<String, String> errors;

    public ErrorResponse() {
        this.errors = Collections.emptyMap();
    }

    public ErrorResponse(Integer status, String message, String path, Map<String, String> errors) {
        this.status = status;
        this.message = message;
        this.path = path;
        this.errors = errors != null ? new LinkedHashMap<>(errors) : Collections.emptyMap();
    }

    public static ErrorResponse of(int status, String message, String path) {
        return new ErrorResponse(status, message, path, Collections.emptyMap());
    }

    public static ErrorResponse of(int status, String message, String path, Map<String, String> errors) {
        return new ErrorResponse(status, message, path, errors);
    }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public Map<String, String> getErrors() { return errors; }
    public void setErrors(Map<String, String> errors) {
        this.errors = errors != null ? new LinkedHashMap<>(errors) : Collections.emptyMap();
    }
}
