package com.main.client;

import feign.Request;
import feign.auth.BasicAuthRequestInterceptor;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

/**
 * Configuration for Feign Client to add basic authentication.
 * Not annotated with @Configuration to avoid applying it to all Feign clients.
 */
public class FileManagementConfig {

    @Value("${cim.file-management.user}")
    private String username;

    @Value("${cim.file-management.password}")
    private String password;

    @Bean
    public BasicAuthRequestInterceptor basicAuthRequestInterceptor() {
        return new BasicAuthRequestInterceptor(username, password);
    }

    @Bean
    Request.Options requestOptions() {
        return new Request.Options(
                5000, TimeUnit.MILLISECONDS, // connect timeout
                5000, TimeUnit.MILLISECONDS, // read timeout
                true // follow redirects
        );
    }
}
