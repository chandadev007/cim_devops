package com.main.client;

import java.util.concurrent.TimeUnit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import feign.Request;

@Configuration 
public class AppManagementConfig {
    @Bean
    Request.Options requestOptions() {
        return new Request.Options(
                5000, TimeUnit.MILLISECONDS, // connect timeout
                5000, TimeUnit.MILLISECONDS, // read timeout
                true // follow redirects
        );
    }
}
