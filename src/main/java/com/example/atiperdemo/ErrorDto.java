package com.example.atiperdemo;

public record ErrorDto(
        Integer status,
        String message
) {
}