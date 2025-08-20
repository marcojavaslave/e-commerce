package com.appstrange.demoapp.common.exception;

import com.appstrange.demoapp.common.response.RestData;
import com.appstrange.demoapp.common.response.RestResponse;
import com.appstrange.demoapp.common.util.ExceptionUtils;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RestData> handlerMethodArgumentNotValidException(
            MethodArgumentNotValidException manvex
    ) {
        String message = manvex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getDefaultMessage())
                .collect(Collectors.joining(", "));
        RestData data = RestResponse.error(null, message);
        return new ResponseEntity<>(data, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<RestData> handlerIllegalArgumentException(
            IllegalArgumentException illex
    ) {
        String message = illex.getMessage();
        RestData data = RestResponse.error(null, message);
        return new ResponseEntity<>(data, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<RestData> handlerResourceNotFoundException(
            ResourceNotFoundException rnfex
    ) {
        String message = rnfex.getMessage();
        RestData data = RestResponse.error(null, message);
        return new ResponseEntity<>(data, getStatusCode(rnfex));
    }

    @ExceptionHandler(DisabledUserException.class)
    public ResponseEntity<RestData> handlerDisabledUserException(
            DisabledUserException duex
    ) {
        String message = duex.getMessage();
        RestData data = RestResponse.error(null, message);
        return new ResponseEntity<>(data, getStatusCode(duex));
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public  ResponseEntity<RestData> handlerFeignExceptionNotFound(
            FeignException.NotFound fenfex
    ) {
        String message = fenfex.getMessage();
        RestData data = RestResponse.error(null, message);
        return new ResponseEntity<>(data, HttpStatus.NOT_FOUND);
    }

    private HttpStatus getStatusCode(Throwable ex) {
        return ExceptionUtils.resolveAnnotationStatus(ex);
    }
}
