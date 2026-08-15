package br.com.crisishub.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiError(
    LocalDateTime timestamp,
    int status,
    String erro,
    Map<String, String> campos
) {
}
