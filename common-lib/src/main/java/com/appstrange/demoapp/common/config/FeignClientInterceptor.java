package com.appstrange.demoapp.common.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public class FeignClientInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate requestTemplate) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println(">>> FeignInterceptor: Authentication = " + auth);
        if(auth instanceof JwtAuthenticationToken jwtAuth) {
            String token = jwtAuth.getToken().getTokenValue();
            System.out.println(">>>>> TOKEN: " + token);
            requestTemplate.header("Authorization", "Bearer " + token);
        }
    }
}
