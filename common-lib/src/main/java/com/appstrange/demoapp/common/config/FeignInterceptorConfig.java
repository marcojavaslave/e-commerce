package com.appstrange.demoapp.common.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignInterceptorConfig {

    // QUESTA SOLUZIONE PROPAGA IL TOKEN DELLA SESSIONE UTENTE (MICROSERVIZIO AUTH-USER -> LOGIN)
    @Bean
    public RequestInterceptor feignTokenInterceptor() {
        return new FeignClientInterceptor();
    }
}
