package com.main.controller;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import com.main.service.StockCycleService;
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

        private static final Logger log = LoggerFactory.getLogger(BaseApiController.class);

        private final ObjectMapper objectMapper = new ObjectMapper();
        private final FileManagementGateway fileManagementGateway;
        private final AppManagementGateWay appManagementGateWay;
        private final Utilities utilities;

        // controller
        private final UtilitiesController utilitiesController;
        private final EnvelopeController envelopeController;
        private final BoxController boxController;
        private final StockCycleController stockCycleController;

        public BaseApiController(FileManagementGateway fileManagementGateway, AppManagementGateWay appManagementGateWay,
                        Utilities utilities, EnvelopeService envelopeService, T24Service t24Service,
                        BoxService boxService, StockCycleService stockCycleService) {
                this.fileManagementGateway = fileManagementGateway;
                this.appManagementGateWay = appManagementGateWay;
                this.utilities = utilities;

                this.utilitiesController = new UtilitiesController(appManagementGateWay, utilities, envelopeService,
                                t24Service, boxService, stockCycleService);
                this.envelopeController = new EnvelopeController(utilities, envelopeService);
                this.boxController = new BoxController(utilities, boxService, envelopeService);
                this.stockCycleController = new StockCycleController(utilities, stockCycleService);
        }

        @PostMapping(value = "/upload")
        public ResponseEntity<?> uploadFile(@RequestPart(value = "files", required = false) MultipartFile[] file) {

                MultipartFile[] safeFiles = file != null ? file : new MultipartFile[0];
                List<MultipartFile> fileList = Arrays.asList(safeFiles);
                return fileManagementGateway.upload(fileList, "type");
        }

        @PostMapping(value = "/download")
        public ResponseEntity<?> downloadFile(@RequestBody(required = false) String entity,
                        @RequestPart(value = "body", required = false) String payload) {

                try {
                        JsonNode root = entity == null || entity.isEmpty() ? objectMapper.readTree(payload)
                                        : objectMapper.readTree(entity);

                        JsonNode data = root.path("data");
                        String filePath = data.path("filePath").asText();

                        if (filePath == null || filePath.isBlank()) {
                                return badRequest("Missing filePath");
                        }

                        return fileManagementGateway.download(filePath, "type");
                } catch (Exception e) {
                        log.error("Error processing /download request", e);
                        return internalError();
                }
        }

        @PostMapping(value = "/doProcess")
        public ResponseEntity<?> doProcess(@RequestBody(required = false) String entity, // The JSON metadata
                        @RequestPart(value = "body", required = false) String payload, // The JSON metadata
                        @RequestPart(value = "Document", required = false) MultipartFile[] attachments, // The uploaded
                                                                                                        // attachment
                        @RequestHeader(value = "Authorization", required = false) String authHeader) {
                String token = utilities.tokenSpliting(authHeader);
                String msgId = null;
                try {

                        JsonNode root = entity == null || entity.isEmpty() ? objectMapper.readTree(payload)
                                        : objectMapper.readTree(entity);
                        JsonNode header = root.path("header");
                        JsonNode data = root.path("data");

                        // Efficient Null/Presence Check
                        if (header == null || data == null || !data.has("userInfo")) {
                                return badRequest("Invalid Information");
                        }

                        String userId = data.at("/userInfo/employeeId").asText(null);
                        msgId = header.path("msgId").asText(null);

                        if (userId == null || msgId == null) {
                                return badRequest("Missing employeeId or msgId");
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
                                        .map(UserInformation::getData)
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
                                case "cim_001" -> utilitiesController.cim_001(data, unitCode);

                                // cim_002 : GET LIST MORTGAGE TYPE
                                case "cim_002" -> utilitiesController.cim_002(data);

                                // cim_003 : GET CIF INFO
                                case "cim_003" -> utilitiesController.cim_003(data);

                                // cim_004 : GET ACTIVE BOX
                                case "cim_004" ->
                                        utilitiesController.cim_004(data, branchId, getFirstRole(userRoles, roleAdmin));

                                // cim_005 : GET LIST UNIT
                                case "cim_005" -> utilitiesController.cim_005(data);

                                // cim_006 : GET ALL BOXES
                                case "cim_006" -> utilitiesController.cim_006(data);

                                // cim_007 : GET LIST VAULT
                                case "cim_007" ->
                                        utilitiesController.cim_007(data, branchId, getFirstRole(userRoles, roleAdmin));

                                // cim_101 : ENVELOPE_CREATE
                                case "cim_101" -> hasAnyRole(userRoles, roleAdmin, roleIcdInputter)
                                                ? envelopeController.cim_101(data, branchId, unitCode, userId, userName)
                                                : forbidden();

                                // cim_102 : ENVELOPE_EDIT
                                case "cim_102" -> hasAnyRole(userRoles, roleAdmin, roleIcdInputter)
                                                ? envelopeController.cim_102(data, branchId, unitCode, userId, userName)
                                                : forbidden();

                                // cim_103 : ENVELOPE_DETAIL
                                case "cim_103" -> envelopeController.cim_103(data);

                                // cim_104 : ENVELOPE_LIST
                                case "cim_104" -> envelopeController.cim_104(data, branchId, unitCode, userId,
                                                getFirstRole(userRoles, roleAdmin, roleCsdAuthorizer, roleCsdInputter,
                                                                roleCmdAuthorizer,
                                                                roleCmdInputter, roleIcdAuthorizer, roleIcdInputter));

                                // cim_105 : Envelope approve by ICD_Authorizer
                                case "cim_105" -> hasAnyRole(userRoles, roleAdmin, roleIcdAuthorizer)
                                                ? envelopeController.cim_105(data, userId, userName)
                                                : forbidden();

                                // cim_106 : Envelope reject by ICD_Authorizer
                                case "cim_106" -> hasAnyRole(userRoles, roleAdmin, roleIcdAuthorizer)
                                                ? envelopeController.cim_106(data, userId, userName)
                                                : forbidden();

                                // cim_107 : Envelope approve by CMD_Inputter
                                case "cim_107" -> hasAnyRole(userRoles, roleAdmin, roleCmdInputter)
                                                ? envelopeController.cim_107(data, userId, userName)
                                                : forbidden();

                                // cim_108 : Envelope reject by CMD_Inputter
                                case "cim_108" -> hasAnyRole(userRoles, roleAdmin, roleCmdInputter)
                                                ? envelopeController.cim_108(data, userId, userName)
                                                : forbidden();

                                // cim_109 : Envelope approve by CMD_Authorizer
                                case "cim_109" -> hasAnyRole(userRoles, roleAdmin, roleCmdAuthorizer)
                                                ? envelopeController.cim_109(data, userId, userName)
                                                : forbidden();

                                // cim_110 : Envelope reject by CMD_Authorizer
                                case "cim_110" -> hasAnyRole(userRoles, roleAdmin, roleCmdAuthorizer)
                                                ? envelopeController.cim_110(data, userId, userName)
                                                : forbidden();

                                // cim_111 : Envelope approve by CSD_Inputter
                                case "cim_111" -> hasAnyRole(userRoles, roleAdmin, roleCsdInputter)
                                                ? envelopeController.cim_111(data, userId, userName)
                                                : forbidden();

                                // cim_112 : Envelope reject by CSD_Inputter
                                case "cim_112" -> hasAnyRole(userRoles, roleAdmin, roleCsdInputter)
                                                ? envelopeController.cim_112(data, userId, userName)
                                                : forbidden();

                                // cim_113 : Envelope approve by CSD_Authorizer
                                case "cim_113" -> hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? envelopeController.cim_113(data, userId, userName)
                                                : forbidden();

                                // cim_114 : Envelope reject by CSD_Authorizer
                                case "cim_114" -> hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? envelopeController.cim_114(data, userId, userName)
                                                : forbidden();

                                // cim_115 : Get list of envelopes my request
                                case "cim_115" -> envelopeController.cim_115(data, userId, branchId, unitCode,
                                                getFirstRole(userRoles, roleAdmin, roleCsdAuthorizer, roleCsdInputter,
                                                                roleCmdAuthorizer,
                                                                roleCmdInputter, roleIcdAuthorizer, roleIcdInputter));

                                // cim_116 : Get list of envelopes approval
                                case "cim_116" -> envelopeController.cim_116(data, userId, branchId, unitCode,
                                                getFirstRole(userRoles, roleAdmin, roleCsdAuthorizer, roleCsdInputter,
                                                                roleCmdAuthorizer,
                                                                roleCmdInputter, roleIcdAuthorizer));

                                // cim_201: create new box
                                case "cim_201" -> hasAnyRole(userRoles, roleAdmin, roleCsdInputter, roleCsdAuthorizer)
                                                ? boxController.cim_201(data, branchId, unitCode, userId, userName)
                                                : forbidden();

                                // cim_202: get list of box
                                case "cim_202" -> hasAnyRole(userRoles, roleAdmin, roleCsdInputter, roleCsdAuthorizer)
                                                ? boxController.cim_202(data, branchId, unitCode, userId, userName)
                                                : forbidden();

                                // cim_203: get detail of box
                                case "cim_203" -> boxController.cim_203(data, branchId, unitCode, userId, userName);

                                // cim_204: Box page
                                case "cim_204" -> boxController.cim_204(data, branchId,
                                                getFirstRole(userRoles, roleAdmin, roleCsdAuthorizer, roleCsdInputter));

                                // cim_301: create new stock cycle
                                case "cim_301" -> hasAnyRole(userRoles, roleAdmin, roleCsdInputter, roleCsdAuthorizer,
                                                roleRmdInputter, roleRmdAuthorizer)
                                                                ? stockCycleController.cim_301(data, branchId, unitCode,
                                                                                userId,
                                                                                userName)
                                                                : forbidden();

                                // cim_302: edit stock cycle
                                case "cim_302" -> hasAnyRole(userRoles, roleAdmin, roleCsdInputter, roleCsdAuthorizer,
                                                roleRmdInputter, roleRmdAuthorizer)
                                                                ? stockCycleController.cim_302(data, userId, userName)
                                                                : forbidden();

                                // cim_303: get detail of stock cycle
                                case "cim_303" -> stockCycleController.cim_303(data);

                                // cim_304: get list of stock cycle
                                case "cim_304" -> stockCycleController.cim_304(data, branchId,
                                                getFirstRole(userRoles, roleAdmin, roleCsdAuthorizer,
                                                                roleCsdInputter, roleRmdInputter, roleRmdAuthorizer));

                                // cim_305: approve stock cycle
                                case "cim_305" -> hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? stockCycleController.cim_305(data, userId, userName)
                                                : forbidden();

                                // cim_306: reject stock cycle
                                case "cim_306" -> hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? stockCycleController.cim_306(data, userId, userName)
                                                : forbidden();

                                default -> badRequest("The process are not matching");
                        };
                } catch (Exception e) {
                        log.error("Error processing /doProcess request (msgId={})", msgId, e);
                        return internalError();
                }
        }

        private boolean hasAnyRole(List<UserRole> userRoles, String... allowedRoles) {
                if (userRoles == null || userRoles.isEmpty()) {
                        return false;
                }
                Set<String> allowed = Set.of(allowedRoles);
                return userRoles.stream()
                                .map(UserRole::getRoleCode)
                                .filter(java.util.Objects::nonNull)
                                .anyMatch(roleCode -> allowed.stream().anyMatch(roleCode::equalsIgnoreCase));
        }

        private String getFirstRole(List<UserRole> userRoles, String... allowedRoles) {
                if (userRoles == null || userRoles.isEmpty()) {
                        return "";
                }
                Set<String> allowed = Set.of(allowedRoles);
                return userRoles.stream()
                                .map(UserRole::getRoleCode)
                                .filter(java.util.Objects::nonNull)
                                .findFirst()
                                .filter(roleCode -> allowed.stream().anyMatch(roleCode::equalsIgnoreCase))
                                .orElse("");
        }

        private ResponseEntity<?> forbidden() {
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("You don't have permission to perform this action"));
        }

        private ResponseEntity<?> badRequest(String message) {
                return ResponseEntity.status(HttpStatus.OK)
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson(message));
        }

        private ResponseEntity<?> internalError() {
                return ResponseEntity.status(HttpStatus.OK)
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(utilities.buildErrorJson("Error Internal Server"));
        }
}