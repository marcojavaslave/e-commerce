package com.appstrange.demoapp.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class DisabledUserException extends RuntimeException {
    public DisabledUserException(
            String resourceField,
            Object resourceValue
    ) {
        super(
                String.format(
                        "User with %s = %s is disabled.",
                        resourceField,
                        resourceValue
                )
        );
    }
}
