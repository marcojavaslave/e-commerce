package com.appstrange.demoapp.common.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestResponse<T> implements RestData {
    private T data;
    private String message;
    private String error;

    public static <T> RestResponse<T> success(T data, String message) {
        return new RestResponse<>(data, message, null);
    }

    public static <T> RestResponse<T> error(T data, String error) {
        return new RestResponse<>(data, null, error);
    }
}
