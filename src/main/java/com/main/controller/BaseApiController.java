package com.main.controller;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import com.main.service.BoxService;
import com.main.service.EnvelopeService;
import com.main.service.FileManagementGateway;
import com.main.service.T24Service;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/cim")
public class BaseApiController {

    @Value("${cim.file-management.app-code}")
    private String appCode;

    // Role
    @Value("${cim.role.admin}")
    private String roleAdmin;

    @Value("${cim.role.icd-inputter}")
    private String roleIcdInputter;

    @Value("${cim.role.icd-authorizer}")
    private String roleIcdAuthorizer;

    @Value("${cim.role.cmd-inputter}")
    private String roleCmdInputter;

    @Value("${cim.role.cmd-authorizer}")
    private String roleCmdAuthorizer;

    @Value("${cim.role.csd-inputter}")
    private String roleCsdInputter;

    @Value("${cim.role.csd-authorizer}")
    private String roleCsdAuthorizer;

    @Value("${cim.role.rmd-inputter}")
    private String roleRmdInputter;

    @Value("${cim.role.rmd-authorizer}")
    private String roleRmdAuthorizer;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final FileManagementGateway fileManagementGateway;
    private final AppManagementGateWay appManagementGateWay;
    private final Utilities utilities;

    // controller
    private final UtilitiesController utilitiesController;
    private final EnvelopeController envelopeController;
    private final BoxController boxController;

