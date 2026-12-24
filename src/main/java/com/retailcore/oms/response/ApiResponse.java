package com.retailcore.oms.response;

import java.util.List;

public record ApiResponse<T>(boolean success, int statusCode, String message, T data, List<String> error) {
    public static <T> ApiResponse<T> ok(int status, String message, T data) {
        return new ApiResponse<>(true, status, message, data, null);
    }

    public static ApiResponse<Void> fail(int status, String message) {
        return new ApiResponse<>(false, status, message, null, List.of(message));
    }
}
