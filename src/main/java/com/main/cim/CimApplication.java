package com.main.cim;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = { "com.main" })
@EnableFeignClients(basePackages = "com.main.client")
@EnableScheduling
public class CimApplication {

	public static void main(String[] args) {
		SpringApplication.run(CimApplication.class, args);
	}
}
