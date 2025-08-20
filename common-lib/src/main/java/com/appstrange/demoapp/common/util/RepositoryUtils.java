package com.appstrange.demoapp.common.util;

import com.appstrange.demoapp.common.exception.DisabledUserException;
import com.appstrange.demoapp.common.exception.ResourceAlreadyExistsException;
import com.appstrange.demoapp.common.exception.ResourceNotFoundException;

import java.util.Optional;

public class RepositoryUtils {

    // evita l'istanziamento
    private RepositoryUtils() {}

    public static <T> T getOrThrow(
            Optional<T> optional,
            String resourceName,
            String resourceField,
            Object resourceValue
    ) {
        return optional.orElseThrow(
                () -> new ResourceNotFoundException(
                        resourceName,
                        resourceField,
                        resourceValue)
        );
    }

    public static void notExistsOrThrow(
            boolean exists,
            String resourceName,
            String resourceField,
            Object resourceValue
    ) {
        if(exists)
            throw new ResourceAlreadyExistsException(
                    resourceName,
                    resourceField,
                    resourceValue
            );
    }

    public static void existsOrThrow(
            boolean exists,
            String resourceName,
            String resourceField,
            Object resourceValue
    ) {
        if(!exists)
            throw new ResourceNotFoundException(
                    resourceName,
                    resourceField,
                    resourceValue
            );
    }

    public static void enabledOrThrow(
            boolean enabled,
            String resourceField,
            Object resourceValue
    ) {
        if(!enabled)
            throw new DisabledUserException(
                resourceField,
                resourceValue
            );
    }
}
