package br.com.crisishub.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> tratarIllegalArgument(
        IllegalArgumentException exception
    ) {

        ApiError erro = new ApiError(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            exception.getMessage(),
            Map.of()
        );

        return ResponseEntity
            .badRequest()
            .body(erro);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> tratarIllegalState(
        IllegalStateException exception
    ) {

        ApiError erro = new ApiError(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            exception.getMessage(),
            Map.of()
        );

        return ResponseEntity
            .badRequest()
            .body(erro);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> tratarValidacao(
        MethodArgumentNotValidException exception
    ) {

        Map<String, String> campos =
            new HashMap<>();

        exception
            .getBindingResult()
            .getFieldErrors()
            .forEach(
                erro -> campos.put(
                    erro.getField(),
                    erro.getDefaultMessage()
                )
            );

        ApiError erro = new ApiError(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Dados inválidos.",
            campos
        );

        return ResponseEntity
            .badRequest()
            .body(erro);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> tratarErroGenerico(
        Exception exception
    ) {

        ApiError erro = new ApiError(
            LocalDateTime.now(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Ocorreu um erro interno no servidor.",
            Map.of()
        );

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(erro);
    }
}