package com.main.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.main.model.UserInchargeApp;
import com.main.model.UserInformation;
import com.main.model.UserRole;
import com.main.service.AppManagementGateWay;
import com.main.service.FileManagementGateway;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/cim")
public class BaseApiController {

    @Value("{cim.file-management.app-code}")
    private String appCode;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final FileManagementGateway fileManagementGateway;
    private final AppManagementGateWay appManagementGateWay;
    private final Utilities utilities;

    public BaseApiController(FileManagementGateway fileManagementGateway, AppManagementGateWay appManagementGateWay,
            Utilities utilities) {
        this.fileManagementGateway = fileManagementGateway;
        this.appManagementGateWay = appManagementGateWay;
        this.utilities = utilities;
    }

    @PostMapping(value = "/upload")
    public ResponseEntity<?> uploadFile(@RequestPart(value = "files", required = false) MultipartFile[] file) {

        java.util.List<MultipartFile> fileList = java.util.Arrays.asList(file);
        return fileManagementGateway.upload(fileList, "type");
    }

    @PostMapping(value = "/download")
    public ResponseEntity<?> downloadFile(@RequestBody(required = false) String entity,
            @RequestPart(value = "body", required = false) String payload) throws Exception {

        JsonNode root = entity == null || entity.isEmpty() ? objectMapper.readTree(payload)
                : objectMapper.readTree(entity);

        JsonNode data = root.path("data");
        String filePath = data.path("filePath").asText();
        return fileManagementGateway.download(filePath, "type");
    }

    @PostMapping(value = "/doProcess")
    public ResponseEntity<?> doProcess(@RequestBody(required = false) String entity, // The JSON metadata
            @RequestPart(value = "body", required = false) String payload, // The JSON metadata
            @RequestPart(value = "Document", required = false) MultipartFile[] attachments, // The uploaded attachment
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String token = utilities.tokenSpliting(authHeader);
        try {

            JsonNode root = entity == null || entity.isEmpty() ? objectMapper.readTree(payload)
                    : objectMapper.readTree(entity);
            JsonNode header = root.path("header");
            JsonNode data = root.path("data");

            // Efficient Null/Presence Check
            if (header == null || data == null || !data.has("userInfo")) {
                return ResponseEntity.status(HttpStatus.OK)
                        .body(utilities.buildErrorJson("Invalid Information"));
            }

            String userId = data.at("/userInfo/employeeId").asText(null);
            String msgId = header.path("msgId").asText(null);

            if (userId == null || msgId == null) {
                return ResponseEntity.status(HttpStatus.OK)
                        .body(utilities.buildErrorJson("Missing employeeId or msgId"));
            }

            // Token Validation
            String userInfo = appManagementGateWay.tokenValidation(userId, token);
            JsonNode tokenNode = objectMapper.readTree(userInfo);

            if (!"0".equalsIgnoreCase(tokenNode.path("error").asText(""))) {
                return ResponseEntity.status(HttpStatus.OK).body(userInfo);
            }

            // Get list roles
            UserInformation userInfornation = objectMapper.treeToValue(tokenNode, UserInformation.class);
            List<UserRole> userRoles = Optional.ofNullable(userInfornation)
                    .map(info -> info.getData())
                    .map(userData -> userData.getApplications())
                    .stream()
                    .flatMap(List::stream)
                    .filter(app -> appCode.equalsIgnoreCase(app.getAppCode()))
                    .findFirst()
                    .map(UserInchargeApp::getRoles)
                    .orElse(Collections.emptyList());

            // get user name
            String userName = "";
            String branchId = "";
            String unitCode = "";
            JsonNode tokenDataNode = tokenNode.path("data");
            if (tokenDataNode != null && !tokenDataNode.isEmpty() && tokenDataNode.has("userInfo")) {
                JsonNode userNode = tokenDataNode.path("userInfo");
                String lastName = userNode.path("lastName").asText("").trim();
                String firstName = userNode.path("firstName").asText("").trim();
                branchId = userNode.path("branchId").asText();
                unitCode = userNode.path("unit").asText();

                userName = lastName + " " + firstName;
            }

            return ResponseEntity.status(HttpStatus.OK)
                    .body(Map.of("error", "0", "errorDetail", "Service successfuly up"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }
}