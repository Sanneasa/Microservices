package com.example.course_management.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


    @RestControllerAdvice
    public class GlobalException {

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, ErrorResponse<List<FieldErrorResponse>>>> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
            List<FieldErrorResponse> fieldErrors = new ArrayList<>();
            e.getFieldErrors().forEach(fieldError -> fieldErrors.add(
                    FieldErrorResponse.builder()
                            .field(fieldError.getField())
                            .detail(fieldError.getDefaultMessage())
                            .build()
            ));

            ErrorResponse<List<FieldErrorResponse>> errorResponse = ErrorResponse.<List<FieldErrorResponse>>builder()
                    .code(HttpStatus.BAD_REQUEST.value())
                    .reason(fieldErrors)
                    .build();

            return ResponseEntity.badRequest().body(Map.of("error", errorResponse));
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<Map<String, ErrorResponse<String>>> handleIllegalArgumentException(IllegalArgumentException e) {
            ErrorResponse<String> errorResponse = ErrorResponse.<String>builder()
                    .code(HttpStatus.BAD_REQUEST.value())
                    .reason(e.getMessage())
                    .build();

            return ResponseEntity.badRequest().body(Map.of("error", errorResponse));
        }

        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<Map<String, ErrorResponse<String>>> handleResponseStatusException(ResponseStatusException e) {
            ErrorResponse<String> errorResponse = ErrorResponse.<String>builder()
                    .code(e.getStatusCode().value())
                    .reason(e.getReason())
                    .build();

            return ResponseEntity.status(e.getStatusCode()).body(Map.of("error", errorResponse));
        }
    }
