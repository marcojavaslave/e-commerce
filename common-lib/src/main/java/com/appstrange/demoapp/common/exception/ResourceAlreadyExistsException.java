package com.appstrange.demoapp.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class ResourceAlreadyExistsException extends RuntimeException {
    public ResourceAlreadyExistsException(
            String resourceName,
            String resourceField,
            Object resourceValue
    ) {
        super(
                String.format(
                        "Resource %s already exists with %s = %s.",
                        resourceName,
                        resourceField,
                        resourceValue
                )
        );
    }
}
