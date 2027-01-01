package com.springAI.exception;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handle(ResponseStatusException ex) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(
                ex.getStatusCode(), ex.getReason());
        return ResponseEntity.status(ex.getStatusCode())
                .headers(ex.getHeaders())
                .body(body);
    }
}