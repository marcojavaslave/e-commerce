package com.appstrange.demoapp.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class UnauthorizedOperationException extends RuntimeException {
    public UnauthorizedOperationException(
            String operationType,
            String resourceName
    ) {
        super(
            String.format(
                "Operation %s not allowed for current user on resource %s.",
                operationType,
                resourceName
            )
        );
    }
}
