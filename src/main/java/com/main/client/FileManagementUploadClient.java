package com.main.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import com.main.model.UploadResponse;

import java.util.List;

@FeignClient(name = "fileManagementUploadClient", url = "${cim.file-management.upload.url}", configuration = FileManagementConfig.class)
public interface FileManagementUploadClient {

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<UploadResponse> uploadFile(
            @RequestPart("ApplicationId") String applicationId,
            @RequestPart("Type") String type,
            @RequestPart("Document") List<MultipartFile> document);
}
