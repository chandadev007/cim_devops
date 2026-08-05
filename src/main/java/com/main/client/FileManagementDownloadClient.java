package com.main.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "fileManagementDownloadClient", url = "${cim.file-management.download.url}", configuration = FileManagementConfig.class)
public interface FileManagementDownloadClient {

    @PostMapping(consumes = "application/json")
    ResponseEntity<byte[]> downloadFile(@RequestBody String request);
}
