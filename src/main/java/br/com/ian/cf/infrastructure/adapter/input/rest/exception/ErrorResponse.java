package br.com.ian.cf.infrastructure.adapter.input.rest.exception;

public record ErrorResponse(
    int status,
    String message
) {}