package com.main.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "appManagement", url = "${cim.app-management.host}")
public interface AppManagementClient {

    @PostMapping(consumes = "application/json")
    String doProcess(@RequestBody String request);
}
