package com.hackerrank.sample.controller;

import com.hackerrank.sample.exception.BadRequestException;
import com.hackerrank.sample.exception.BusinessException;
import com.hackerrank.sample.exception.ResourceNotFoundException;
import com.hackerrank.sample.exception.UnprocessableEntityException;
import com.hackerrank.sample.infra.RequestContextInfo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.OffsetDateTime;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandlerAdvice {

    private final RequestContextInfo requestContextInfo;

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(
            BadRequestException ex,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "BAD_REQUEST",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                "NOT_FOUND",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(
            BusinessException ex,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                ex.getErrorCode(),
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(UnprocessableEntityException.class)
    public ResponseEntity<ErrorResponse> handleUnprocesableEntityException(
            UnprocessableEntityException ex,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "INVALID_REFERENCE",
                "One or more referenced resources do not exist",
                request
        );
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String errorCode,
            String message,
            HttpServletRequest request
    ) {
        ErrorResponse body = new ErrorResponse(
                status.value(),
                errorCode,
                message,
                request.getRequestURI(),
                requestContextInfo.getRequestCorrelationId(),
                OffsetDateTime.now()
        );

        return ResponseEntity.status(status).body(body);
    }

    public record ErrorResponse(
            int status,
            String errorCode,
            String message,
            String path,
            String traceId,
            OffsetDateTime timestamp
    ) {
    }
}