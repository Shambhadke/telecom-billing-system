package com.nexustel.common;

public record ErrorBody(boolean success, int statusCode, String message) {
    public static ErrorBody of(int status, String message) {
        return new ErrorBody(false, status, message);
    }
}