    public BaseApiController(FileManagementGateway fileManagementGateway, AppManagementGateWay appManagementGateWay,
            Utilities utilities, EnvelopeService envelopeService, T24Service t24Service, BoxService boxService) {
        this.fileManagementGateway = fileManagementGateway;
        this.appManagementGateWay = appManagementGateWay;
        this.utilities = utilities;

        this.utilitiesController = new UtilitiesController(appManagementGateWay, utilities, envelopeService,
                t24Service);
        this.envelopeController = new EnvelopeController(utilities, envelopeService);
        this.boxController = new BoxController(utilities, boxService);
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
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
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

            return switch (msgId) {

                // cim_001 : GET LIST STAFF BY UNIT
                case "cim_001" -> {
                    yield utilitiesController.cim_001(data, unitCode);
                }

                // cim_002 : GET LIST MORTGAGE TYPE
                case "cim_002" -> {
                    yield utilitiesController.cim_002(data);
                }

                // cim_003 : GET CIF INFO
                case "cim_003" -> {
                    yield utilitiesController.cim_003(data);
                }

                // cim_101 : ENVELOPE_CREATE
                case "cim_101" -> {
                    long count = Optional.ofNullable(userRoles)
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(role -> roleAdmin.equalsIgnoreCase(role.getRoleCode()) ||
                                    roleIcdInputter.equalsIgnoreCase(role.getRoleCode()))
                            .count();

                    if (count > 0) {
                        yield envelopeController.cim_101(data, branchId, unitCode, userId, userName);
                    } else {
                        yield ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
                    }
                }

                // cim_102 : ENVELOPE_EDIT
                case "cim_102" -> {
                    long count = Optional.ofNullable(userRoles)
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(role -> roleAdmin.equalsIgnoreCase(role.getRoleCode()) ||
                                    roleIcdInputter.equalsIgnoreCase(role.getRoleCode()))
                            .count();

                    if (count > 0) {
                        yield envelopeController.cim_102(data, branchId, unitCode, userId, userName);
                    } else {
                        yield ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
                    }
                }

                // cim_103 : ENVELOPE_DETAIL
                case "cim_103" -> {
                    yield envelopeController.cim_103(data);
                }

                // cim_104 : ENVELOPE_LIST
                case "cim_104" -> {
                    if (userRoles.size() > 0) {
                        String roleName = userRoles.get(0).getRoleCode();
                        yield envelopeController.cim_104(data, branchId, unitCode, userId, roleName);
                    } else {
                        yield envelopeController.cim_104(data, branchId, unitCode, userId, "");
                    }
                }

                // cim_105 : Envelope approve by ICD_Authorizer
                case "cim_105" -> {
                    long count = Optional.ofNullable(userRoles)
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(role -> roleAdmin.equalsIgnoreCase(role.getRoleCode()) ||
                                    roleIcdAuthorizer.equalsIgnoreCase(role.getRoleCode()))
                            .count();

                    if (count > 0) {
                        yield envelopeController.cim_105(data, userId, userName);
                    } else {
                        yield ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
                    }
                }

                // cim_106 : Envelope reject by ICD_Authorizer
                case "cim_106" -> {
                    long count = Optional.ofNullable(userRoles)
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(role -> roleAdmin.equalsIgnoreCase(role.getRoleCode()) ||
                                    roleIcdAuthorizer.equalsIgnoreCase(role.getRoleCode()))
                            .count();

                    if (count > 0) {
                        yield envelopeController.cim_106(data, userId, userName);
                    } else {
                        yield ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
                    }
                }

                // cim_107 : Envelope approve by CMD_Inputter
                case "cim_107" -> {
                    long count = Optional.ofNullable(userRoles)
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(role -> roleAdmin.equalsIgnoreCase(role.getRoleCode()) ||
                                    roleCmdInputter.equalsIgnoreCase(role.getRoleCode()))
                            .count();

                    if (count > 0) {
                        yield envelopeController.cim_107(data, userId, userName);
                    } else {
                        yield ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
                    }
                }

                // cim_108 : Envelope reject by CMD_Inputter
                case "cim_108" -> {
                    long count = Optional.ofNullable(userRoles)
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(role -> roleAdmin.equalsIgnoreCase(role.getRoleCode()) ||
                                    roleCmdInputter.equalsIgnoreCase(role.getRoleCode()))
                            .count();

                    if (count > 0) {
                        yield envelopeController.cim_108(data, userId, userName);
                    } else {
                        yield ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
                    }
                }

                // cim_109 : Envelope approve by CMD_Authorizer
                case "cim_109" -> {
                    long count = Optional.ofNullable(userRoles)
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(role -> roleAdmin.equalsIgnoreCase(role.getRoleCode()) ||
                                    roleCmdAuthorizer.equalsIgnoreCase(role.getRoleCode()))
                            .count();

                    if (count > 0) {
                        yield envelopeController.cim_109(data, userId, userName);
                    } else {
                        yield ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
                    }
                }

                // cim_110 : Envelope reject by CMD_Authorizer
                case "cim_110" -> {
                    long count = Optional.ofNullable(userRoles)
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(role -> roleAdmin.equalsIgnoreCase(role.getRoleCode()) ||
                                    roleCmdAuthorizer.equalsIgnoreCase(role.getRoleCode()))
                            .count();

                    if (count > 0) {
                        yield envelopeController.cim_110(data, userId, userName);
                    } else {
                        yield ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
                    }
                }

                // cim_111 : Envelope approve by CSD_Inputter
                case "cim_111" -> {
                    long count = Optional.ofNullable(userRoles)
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(role -> roleAdmin.equalsIgnoreCase(role.getRoleCode()) ||
                                    roleCsdInputter.equalsIgnoreCase(role.getRoleCode()))
                            .count();

                    if (count > 0) {
                        yield envelopeController.cim_111(data, userId, userName);
                    } else {
                        yield ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
                    }
                }

                // cim_112 : Envelope reject by CSD_Inputter
                case "cim_112" -> {
                    long count = Optional.ofNullable(userRoles)
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(role -> roleAdmin.equalsIgnoreCase(role.getRoleCode()) ||
                                    roleCsdInputter.equalsIgnoreCase(role.getRoleCode()))
                            .count();

                    if (count > 0) {
                        yield envelopeController.cim_112(data, userId, userName);
                    } else {
                        yield ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
                    }
                }

                // cim_113 : Envelope approve by CSD_Authorizer
                case "cim_113" -> {
                    long count = Optional.ofNullable(userRoles)
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(role -> roleAdmin.equalsIgnoreCase(role.getRoleCode()) ||
                                    roleCsdAuthorizer.equalsIgnoreCase(role.getRoleCode()))
                            .count();

                    if (count > 0) {
                        yield envelopeController.cim_113(data, userId, userName);
                    } else {
                        yield ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
                    }
                }

                // cim_114 : Envelope reject by CSD_Authorizer
                case "cim_114" -> {
                    long count = Optional.ofNullable(userRoles)
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(role -> roleAdmin.equalsIgnoreCase(role.getRoleCode()) ||
                                    roleCsdAuthorizer.equalsIgnoreCase(role.getRoleCode()))
                            .count();

                    if (count > 0) {
                        yield envelopeController.cim_114(data, userId, userName);
                    } else {
                        yield ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
                    }
                }

                // cim_115 : Get list of envelopes my request
                case "cim_115" -> {
                    if (userRoles.size() > 0) {
                        String roleName = userRoles.get(0).getRoleCode();
                        yield envelopeController.cim_115(data, userId, branchId, unitCode, roleName);
                    } else {
                        yield envelopeController.cim_115(data, userId, branchId, unitCode, "");
                    }
                }

                // cim_116 : Get list of envelopes approval
                case "cim_116" -> {
                    if (userRoles.size() > 0) {
                        String roleName = userRoles.get(0).getRoleCode();
                        yield envelopeController.cim_116(data, userId, branchId, unitCode, roleName);
                    } else {
                        yield envelopeController.cim_116(data, userId, branchId, unitCode, "");
                    }
                }

                // cim_201: create new box
                case "cim_201" -> {
                    yield boxController.cim_201(data, branchId, unitCode, userId, userName);
                }

                // cim_202: get list of box
                case "cim_202" -> {
                    yield boxController.cim_202(data, branchId, unitCode, userId, userName);
                }

                // cim_203: get detail of box
                case "cim_203" -> {
                    yield boxController.cim_203(data, branchId, unitCode, userId, userName);
                }

                // cim_204: Box page
                case "cim_204" -> {
                    if (userRoles.size() > 0) {
                        String roleName = userRoles.get(0).getRoleCode();
                        yield boxController.cim_204(data, branchId, roleName);
                    } else {
                        yield boxController.cim_204(data, branchId, "");
                    }
                }

                default -> ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                        .body(utilities.buildErrorJson("The process are not matching"));
            };
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }
}