package com.homelyhaat.aiassist.web.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.homelyhaat.aiassist.exception.AiAssistRateLimitException;
import com.homelyhaat.aiassist.exception.InsufficientCreditsException;
import com.homelyhaat.common.dto.APIResponse;
import com.homelyhaat.common.exception.BadDataException;
import com.homelyhaat.common.exception.NotAuthorisedException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BadDataException.class)
    public ResponseEntity<APIResponse<?>> handleBadDataException(BadDataException e) {
        logger.warn("Bad data: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(APIResponse.failed(e));
    }

    @ExceptionHandler(NotAuthorisedException.class)
    public ResponseEntity<APIResponse<?>> handleNotAuthorised(NotAuthorisedException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(APIResponse.failed(e));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<APIResponse<?>> handleAccessDenied(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(APIResponse.failed(e));
    }

    @ExceptionHandler(InsufficientCreditsException.class)
    public ResponseEntity<APIResponse<?>> handleInsufficientCredits(InsufficientCreditsException e) {
        return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(APIResponse.failed(e.getMessage()));
    }

    @ExceptionHandler(AiAssistRateLimitException.class)
    public ResponseEntity<APIResponse<?>> handleRateLimit(AiAssistRateLimitException e) {
        logger.warn("Rate limit: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(APIResponse.failed(e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<APIResponse<?>> handleIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(APIResponse.failed(e));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<APIResponse<?>> handleBindException(BindException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(APIResponse.failed(bindingMessage(e.getBindingResult())));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<APIResponse<?>> handleGenericException(Exception e) {
        logger.error("Unhandled exception", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(APIResponse.failed("An unexpected error occurred"));
    }

    private static String bindingMessage(BindingResult br) {
        FieldError fe = br.getFieldError();
        if (fe != null) {
            String d = fe.getDefaultMessage();
            return d != null ? fe.getField() + ": " + d : fe.getField() + " is invalid";
        }
        ObjectError ge = br.getGlobalError();
        if (ge != null && ge.getDefaultMessage() != null) {
            return ge.getDefaultMessage();
        }
        return "Validation failed";
    }
}
