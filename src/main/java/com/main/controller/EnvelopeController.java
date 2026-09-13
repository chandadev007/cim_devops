package com.main.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.main.model.Envelope;
import com.main.model.Pagination;
import com.main.model.TemplateResponse;
import com.main.model.TemplateResponseWithPagination;
import com.main.service.EnvelopeService;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class EnvelopeController {

    private static final Logger log = LoggerFactory.getLogger(EnvelopeController.class);

    // Workflow stage codes
    private static final String STAGE_ICD = "1.1";
    private static final String STAGE_CMD_INPUTTER = "2.1";
    private static final String STAGE_CMD_AUTHORIZER = "3.1";
    private static final String STAGE_CSD_INPUTTER = "4.1";
    private static final String STAGE_CSD_AUTHORIZER = "5.1";

    // Audit log actions
    private static final String ACTION_CREATE = "CREATE";
    private static final String ACTION_EDIT = "EDIT/UPDATE";
    private static final String ACTION_APPROVE = "CHECK/APPROVE";
    private static final String ACTION_REJECT = "REJECT";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Utilities utilities;
    private final EnvelopeService envelopeService;

    public EnvelopeController(Utilities utilities, EnvelopeService envelopeService) {
        this.utilities = utilities;
        this.envelopeService = envelopeService;
    }

    // cim_101 : ENVELOPE_CREATE
    public ResponseEntity<?> cim_101(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {

            String customerCif = data.path("customerCif").asText();
            String customerName = data.path("customerName").asText();
            String receiveDate = data.path("receiveDate").asText();
            String registerDate = data.path("registerDate").asText();
            String address = data.path("address").asText();

            // init envelope to db
            String procedureCreate = envelopeService.evelopeCreate(branchId, unitCode, customerCif, customerName,
                    receiveDate, registerDate, address);

            JsonNode procedureCreateNode = objectMapper.readTree(procedureCreate);
            String outEnvId = procedureCreateNode.path("out_env_id").asText();
            String pResult = procedureCreateNode.path("p_result").asText();

            if (!isSuccess(pResult) || isBlank(outEnvId)) {
                return failure("The process failed to execute: " + pResult);
            }

            // create user log
            envelopeService.envelopUserLog(outEnvId, userId, userName, ACTION_CREATE, "", branchId, unitCode);

            // init mortgate to db
            JsonNode mortgageListNode = data.path("mortgages");
            if (mortgageListNode != null) {
                for (JsonNode mortgage : mortgageListNode) {
                    String mortgageType = mortgage.path("mortgageType").asText();
                    String mortgageRef = mortgage.path("mortgageRef").asText();
                    String qty = mortgage.path("qty").asText();
                    String original = mortgage.path("original").asText();
                    String trueCopy = mortgage.path("trueCopy").asText();
                    String copySign = mortgage.path("copySign").asText();
                    String copy = mortgage.path("copy").asText();

                    envelopeService.mortgageCreate(outEnvId, mortgageType, mortgageRef, qty, original, trueCopy,
                            copySign, copy);
                }
            }

            // init collateral to db
            JsonNode collateralListNode = data.path("collaterals");
            if (collateralListNode != null) {
                for (JsonNode collateral : collateralListNode) {
                    String collateralNo = collateral.path("collateralNo").asText();
                    String collateralType = collateral.path("collateralType").asText();
                    String original = collateral.path("original").asText();
                    String qty = collateral.path("qty").asText();
                    String amountValuation = collateral.path("amountValuation").asText();
                    String amountValuationKhr = collateral.path("amountValuationKhr").asText();
                    String issuedDate = collateral.path("issuedDate").asText();
                    String collStatus = collateral.path("collStatus").asText();

                    envelopeService.collateralCreate(outEnvId, collateralNo, collateralType, original,
                            qty, amountValuation, amountValuationKhr, issuedDate, collStatus);
                }
            }
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_101 (ENVELOPE_CREATE)", e);
            return internalError();
        }
    }

    // cim_102 : ENVELOPE_EDIT
    public ResponseEntity<?> cim_102(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {

            String envId = data.path("id").asText();
            String customerCif = data.path("customerCif").asText();
            String customerName = data.path("customerName").asText();
            String receiveDate = data.path("receiveDate").asText();
            String registerDate = data.path("registerDate").asText();
            String address = data.path("address").asText();

            // edit envelope
            String procedureEdit = envelopeService.envelopeEdit(envId, branchId, unitCode, customerCif, customerName,
                    receiveDate, registerDate, address);

            JsonNode procedureEditNode = objectMapper.readTree(procedureEdit);
            String pResult = procedureEditNode.path("p_result").asText();

            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            envelopeService.envelopUserLog(envId, userId, userName, ACTION_EDIT, "", branchId, unitCode);

            // update mortgage to db
            JsonNode mortgageListNode = data.path("mortgages");
            if (mortgageListNode != null) {
                for (JsonNode mortgage : mortgageListNode) {
                    String mortgageId = mortgage.path("mortgageId").asText();
                    String mortgageType = mortgage.path("mortgageType").asText();
                    String mortgageRef = mortgage.path("mortgageRef").asText();
                    String qty = mortgage.path("qty").asText();
                    String original = mortgage.path("original").asText();
                    String trueCopy = mortgage.path("trueCopy").asText();
                    String copySign = mortgage.path("copySign").asText();
                    String copy = mortgage.path("copy").asText();
                    String status = mortgage.path("status").asText();

                    envelopeService.mortgageEdit(envId, mortgageId, mortgageType, mortgageRef, qty, original, trueCopy,
                            copySign, copy, status);
                }
            }

            // update collateral to db
            JsonNode collateralListNode = data.path("collaterals");
            if (collateralListNode != null) {
                for (JsonNode collateral : collateralListNode) {
                    String collateralId = collateral.path("collateralId").asText();
                    String collateralNo = collateral.path("collateralNo").asText();
                    String collateralType = collateral.path("collateralType").asText();
                    String original = collateral.path("original").asText();
                    String qty = collateral.path("qty").asText();
                    String amountValuation = collateral.path("amountValuation").asText();
                    String amountValuationKhr = collateral.path("amountValuationKhr").asText();
                    String issuedDate = collateral.path("issuedDate").asText();
                    String collStatus = collateral.path("collStatus").asText();
                    String status = collateral.path("status").asText();

                    envelopeService.collateralEdit(envId, collateralId, collateralNo, collateralType, original,
                            qty, amountValuation, amountValuationKhr, issuedDate, collStatus, status);
                }
            }
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_102 (ENVELOPE_EDIT)", e);
            return internalError();
        }
    }

    // cim_103 : ENVELOPE_DETAIL
    public ResponseEntity<?> cim_103(JsonNode data) {
        try {
            String envId = data.path("id").asText();
            if (isBlank(envId)) {
                return failure("Envelope ID is required");
            }

            // Get envelope detail
            Envelope envelope = envelopeService.getEnvelopeById(envId);
            envelope.setMortgages(envelopeService.getMortgagesByEnvId(envId));
            envelope.setCollaterals(envelopeService.getCollateralsByEnvId(envId));
            envelope.setUserHistories(envelopeService.getUserHistoriesByEnvId(envId));

            TemplateResponse<Envelope> response = new TemplateResponse<>();
            response.setError("0");
            response.setErrorDetail("Process executed successfully");
            response.setData(envelope);

            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_103 (ENVELOPE_DETAIL)", e);
            return internalError();
        }
    }

    // cim_104 : ENVELOPE_LIST
    public ResponseEntity<?> cim_104(JsonNode data, String branchId, String unitCode, String userId, String roleName) {
        try {
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);
            String search = data.path("search").asText();
            String type = data.path("type").asText();
            String status = data.path("status").asText();

            List<Map<String, Object>> envelopes = envelopeService.getEnvelopPageList(page, size, search, status,
                    roleName, type,
                    branchId, unitCode, userId);
            int count = envelopeService.countEnvelopPageList(search, status, roleName, type,
                    branchId, unitCode, userId);

            TemplateResponseWithPagination<List<Map<String, Object>>> response = buildPagedResponse(envelopes, count,
                    page, size,
                    "Process executed successfully");

            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_104 (ENVELOPE_LIST)", e);
            return internalError();
        }
    }

    // cim_105 : Envelope approve by ICD_Authorizer
    public ResponseEntity<?> cim_105(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (isBlank(envId)) {
                return failure("Envelope ID is required");
            }

            return approveAndLog(envId, STAGE_ICD, "", "", userId, userName, comment, branchId, unitCode);
        } catch (Exception e) {
            log.error("Error processing cim_105 (approve ICD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_106 : Envelope reject by ICD_Authorizer
    public ResponseEntity<?> cim_106(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (isBlank(envId)) {
                return failure("Envelope ID is required");
            }

            return rejectAndLog(envId, STAGE_ICD, userId, userName, comment, branchId, unitCode);
        } catch (Exception e) {
            log.error("Error processing cim_106 (reject ICD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_107 : Envelope approve by CMD_Inputter
    public ResponseEntity<?> cim_107(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (isBlank(envId)) {
                return failure("Envelope ID is required");
            }

            // validate each collateral's T24 collateral number
            JsonNode collateralListNode = data.path("collaterals");
            for (JsonNode collateral : collateralListNode) {
                String collateralId = collateral.path("collateralId").asText();
                String collateralNo = collateral.path("t24CollateralId").asText();

                if (isBlank(collateralId) || isBlank(collateralNo)) {
                    return failure("CollateralId is required");
                }

                String procedureResult = envelopeService.collateralValidation(collateralNo);
                JsonNode procedureNode = objectMapper.readTree(procedureResult);
                String pResult = procedureNode.path("p_result").asText();
                if (!isSuccess(pResult)) {
                    return failure(pResult);
                }
            }

            ResponseEntity<?> approveResult = approveAndLog(envId, STAGE_CMD_INPUTTER, "", "", userId, userName,
                    comment, branchId, unitCode);
            if (isFailure(approveResult)) {
                return approveResult;
            }

            // update T24 collateral no after successful approval
            for (JsonNode collateral : collateralListNode) {
                String collateralId = collateral.path("collateralId").asText();
                String collateralNo = collateral.path("t24CollateralId").asText();
                envelopeService.updateCollateralNo(envId, collateralId, collateralNo);
            }

            return approveResult;
        } catch (Exception e) {
            log.error("Error processing cim_107 (approve CMD_Inputter)", e);
            return internalError();
        }
    }

    // cim_108 : Envelope reject by CMD_Inputter
    public ResponseEntity<?> cim_108(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (isBlank(envId)) {
                return failure("Envelope ID is required");
            }

            return rejectAndLog(envId, STAGE_CMD_INPUTTER, userId, userName, comment, branchId, unitCode);
        } catch (Exception e) {
            log.error("Error processing cim_108 (reject CMD_Inputter)", e);
            return internalError();
        }
    }

    // cim_109 : Envelope approve CMD_Authorizer
    public ResponseEntity<?> cim_109(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (isBlank(envId)) {
                return failure("Envelope ID is required");
            }

            ResponseEntity<?> collateralCheck = checkCollateralExists(envId);
            if (collateralCheck != null) {
                return collateralCheck;
            }

            return approveAndLog(envId, STAGE_CMD_AUTHORIZER, "", "", userId, userName, comment, branchId,
                    unitCode);
        } catch (Exception e) {
            log.error("Error processing cim_109 (approve CMD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_110 : Envelope reject CMD_Authorizer
    public ResponseEntity<?> cim_110(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (isBlank(envId)) {
                return failure("Envelope ID is required");
            }

            return rejectAndLog(envId, STAGE_CMD_AUTHORIZER, userId, userName, comment, branchId, unitCode);
        } catch (Exception e) {
            log.error("Error processing cim_110 (reject CMD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_111 : Envelope approve by CSD_Inputter
    public ResponseEntity<?> cim_111(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();
            String boxId = data.path("boxId").asText();
            String receiptSheet = data.path("receiptSheet").asText();

            if (isBlank(envId)) {
                return failure("Envelope ID is required");
            }
            if (isBlank(boxId) || isBlank(receiptSheet)) {
                return failure("Box ID and Receipt Sheet is required");
            }

            // Check available space in box
            String boxCheck = envelopeService.envelopeCheckBox("", boxId);
            JsonNode boxCheckNode = objectMapper.readTree(boxCheck);
            String bResult = boxCheckNode.path("p_result").asText();
            if (!isSuccess(bResult)) {
                return failure(bResult);
            }

            ResponseEntity<?> collateralCheck = checkCollateralExists(envId);
            if (collateralCheck != null) {
                return collateralCheck;
            }

            return approveAndLog(envId, STAGE_CSD_INPUTTER, boxId, receiptSheet, userId, userName, comment, branchId,
                    unitCode);
        } catch (Exception e) {
            log.error("Error processing cim_111 (approve CSD_Inputter)", e);
            return internalError();
        }
    }

    // cim_112 : Envelope reject CSD_Inputter
    public ResponseEntity<?> cim_112(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (isBlank(envId)) {
                return failure("Envelope ID is required");
            }

            return rejectAndLog(envId, STAGE_CSD_INPUTTER, userId, userName, comment, branchId, unitCode);
        } catch (Exception e) {
            log.error("Error processing cim_112 (reject CSD_Inputter)", e);
            return internalError();
        }
    }

    // cim_113 : Envelope approve by CSD_Authorizer
    public ResponseEntity<?> cim_113(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (isBlank(envId)) {
                return failure("Envelope ID is required");
            }

            ResponseEntity<?> collateralCheck = checkCollateralExists(envId);
            if (collateralCheck != null) {
                return collateralCheck;
            }

            // Check available space in box
            String boxCheck = envelopeService.envelopeCheckBox(envId, "");
            JsonNode boxCheckNode = objectMapper.readTree(boxCheck);
            String bResult = boxCheckNode.path("p_result").asText();
            if (!isSuccess(bResult)) {
                return failure(bResult);
            }

            return approveAndLog(envId, STAGE_CSD_AUTHORIZER, "", "", userId, userName, comment, branchId,
                    unitCode);
        } catch (Exception e) {
            log.error("Error processing cim_113 (approve CSD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_114 : Envelope reject CSD_Authorizer
    public ResponseEntity<?> cim_114(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (isBlank(envId)) {
                return failure("Envelope ID is required");
            }

            return rejectAndLog(envId, STAGE_CSD_AUTHORIZER, userId, userName, comment, branchId, unitCode);
        } catch (Exception e) {
            log.error("Error processing cim_114 (reject CSD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_115 : Get list of envelopes my request
    public ResponseEntity<?> cim_115(JsonNode data, String userId, String branchId, String unitCode, String roleName) {
        try {
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);
            String search = data.path("search").asText();
            String status = data.path("status").asText();
            String type = data.path("type").asText();

            List<Map<String, Object>> envelopes = envelopeService.getEnvelopeListMyRequests(page, size, search,
                    roleName, type,
                    status, branchId, unitCode, userId);
            int count = envelopeService.countEnvelopeListMyRequests(search, roleName, type,
                    status, branchId, unitCode, userId);

            TemplateResponseWithPagination<List<Map<String, Object>>> response = buildPagedResponse(envelopes, count,
                    page, size,
                    "Success");
            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_115 (my requests list)", e);
            return internalError();
        }
    }

    // cim_116 : Get list of envelopes approval
    public ResponseEntity<?> cim_116(JsonNode data, String userId, String branchId, String unitCode, String roleName) {
        try {
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);
            String search = data.path("search").asText();
            String type = data.path("type").asText();

            List<Map<String, Object>> envelopes = envelopeService.getApprovalEnvelope(page, size, search, type,
                    roleName, branchId,
                    unitCode, userId);
            int count = envelopeService.countApprovalEnvelope(search, type, roleName, branchId, unitCode, userId);

            TemplateResponseWithPagination<List<Map<String, Object>>> response = buildPagedResponse(envelopes, count,
                    page, size,
                    "Success");
            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_116 (approval list)", e);
            return internalError();
        }
    }

    private ResponseEntity<?> approveAndLog(String envId, String stage, String boxId, String receiptSheet,
            String userId, String userName, String comment, String branchId, String unitCode) throws Exception {
        String procedureResult = envelopeService.envelopeApprove(envId, stage, boxId, receiptSheet);
        JsonNode procedureNode = objectMapper.readTree(procedureResult);
        String pResult = procedureNode.path("p_result").asText();

        if (!isSuccess(pResult)) {
            return failure("The process failed to execute: " + pResult);
        }

        envelopeService.envelopUserLog(envId, userId, userName, ACTION_APPROVE, comment, branchId, unitCode);
        return success();
    }

    private ResponseEntity<?> rejectAndLog(String envId, String stage, String userId, String userName, String comment,
            String branchId, String unitCode) throws Exception {
        String procedureResult = envelopeService.envelopeReject(envId, stage);
        JsonNode procedureNode = objectMapper.readTree(procedureResult);
        String pResult = procedureNode.path("p_result").asText();

        if (!isSuccess(pResult)) {
            return failure("The process failed to execute: " + pResult);
        }

        envelopeService.envelopUserLog(envId, userId, userName, ACTION_REJECT, comment, branchId, unitCode);
        return success();
    }

    private ResponseEntity<?> checkCollateralExists(String envId) throws Exception {
        String collateralProcedure = envelopeService.collateralExist(envId);
        JsonNode collateralNode = objectMapper.readTree(collateralProcedure);
        String cResult = collateralNode.path("p_result").asText();

        if (!isSuccess(cResult)) {
            String pOutput = collateralNode.path("p_output").asText();
            if (!isBlank(pOutput)) {
                return failure(pOutput);
            }
        }
        return null;
    }

    private <T> TemplateResponseWithPagination<T> buildPagedResponse(
            T envelopes, int count,
            int page, int size, String message) {

        int totalPages = count / size;
        if (count % size > 0) {
            totalPages++;
        }

        Pagination pagination = new Pagination();
        pagination.setTotalPages(totalPages);
        pagination.setPageIndex(page);
        pagination.setPageSize(size);
        pagination.setFirstPage(1);
        pagination.setLastPage(totalPages);
        pagination.setTotalElements(count);

        TemplateResponseWithPagination<T> response = new TemplateResponseWithPagination<>();
        response.setError("0");
        response.setErrorDetail(message);
        response.setData(envelopes);
        response.setPageable(pagination);
        return response;
    }

    private boolean isBlank(String s) {
        return s == null || s.isEmpty();
    }

    private boolean isSuccess(String result) {
        return result != null && "success".equalsIgnoreCase(result);
    }

    private boolean isFailure(ResponseEntity<?> response) {
        Object body = response.getBody();
        return !(body instanceof Map) || !"0".equals(((Map<?, ?>) body).get("error"));
    }

    private ResponseEntity<?> ok(Object body) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
    }

    private ResponseEntity<?> success() {
        return ok(Map.of("error", "0", "errorDetail", "Process executed successfully"));
    }

    private ResponseEntity<?> failure(String detail) {
        return ok(Map.of("error", "1", "errorDetail", detail == null ? "" : detail));
    }

    private ResponseEntity<?> internalError() {
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(utilities.buildErrorJson("Error Internal Server"));
    }

}