package com.appstrange.demoapp.common.util;

import java.util.Collection;
import java.util.function.Consumer;

public class UpdateUtils {

    private UpdateUtils() {}

    public static <T> void updateIfNotNull(
            Consumer<T> setter,
            T value
    ) {
        if(value != null)
            setter.accept(value);
    }

    // OVERLOAD PER COLLECTIONS
    public static <T extends Collection<?>> void updateIfNotNull(
            Consumer<T> setter,
            T value
    ) {
        if(value != null && !value.isEmpty())
            setter.accept(value);
    }
}
