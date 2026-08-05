package com.main.service;

import com.main.client.FileManagementDownloadClient;
import com.main.client.FileManagementUploadClient;
import com.main.model.DownloadRequest;
import com.main.utils.Utilities;

import tools.jackson.databind.ObjectMapper;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileManagementGateway {

    private final FileManagementUploadClient uploadClient;
    private final FileManagementDownloadClient downloadClient;
    private final Utilities utilities;

    @Value("${cim.file-management.app-code}")
    private String defaultAppCode;

    public FileManagementGateway(FileManagementUploadClient uploadClient, FileManagementDownloadClient downloadClient,
            Utilities utilities) {
        this.uploadClient = uploadClient;
        this.downloadClient = downloadClient;
        this.utilities = utilities;
    }

    public ResponseEntity<?> upload(List<MultipartFile> document, String type) {
        try {

            return uploadClient.uploadFile(defaultAppCode, type, document);
        } catch (feign.RetryableException e) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Upload gateway unavailable/timeout: " + e.getMessage()));
        } catch (feign.FeignException.InternalServerError e) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Upload gateway internal server error: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Upload gateway error: " + e.getMessage()));
        }
    }

    public ResponseEntity<?> download(String filePath, String type) {
        try {
            DownloadRequest request = new DownloadRequest();
            request.setApplicationId(defaultAppCode);
            request.setType(type);
            request.setFilePath(filePath);

            ObjectMapper objectMapper = new ObjectMapper();
            String requestBody = objectMapper.writeValueAsString(request);

            return downloadClient.downloadFile(requestBody);

        } catch (feign.RetryableException e) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Download gateway unavailable/timeout: " + e.getMessage()));
        } catch (feign.FeignException.InternalServerError e) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Download gateway internal server error: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Download gateway error: " + e.getMessage()));
        }
    }
}
