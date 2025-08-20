package com.appstrange.demoapp.common.util;

import com.appstrange.demoapp.common.exception.UnauthorizedOperationException;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

public class ExceptionUtils {

    private ExceptionUtils() {}

    public static HttpStatus resolveAnnotationStatus(Throwable ex) {
        ResponseStatus exceptionStatus =
                AnnotationUtils.findAnnotation(ex.getClass(), ResponseStatus.class);
        return (exceptionStatus != null) ? exceptionStatus.code() : HttpStatus.I_AM_A_TEAPOT;
    }

    public static void permittedOrThrow(
            boolean permitted,
            String operationType,
            String resourceName
    ) {
        if(!permitted)
            throw new UnauthorizedOperationException(
                    operationType,
                    resourceName
            );
    }
}
