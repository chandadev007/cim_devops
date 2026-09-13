package com.main.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.main.model.Envelope;
import com.main.model.TemplateResponse;
import com.main.service.EnvelopeService;
import com.main.service.ReleaseService;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class ReleaseController {

    private static final Logger log = LoggerFactory.getLogger(ReleaseController.class);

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
    private final ReleaseService releaseService;
    private final EnvelopeService envelopeService;

    public ReleaseController(Utilities utilities, ReleaseService releaseService, EnvelopeService envelopeService) {
        this.utilities = utilities;
        this.releaseService = releaseService;
        this.envelopeService = envelopeService;
    }

    // cim_501: Release Create
    public ResponseEntity<?> cim_501(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String reason = data.path("reason").asText();
            String releaseDate = data.path("releaseDate").asText();
            String customerCif = data.path("customerCif").asText();
            String releaseType = data.path("releaseType").asText();

            String procedureResult = releaseService.releaseCreate(branchId, unitCode, reason, releaseDate, customerCif,
                    releaseType);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);

            String pResult = procedureNode.path("p_result").asText();
            String outId = procedureNode.path("out_id").asText();
            if (!isSuccess(pResult) || isBlank(outId)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(outId, userId, userName, ACTION_CREATE, "", "Release Created", branchId,
                    unitCode);

            // release item
            JsonNode envelopes = data.path("envelopes");
            if (envelopes != null) {
                for (JsonNode envelope : envelopes) {
                    String envId = envelope.path("envId").asText();

                    JsonNode mortgages = envelope.path("mortgages");
                    JsonNode collaterals = envelope.path("collaterals");

                    // mortgage
                    if (mortgages != null) {
                        for (JsonNode mortgage : mortgages) {
                            String mortgageId = mortgage.path("mortgageId").asText();
                            String mortgageQty = mortgage.path("qty").asText("");
                            releaseService.releaseItem(outId, envId, "1", mortgageId, mortgageQty);
                        }
                    }

                    // collateral
                    if (collaterals != null) {
                        for (JsonNode collateral : collaterals) {
                            String collateralId = collateral.path("collateralId").asText();
                            String collateralQty = collateral.path("qty").asText("");
                            releaseService.releaseItem(outId, envId, "2", collateralId, collateralQty);
                        }
                    }
                }
            }

            return success();
        } catch (Exception e) {
            log.error("Error processing cim_501 (create release)", e);
            return internalError();
        }
    }

    // cim_502: Release Detail View
    public ResponseEntity<?> cim_502(JsonNode data) {
        try {
            String releaseId = data.path("releaseId").asText();
            if (isBlank(releaseId)) {
                return failure("Release ID is required");
            }

            Map<String, Object> release = releaseService.getReleaseDetailsById(releaseId);
            List<Map<String, Object>> envelopes = releaseService.getEnvelopesByReleaseId(releaseId);
            for (Map<String, Object> envelope : envelopes) {
                String envId = (String) envelope.get("envId");
                Envelope envelopeDetail = envelopeService.getEnvelopeById(envId);

                envelope.put("customerCif", envelopeDetail.getCustomerCif());
                envelope.put("customerName", envelopeDetail.getCustomerName());
                envelope.put("receiveDate", envelopeDetail.getReceiveDate());
                envelope.put("registerDate", envelopeDetail.getRegisterDate());
                envelope.put("boxId", envelopeDetail.getBoxId());
                envelope.put("boxNo", envelopeDetail.getBoxNo());
                envelope.put("status", envelopeDetail.getStatus());
                envelope.put("receiptSheet", envelopeDetail.getReceiptSheet());
                envelope.put("address", envelopeDetail.getAddress());

                List<Map<String, Object>> collaterals = releaseService.getCollateralDocsByReleaseId(releaseId, envId);
                List<Map<String, Object>> mortgages = releaseService.getMortgageDocsByReleaseId(releaseId, envId);
                envelope.put("collaterals", collaterals);
                envelope.put("mortgages", mortgages);
            }
            release.put("envelopes", envelopes);
            release.put("userHistories", releaseService.getUserHistoriesByReleaseId(releaseId));

            // template response data
            TemplateResponse<Map<String, Object>> response = new TemplateResponse<>();
            response.setError("0");
            response.setErrorDetail("Process executed successfully");
            response.setData(release);

            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_502 (release detail view)", e);
            return internalError();
        }
    }

    // cim_503: Release Edit
    public ResponseEntity<?> cim_503(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asText();
            if (isBlank(releaseId)) {
                return failure("Release ID is required");
            }

            String reason = data.path("reason").asText();
            String releaseDate = data.path("releaseDate").asText();
            String customerCif = data.path("customerCif").asText();
            String releaseType = data.path("releaseType").asText();

            String procedureResult = releaseService.releaseEdit(releaseId, branchId, unitCode, reason, releaseDate,
                    customerCif, releaseType);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);

            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_EDIT, "", "Release Edited", branchId,
                    unitCode);

            // release item
            JsonNode envelopes = data.path("envelopes");
            if (envelopes != null) {
                for (JsonNode envelope : envelopes) {
                    String envId = envelope.path("envId").asText();

                    JsonNode mortgages = envelope.path("mortgages");
                    JsonNode collaterals = envelope.path("collaterals");

                    // mortgage
                    if (mortgages != null) {
                        for (JsonNode mortgage : mortgages) {
                            String releaseItemId = mortgage.path("releaseItemId").asText();
                            String mortgageId = mortgage.path("mortgageId").asText();
                            String qty = mortgage.path("qty").asText("");
                            String status = mortgage.path("status").asText();
                            releaseService.releaseItemEdit(releaseItemId, releaseId, envId, "1", mortgageId,
                                    qty, status);
                        }
                    }
                    // collateral
                    if (collaterals != null) {
                        for (JsonNode collateral : collaterals) {
                            String releaseItemId = collateral.path("releaseItemId").asText();
                            String collateralId = collateral.path("collateralId").asText();
                            String qty = collateral.path("qty").asText("");
                            String status = collateral.path("status").asText();
                            releaseService.releaseItemEdit(releaseItemId, releaseId, envId, "2", collateralId,
                                    qty, status);
                        }
                    }
                }
            }
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_503 (release edit)", e);
            return internalError();
        }
    }

    // cim_504: Release approve by ICD_Authorizer
    public ResponseEntity<?> cim_504(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(releaseId)) {
                return failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseApprove(releaseId, STAGE_ICD);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_APPROVE, comment,
                    "Loan Authorizer approved Release", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_504 (release approve by ICD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_505: Release reject by ICD_Authorizer
    public ResponseEntity<?> cim_505(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(releaseId)) {
                return failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseReject(releaseId, STAGE_ICD);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_REJECT, comment,
                    "Loan Authorizer rejected Release", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_505 (release reject by ICD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_506: Release approve by CMD_Inputter
    public ResponseEntity<?> cim_506(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(releaseId)) {
                return failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseApprove(releaseId, STAGE_CMD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_APPROVE, comment,
                    "CMD Inputter checked Release", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_506 (release checked by CMD_Inputter)", e);
            return internalError();
        }
    }

    // cim_507: Release reject by CMD_Inputter
    public ResponseEntity<?> cim_507(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(releaseId)) {
                return failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseReject(releaseId, STAGE_CMD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_REJECT, comment,
                    "CMD Inputter rejected Release", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_507 (release reject by CMD_Inputter)", e);
            return internalError();
        }
    }

    // cim_508: Release approve by CMD_Authorizer
    public ResponseEntity<?> cim_508(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(releaseId)) {
                return failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseApprove(releaseId, STAGE_CMD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_APPROVE, comment,
                    "CMD Authorizer approved Release", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_508 (release approve by CMD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_509: Release reject by CMD_Authorizer
    public ResponseEntity<?> cim_509(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(releaseId)) {
                return failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseReject(releaseId, STAGE_CMD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_REJECT, comment,
                    "CMD Authorizer rejected Release", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_509 (release reject by CMD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_510: Release approve by CSD_Inputter
    public ResponseEntity<?> cim_510(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(releaseId)) {
                return failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseApprove(releaseId, STAGE_CSD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_APPROVE, comment,
                    "CSD Inputter checked Release", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_510 (release checked by CSD_Inputter)", e);
            return internalError();
        }
    }

    // cim_511: Release reject by CSD_Inputter
    public ResponseEntity<?> cim_511(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(releaseId)) {
                return failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseReject(releaseId, STAGE_CSD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_REJECT, comment,
                    "CSD Inputter rejected Release", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_511 (release reject by CSD_Inputter)", e);
            return internalError();
        }
    }

    // cim_512: Release approve by CSD_Authorizer
    public ResponseEntity<?> cim_512(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(releaseId)) {
                return failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseApprove(releaseId, STAGE_CSD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_APPROVE, comment,
                    "CSD Authorizer approved Release", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_512 (release approve by CSD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_513: Release reject by CSD_Authorizer
    public ResponseEntity<?> cim_513(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(releaseId)) {
                return failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseReject(releaseId, STAGE_CSD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_REJECT, comment,
                    "CSD Authorizer rejected Release", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_513 (release reject by CSD_Authorizer)", e);
            return internalError();
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isEmpty();
    }

    private boolean isSuccess(String result) {
        return result != null && "success".equalsIgnoreCase(result);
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
