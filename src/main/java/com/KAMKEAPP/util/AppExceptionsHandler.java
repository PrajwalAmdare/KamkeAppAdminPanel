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

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class AppExceptionsHandler
extends ResponseEntityExceptionHandler {
    public ResponseEntity<Object> handleAnyExeption(Exception ex, WebRequest request) {
        if (ex instanceof NullPointerException) {
            return new ResponseEntity(HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity(ex, (MultiValueMap)new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}


