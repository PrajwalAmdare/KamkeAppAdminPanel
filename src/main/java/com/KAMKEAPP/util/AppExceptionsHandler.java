/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.http.HttpHeaders
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.ResponseEntity
 *  org.springframework.util.MultiValueMap
 *  org.springframework.web.bind.annotation.ControllerAdvice
 *  org.springframework.web.context.request.WebRequest
 *  org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
 */
package com.KAMKEAPP.util;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.service.MembershipInactiveException;
import com.KAMKEAPP.service.WithdrawalWindowClosedException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.util.MultiValueMap;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class AppExceptionsHandler
extends ResponseEntityExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<ApiResponse> handleBusinessException(Exception ex) {
        return ResponseEntity.badRequest().body(new ApiResponse("error", ex.getMessage(), null));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatus status, WebRequest request) {
        ApiResponse body = new ApiResponse("error", ex.getBindingResult().getFieldError() != null
                ? ex.getBindingResult().getFieldError().getDefaultMessage() : "Validation failed", null);
        return new ResponseEntity<Object>(body, headers, status);
    }

    @ExceptionHandler(WithdrawalWindowClosedException.class)
    public ResponseEntity<Map<String, String>> handleWithdrawalWindowClosed(WithdrawalWindowClosedException ex) {
        return this.walletError(HttpStatus.CONFLICT, "WITHDRAWAL_WINDOW_CLOSED", ex.getMessage());
    }

    @ExceptionHandler(MembershipInactiveException.class)
    public ResponseEntity<Map<String, String>> handleInactiveMembership(MembershipInactiveException ex) {
        return this.walletError(HttpStatus.CONFLICT, "MEMBERSHIP_INACTIVE", ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDenied(AccessDeniedException ex) {
        return this.walletError(HttpStatus.FORBIDDEN, "FORBIDDEN", ex.getMessage());
    }

    private ResponseEntity<Map<String, String>> walletError(HttpStatus status, String errorCode, String message) {
        Map<String, String> body = new HashMap<String, String>();
        body.put("errorCode", errorCode);
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }

    public ResponseEntity<Object> handleAnyExeption(Exception ex, WebRequest request) {
        if (ex instanceof NullPointerException) {
            return new ResponseEntity(HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity(ex, (MultiValueMap)new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}


