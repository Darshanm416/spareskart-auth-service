package com.spareparts.auth.web.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresInMs) {}
