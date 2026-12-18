package com.businessweb.backend.error;

import java.time.Instant;

public record ErrorResponse(
    String code,
    String message,
    String detail,
    Instant timestamp,
    String path
) {}