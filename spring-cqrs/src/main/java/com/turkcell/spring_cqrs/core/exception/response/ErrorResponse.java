package com.turkcell.spring_cqrs.core.exception.response;

public record ErrorResponse(
        int statusCode,
        String message
) {
}
