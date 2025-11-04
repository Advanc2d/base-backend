package com.base.backend.global.response;

public record ApiResponse<T>(T data, String message) {
}