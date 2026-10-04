package com.main.controller;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import com.main.model.UserInformation;
import com.main.model.UserRole;
import com.main.service.AppManagementGateWay;
import com.main.service.BoxService;
import com.main.service.BorrowService;
import com.main.service.EnvelopeService;
import com.main.service.ModificationService;
import com.main.service.ReconciliationService;
import com.main.service.ReleaseService;
import com.main.service.StockCycleService;
import com.main.service.T24Service;
import com.main.utils.HmacJsonSigner;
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

        @Value("${cim.role.scanner}")
        private String roleScanner;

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
        private final AppManagementGateWay appManagementGateWay;
        private final Utilities utilities;

        // controller
        private final UtilitiesController utilitiesController;
        private final EnvelopeController envelopeController;
        private final BoxController boxController;
        private final StockCycleController stockCycleController;
        private final BorrowController borrowController;
        private final ReleaseController releaseController;
        private final ModificationController modificationController;
        private final ReconcileController reconcileController;
        private final MBController mbController;

        public BaseApiController(AppManagementGateWay appManagementGateWay,
                        Utilities utilities, EnvelopeService envelopeService, T24Service t24Service,
                        BoxService boxService, StockCycleService stockCycleService, BorrowService borrowService,
                        ReleaseService releaseService, ModificationService modificationService,
                        ReconciliationService reconciliationService, HmacJsonSigner hmacJsonSigner,
                        @Value("${cim.hmac.secret-key:}") String hmacKey) {
                this.appManagementGateWay = appManagementGateWay;
                this.utilities = utilities;

                this.utilitiesController = new UtilitiesController(appManagementGateWay, utilities, envelopeService,
                                t24Service, boxService, stockCycleService);
                this.envelopeController = new EnvelopeController(utilities, envelopeService);
                this.boxController = new BoxController(utilities, boxService, envelopeService);
                this.stockCycleController = new StockCycleController(utilities, stockCycleService);
                this.borrowController = new BorrowController(utilities, borrowService, envelopeService,
                                modificationService);
                this.releaseController = new ReleaseController(utilities, releaseService, envelopeService,
                                borrowService, modificationService);
                this.modificationController = new ModificationController(utilities, modificationService,
                                envelopeService);
                this.reconcileController = new ReconcileController(utilities, reconciliationService, envelopeService);
                this.mbController = new MBController(utilities, stockCycleService, stockCycleController,
                                hmacJsonSigner, hmacKey);
        }

        // WEB app api
        @PostMapping(value = "/doProcess")
        public ResponseEntity<?> doProcess(@RequestBody(required = false) String entity, // The JSON metadata
                        @RequestPart(value = "body", required = false) String payload, // The JSON metadata
                        @RequestPart(value = "Document", required = false) MultipartFile[] attachments, // The uploaded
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
                                return utilities.badRequest("Invalid Information");
                        }

                        String userId = data.path("userInfo").path("employeeId").asString(null);
                        msgId = header.path("msgId").asString(null);
                        if (userId == null || msgId == null) {
                                return utilities.badRequest("Missing employeeId or msgId");
                        }

                        // channel
                        String channel = header.path("param").asString();
                        JsonNode tokenNode = null;
                        if ("MOBILE".equalsIgnoreCase(channel)) {
                                String userInfo = appManagementGateWay.getUserInfoByUserId(userId);
                                tokenNode = objectMapper.readTree(userInfo);
                                if (!"0".equalsIgnoreCase(tokenNode.path("error").asString())) {
                                        return ResponseEntity.status(HttpStatus.OK).body(userInfo);
                                }
                        } else {
                                // Token Validation
                                String userInfo = appManagementGateWay.tokenValidation(userId, token);
                                tokenNode = objectMapper.readTree(userInfo);
                                if (!"0".equalsIgnoreCase(tokenNode.path("error").asString())) {
                                        return ResponseEntity.status(HttpStatus.OK).body(userInfo);
                                }
                        }

                        // Get list roles
                        UserInformation userInfornation = objectMapper.treeToValue(tokenNode,
                                        UserInformation.class);

                        List<UserRole> userRoles = Optional.ofNullable(userInfornation)
                                        .map(info -> info.getData())
                                        .map(userData -> userData.getApplications())
                                        .orElse(Collections.emptyList())
                                        .stream()
                                        .filter(app -> app != null && appCode.equalsIgnoreCase(app.getAppCode()))
                                        .findFirst()
                                        .map(app -> app.getRoles())
                                        .orElse(Collections.emptyList());

                        // get user name
                        String userName = "";
                        String branchId = "";
                        String unitCode = "";
                        JsonNode tokenDataNode = tokenNode.path("data");
                        if (tokenDataNode != null && !tokenDataNode.isEmpty() && tokenDataNode.has("userInfo")) {
                                JsonNode userNode = tokenDataNode.path("userInfo");
                                String lastName = userNode.path("lastName").asString("").trim();
                                String firstName = userNode.path("firstName").asString("").trim();
                                branchId = userNode.path("branchId").asString();
                                unitCode = userNode.path("unit").asString();

                                userName = lastName + " " + firstName;
                        }

                        return switch (msgId) {

                                // cimb_001 : Cycle List For MB Page
                                case "cimb_001" -> mbController.cimb_001(data, userId,
                                                utilities.getFirstRole(userRoles, roleAdmin, roleScanner));

                                // cimb_002 : cycle detail MB
                                case "cimb_002" -> mbController.cimb_002(data);

                                // cimb_004 : envelop found MB
                                case "cimb_004" -> utilities.hasAnyRole(userRoles, roleAdmin, roleScanner)
                                                ? mbController.cimb_004(data, branchId, unitCode, userId,
                                                                userName)
                                                : utilities.forbidden();

                                // cimb_005 : envelop not found MB
                                case "cimb_005" -> utilities.hasAnyRole(userRoles, roleAdmin, roleScanner)
                                                ? mbController.cimb_005(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cimb_006 : envelop missing MB
                                case "cimb_006" -> utilities.hasAnyRole(userRoles, roleAdmin, roleScanner)
                                                ? mbController.cimb_006(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cimb_007: envelope by boxId and cycleId
                                case "cimb_007" -> mbController.cimb_007(data);

                                // cimb_008: envelope detail by cycleId, boxId and envId
                                case "cimb_008" -> mbController.cimb_008(data);

                                // cimb_009: undo envelope scaned
                                case "cimb_009" -> utilities.hasAnyRole(userRoles, roleAdmin, roleScanner)
                                                ? mbController.cimb_009(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_001 : GET LIST STAFF BY UNIT
                                case "cim_001" -> utilitiesController.cim_001(data, unitCode);

                                // cim_002 : GET LIST MORTGAGE TYPE
                                case "cim_002" -> utilitiesController.cim_002(data);

                                // cim_003 : GET CIF INFO
                                case "cim_003" -> utilitiesController.cim_003(data);

                                // cim_004 : GET ACTIVE BOX
                                case "cim_004" ->
                                        utilitiesController.cim_004(data, branchId,
                                                        utilities.getFirstRole(userRoles, roleAdmin));

                                // cim_005 : GET LIST UNIT
                                case "cim_005" -> utilitiesController.cim_005(data);

                                // cim_006 : GET ALL BOXES
                                case "cim_006" -> utilitiesController.cim_006(data);

                                // cim_007 : GET LIST VAULT
                                case "cim_007" ->
                                        utilitiesController.cim_007(data, branchId,
                                                        utilities.getFirstRole(userRoles, roleAdmin));

                                // cim_008 : GET LIST ENVELOPE BY CIF
                                case "cim_008" -> utilitiesController.cim_008(data);

                                // cim_009 : GET LIST ENVELOPE BY RELEASE
                                case "cim_009" -> utilitiesController.cim_009(data);

                                // cim_101 : ENVELOPE_CREATE
                                case "cim_101" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdInputter)
                                                ? envelopeController.cim_101(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_102 : ENVELOPE_EDIT
                                case "cim_102" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdInputter)
                                                ? envelopeController.cim_102(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_103 : ENVELOPE_DETAIL
                                case "cim_103" -> envelopeController.cim_103(data);

                                // cim_104 : ENVELOPE_LIST
                                case "cim_104" -> envelopeController.cim_104(data, branchId, unitCode, userId,
                                                utilities.getFirstRole(userRoles, roleAdmin, roleCsdAuthorizer,
                                                                roleCsdInputter,
                                                                roleCmdAuthorizer,
                                                                roleCmdInputter, roleIcdAuthorizer, roleIcdInputter));

                                // cim_105 : Envelope approve by ICD_Authorizer
                                case "cim_105" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdAuthorizer)
                                                ? envelopeController.cim_105(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_106 : Envelope reject by ICD_Authorizer
                                case "cim_106" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdAuthorizer)
                                                ? envelopeController.cim_106(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_107 : Envelope approve by CMD_Inputter
                                case "cim_107" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdInputter)
                                                ? envelopeController.cim_107(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_108 : Envelope reject by CMD_Inputter
                                case "cim_108" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdInputter)
                                                ? envelopeController.cim_108(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_109 : Envelope approve by CMD_Authorizer
                                case "cim_109" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdAuthorizer)
                                                ? envelopeController.cim_109(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_110 : Envelope reject by CMD_Authorizer
                                case "cim_110" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdAuthorizer)
                                                ? envelopeController.cim_110(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_111 : Envelope approve by CSD_Inputter
                                case "cim_111" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter)
                                                ? envelopeController.cim_111(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_112 : Envelope reject by CSD_Inputter
                                case "cim_112" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter)
                                                ? envelopeController.cim_112(data, branchId, unitCode, userId,
                                                                userName)
                                                : utilities.forbidden();

                                // cim_113 : Envelope approve by CSD_Authorizer
                                case "cim_113" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? envelopeController.cim_113(data, branchId, unitCode, userId,
                                                                userName)
                                                : utilities.forbidden();

                                // cim_114 : Envelope reject by CSD_Authorizer
                                case "cim_114" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? envelopeController.cim_114(data, branchId, unitCode, userId,
                                                                userName)
                                                : utilities.forbidden();

                                // cim_115 : Get list of envelopes my request
                                case "cim_115" -> envelopeController.cim_115(data, userId, branchId, unitCode,
                                                utilities.getFirstRole(userRoles, roleAdmin, roleCsdAuthorizer,
                                                                roleCsdInputter,
                                                                roleCmdAuthorizer,
                                                                roleCmdInputter, roleIcdAuthorizer, roleIcdInputter));

                                // cim_116 : Get list of envelopes approval
                                case "cim_116" -> envelopeController.cim_116(data, userId, branchId, unitCode,
                                                utilities.getFirstRole(userRoles, roleAdmin, roleCsdAuthorizer,
                                                                roleCsdInputter,
                                                                roleCmdAuthorizer,
                                                                roleCmdInputter, roleIcdAuthorizer));

                                // cim_201: create new box
                                case "cim_201" ->
                                        utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter, roleCsdAuthorizer)
                                                        ? boxController.cim_201(data, branchId, unitCode, userId,
                                                                        userName)
                                                        : utilities.forbidden();

                                // cim_202: update box
                                case "cim_202" ->
                                        utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter, roleCsdAuthorizer)
                                                        ? boxController.cim_202(data, branchId, unitCode, userId,
                                                                        userName)
                                                        : utilities.forbidden();

                                // cim_203: get detail of box
                                case "cim_203" -> boxController.cim_203(data);

                                // cim_204: Box page
                                case "cim_204" -> boxController.cim_204(data, branchId,
                                                utilities.getFirstRole(userRoles, roleAdmin, roleCsdAuthorizer,
                                                                roleCsdInputter));

                                // cim_301: create new stock cycle
                                case "cim_301" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter,
                                                roleCsdAuthorizer, roleRmdInputter, roleRmdAuthorizer)
                                                                ? stockCycleController.cim_301(data, branchId, unitCode,
                                                                                userId,
                                                                                userName)
                                                                : utilities.forbidden();

                                // cim_302: edit stock cycle
                                case "cim_302" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter,
                                                roleCsdAuthorizer, roleRmdInputter, roleRmdAuthorizer)
                                                                ? stockCycleController.cim_302(data,
                                                                                branchId, unitCode, userId, userName)
                                                                : utilities.forbidden();

                                // cim_303: get detail of stock cycle
                                case "cim_303" -> stockCycleController.cim_303(data);

                                // cim_304: get list of stock cycle
                                case "cim_304" -> stockCycleController.cim_304(data, branchId,
                                                utilities.getFirstRole(userRoles, roleAdmin, roleCsdAuthorizer,
                                                                roleCsdInputter, roleRmdInputter, roleRmdAuthorizer));

                                // cim_305: approve stock cycle
                                case "cim_305" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? stockCycleController.cim_305(data, branchId, unitCode, userId,
                                                                userName)
                                                : utilities.forbidden();

                                // cim_306: reject stock cycle
                                case "cim_306" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? stockCycleController.cim_306(data, branchId, unitCode, userId,
                                                                userName)
                                                : utilities.forbidden();

                                // cim_307: list envelop by box id
                                case "cim_307" -> stockCycleController.cim_307(data);

                                // cim_308 : cycle submit MB
                                case "cim_308" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter,
                                                roleCsdAuthorizer, roleRmdInputter, roleRmdAuthorizer)
                                                                ? mbController.cimb_003(data, branchId, unitCode,
                                                                                userId, userName)
                                                                : utilities.forbidden();

                                // cim_401: borrow create
                                case "cim_401" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdInputter)
                                                ? borrowController.cim_401(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_402: borrow detail
                                case "cim_402" -> borrowController.cim_402(data);

                                // cim_403: borrow approve by ICD_Authorizer
                                case "cim_403" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdAuthorizer)
                                                ? borrowController.cim_403(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_404: borrow reject by ICD_Authorizer
                                case "cim_404" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdAuthorizer)
                                                ? borrowController.cim_404(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_405: borrow approve by CMD_Inputter
                                case "cim_405" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdInputter)
                                                ? borrowController.cim_405(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_406: borrow reject by CMD_Inputter
                                case "cim_406" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdInputter)
                                                ? borrowController.cim_406(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_407: borrow approve by CMD_Authorizer
                                case "cim_407" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdAuthorizer)
                                                ? borrowController.cim_407(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_408: borrow reject by CMD_Authorizer
                                case "cim_408" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdAuthorizer)
                                                ? borrowController.cim_408(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_409: borrow approve by CSD_Inputter
                                case "cim_409" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter)
                                                ? borrowController.cim_409(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_410: borrow reject by CSD_Inputter
                                case "cim_410" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter)
                                                ? borrowController.cim_410(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_411: borrow approve by CSD_Authorizer
                                case "cim_411" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? borrowController.cim_411(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_412: borrow reject by CSD_Authorizer
                                case "cim_412" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? borrowController.cim_412(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_413: Borrow update
                                case "cim_413" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdInputter)
                                                ? borrowController.cim_413(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_414: borrow return by ICD_Authorizer
                                case "cim_414" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdInputter)
                                                ? borrowController.cim_414(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_501: release create
                                case "cim_501" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdInputter)
                                                ? releaseController.cim_501(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_502: release by user
                                case "cim_502" -> releaseController.cim_502(data);

                                // cim_503: release update
                                case "cim_503" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdInputter)
                                                ? releaseController.cim_503(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_504: release approve by ICD_Authorizer
                                case "cim_504" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdAuthorizer)
                                                ? releaseController.cim_504(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_505: release reject by ICD_Authorizer
                                case "cim_505" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdAuthorizer)
                                                ? releaseController.cim_505(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_506: release approve by CMD_Inputter
                                case "cim_506" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdInputter)
                                                ? releaseController.cim_506(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_507: release reject by CMD_Inputter
                                case "cim_507" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdInputter)
                                                ? releaseController.cim_507(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_508: release approve by CMD_Authorizer
                                case "cim_508" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdAuthorizer)
                                                ? releaseController.cim_508(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_509: release reject by CMD_Authorizer
                                case "cim_509" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdAuthorizer)
                                                ? releaseController.cim_509(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_510: release approve by CSD_Inputter
                                case "cim_510" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter)
                                                ? releaseController.cim_510(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_511: release reject by CSD_Inputter
                                case "cim_511" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter)
                                                ? releaseController.cim_511(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_512: release approve by CSD_Authorizer
                                case "cim_512" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? releaseController.cim_512(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_513: release reject by CSD_Authorizer
                                case "cim_513" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? releaseController.cim_513(data, branchId, unitCode, userId, userName)
                                                : utilities.forbidden();

                                // cim_600: modification get envelope by envNo
                                case "cim_600" -> modificationController.cim_600(data);

                                // cim_601: modification create
                                case "cim_601" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdInputter)
                                                ? modificationController.cim_601(data, branchId, unitCode, userId,
                                                                userName)
                                                : utilities.forbidden();

                                // cim_602: modification update
                                case "cim_602" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdInputter)
                                                ? modificationController.cim_602(data, branchId, unitCode, userId,
                                                                userName)
                                                : utilities.forbidden();

                                // cim_603: modification detail
                                case "cim_603" -> modificationController.cim_603(data);

                                // cim_604: modification approve by ICD_Authorizer
                                case "cim_604" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdAuthorizer)
                                                ? modificationController.cim_604(data, branchId, unitCode,
                                                                userId, userName)
                                                : utilities.forbidden();

                                // cim_605: modification reject by ICD_Authorizer
                                case "cim_605" -> utilities.hasAnyRole(userRoles, roleAdmin, roleIcdAuthorizer)
                                                ? modificationController.cim_605(data, branchId, unitCode,
                                                                userId, userName)
                                                : utilities.forbidden();

                                // cim_606: modification checked by CMD_Inputter
                                case "cim_606" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdInputter)
                                                ? modificationController.cim_606(data, branchId, unitCode,
                                                                userId, userName)
                                                : utilities.forbidden();

                                // cim_607: modification reject by CMD_Inputter
                                case "cim_607" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdInputter)
                                                ? modificationController.cim_607(data, branchId, unitCode,
                                                                userId, userName)
                                                : utilities.forbidden();

                                // cim_608: modification approve by CMD_Authorizer
                                case "cim_608" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdAuthorizer)
                                                ? modificationController.cim_608(data, branchId, unitCode,
                                                                userId, userName)
                                                : utilities.forbidden();

                                // cim_609: modification reject by CMD_Authorizer
                                case "cim_609" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCmdAuthorizer)
                                                ? modificationController.cim_609(data, branchId, unitCode,
                                                                userId, userName)
                                                : utilities.forbidden();

                                // cim_610: modification approve by CSD_Inputter
                                case "cim_610" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter)
                                                ? modificationController.cim_610(data, branchId, unitCode,
                                                                userId, userName)
                                                : utilities.forbidden();

                                // cim_611: modification reject by CSD_Inputter
                                case "cim_611" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdInputter)
                                                ? modificationController.cim_611(data, branchId, unitCode,
                                                                userId, userName)
                                                : utilities.forbidden();

                                // cim_612: modification approve by CSD_Authorizer
                                case "cim_612" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? modificationController.cim_612(data, branchId, unitCode,
                                                                userId, userName)
                                                : utilities.forbidden();

                                // cim_613: modification reject by CSD_Authorizer
                                case "cim_613" -> utilities.hasAnyRole(userRoles, roleAdmin, roleCsdAuthorizer)
                                                ? modificationController.cim_613(data, branchId, unitCode,
                                                                userId, userName)
                                                : utilities.forbidden();

                                // cim_701: reconciliation dashboard
                                case "cim_701" -> reconcileController.cim_701(data);

                                // cim_702: list page reconciliation
                                case "cim_702" -> reconcileController.cim_702(data);

                                // cim_703: reconcile detail
                                case "cim_703" -> reconcileController.cim_703(data);

                                // cim_801: count approval of envelope
                                case "cim_801" -> reconcileController.cim_801(data, userId, branchId, unitCode,
                                                utilities.getFirstRole(userRoles, roleAdmin, roleIcdInputter,
                                                                roleIcdAuthorizer,
                                                                roleRmdInputter, roleRmdAuthorizer,
                                                                roleCmdInputter, roleCmdAuthorizer,
                                                                roleCsdInputter, roleCsdAuthorizer));

                                // cim_802: Dashboard Page
                                case "cim_802" -> reconcileController.cim_802(data, userId, branchId, unitCode,
                                                utilities.getFirstRole(userRoles, roleAdmin, roleIcdInputter,
                                                                roleIcdAuthorizer,
                                                                roleRmdInputter, roleRmdAuthorizer,
                                                                roleCmdInputter, roleCmdAuthorizer,
                                                                roleCsdInputter, roleCsdAuthorizer));

                                default -> utilities.badRequest("The process are not matching");
                        };
                } catch (

                Exception e) {
                        log.error("Error processing /doProcess request (msgId={})", msgId, e);
                        return utilities.internalError();
                }
        }
}