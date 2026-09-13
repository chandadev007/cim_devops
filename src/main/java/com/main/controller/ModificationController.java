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
import com.main.service.ModificationService;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class ModificationController {

    private static final Logger log = LoggerFactory.getLogger(ModificationController.class);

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
    private final ModificationService modificationService;
    private final EnvelopeService envelopeService;

    public ModificationController(Utilities utilities, ModificationService modificationService,
            EnvelopeService envelopeService) {
        this.utilities = utilities;
        this.modificationService = modificationService;
        this.envelopeService = envelopeService;
    }

    // cim_600: Get Modification Envelope by envNo
    public ResponseEntity<?> cim_600(JsonNode data) {
        try {
            String envNo = data.path("envNo").asText();
            if (isBlank(envNo)) {
                return success();
            }
            // Get envelope detail
            List<Envelope> envelopes = envelopeService.getEnvelopeByEnvNo(envNo);
            if (envelopes != null) {
                for (Envelope envelope : envelopes) {
                    envelope.setMortgages(envelopeService.getMortgagesByEnvId(envelope.getId()));
                    envelope.setCollaterals(envelopeService.getCollateralsByEnvId(envelope.getId()));
                }

                TemplateResponse<List<Envelope>> response = new TemplateResponse<>();
                response.setError("0");
                response.setErrorDetail("Process executed successfully");
                response.setData(envelopes);
                return ok(response);
            } else {
                return success();
            }
        } catch (Exception e) {
            log.error("Error processing cim_600 (get modification envelope by envNo)", e);
            return internalError();
        }
    }

    // cim_601: Modification Create
    public ResponseEntity<?> cim_601(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String envId = data.path("envId").asText();
            String receiptSheet = data.path("receiptSheet").asText();
            String boxId = data.path("boxId").asText();
            String customerCif = data.path("customerCif").asText();
            String customerName = data.path("customerName").asText();
            String receiveDate = data.path("receiveDate").asText();
            String registerDate = data.path("registerDate").asText();
            String address = data.path("address").asText();
            String modifyBy = data.path("modifyBy").asText();
            String modifyDepartment = data.path("modifyDepartment").asText();
            String reason = data.path("reason").asText();

            String procedureResult = modificationService.modificationCreate(branchId, unitCode, envId, receiptSheet,
                    boxId, customerCif,
                    customerName, receiveDate, registerDate, address, modifyBy, modifyDepartment, reason);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);

            String pResult = procedureNode.path("p_result").asText();
            String outId = procedureNode.path("out_id").asText();
            if (!isSuccess(pResult) || isBlank(outId)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(outId, userId, userName, ACTION_CREATE, "", "Modification Created",
                    branchId, unitCode);

            // Mortgages list
            JsonNode envMortgages = data.path("mortgages");
            if (envMortgages != null && envMortgages.isArray()) {
                for (JsonNode mortgage : envMortgages) {
                    String mortgageId = mortgage.path("mortgageId").asText();
                    String mortgageType = mortgage.path("mortgageType").asText();
                    String mortgageRef = mortgage.path("mortgageRef").asText();
                    String qty = mortgage.path("qty").asText();
                    String original = mortgage.path("original").asText();
                    String trueCopy = mortgage.path("trueCopy").asText();
                    String copySign = mortgage.path("copySign").asText();
                    String copy = mortgage.path("copy").asText();

                    modificationService.mortgageModificationCreate(outId, envId, mortgageId,
                            mortgageType, mortgageRef, qty, original, trueCopy, copySign, copy);
                }
            }
            // Collaterals list
            JsonNode envCollaterals = data.path("collaterals");
            if (envCollaterals != null && envCollaterals.isArray()) {
                for (JsonNode collateral : envCollaterals) {
                    String collateralId = collateral.path("collateralId").asText();
                    String collateralNo = collateral.path("collateralNo").asText();
                    String collateralType = collateral.path("collateralType").asText();
                    String original = collateral.path("original").asText();
                    String qty = collateral.path("qty").asText();
                    String amountValuation = collateral.path("amountValuation").asText();
                    String amountValuationKhr = collateral.path("amountValuationKhr").asText();
                    String issuedDate = collateral.path("issuedDate").asText();
                    String collStatus = collateral.path("collStatus").asText();
                    String t24CollateralId = collateral.path("t24CollateralId").asText();

                    System.out.println(amountValuation);

                    modificationService.collateralModificationCreate(outId, envId, collateralId,
                            collateralNo, collateralType, original, qty, amountValuation, amountValuationKhr,
                            issuedDate, collStatus, t24CollateralId);
                }

            }

            return success();
        } catch (Exception e) {
            log.error("Error processing cim_601 (create modification)", e);
            return internalError();
        }
    }

    // cim_602: Modification Edit / Update
    public ResponseEntity<?> cim_602(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asText();
            if (isBlank(modifyId)) {
                return failure("Modify ID is required");
            }

            String envId = data.path("envId").asText();
            String receiptSheet = data.path("receiptSheet").asText();
            String boxId = data.path("boxId").asText();
            String customerCif = data.path("customerCif").asText();
            String customerName = data.path("customerName").asText();
            String receiveDate = data.path("receiveDate").asText();
            String registerDate = data.path("registerDate").asText();
            String address = data.path("address").asText();
            String modifyBy = data.path("modifyBy").asText();
            String modifyDepartment = data.path("modifyDepartment").asText();
            String reason = data.path("reason").asText();

            String procedureResult = modificationService.modificationEdit(modifyId, envId, receiptSheet, boxId,
                    customerCif, customerName, receiveDate, registerDate, address, modifyBy, modifyDepartment, reason);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);

            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_EDIT, "", "Modification Edited",
                    branchId, unitCode);

            // Mortgages list (top-level)
            JsonNode mortgages = data.path("mortgages");
            if (mortgages != null && mortgages.isArray()) {
                for (JsonNode mortgage : mortgages) {
                    updateMortgageItem(mortgage, modifyId, envId);
                }
            }
            // Collaterals list (top-level)
            JsonNode collaterals = data.path("collaterals");
            if (collaterals != null && collaterals.isArray()) {
                for (JsonNode collateral : collaterals) {
                    updateCollateralItem(collateral, modifyId, envId);
                }
            }

            return success();
        } catch (Exception e) {
            log.error("Error processing cim_602 (update modification)", e);
            return internalError();
        }
    }

    // cim_603: Modification detail
    public ResponseEntity<?> cim_603(JsonNode data) {
        try {
            String modifyId = data.path("modifyId").asText();
            if (isBlank(modifyId)) {
                return failure("Modify ID is required");
            }
            Map<String, Object> modification = modificationService.getModificationById(modifyId);
            if (modification != null) {

                modification.put("collaterals", modificationService.getCollateralModificationByModifyId(modifyId));
                modification.put("mortgages", modificationService.getMortgageModificationByModifyId(modifyId));
                modification.put("userHistories", modificationService.getUserHistoriesByModifyId(modifyId));

                TemplateResponse<Map<String, Object>> response = new TemplateResponse<>();
                response.setError("0");
                response.setErrorDetail("Successfully");
                response.setData(modification);

                return ok(response);
            } else {
                return success();
            }
        } catch (Exception e) {

            log.error("Error processing cim_603 (modification detail)", e);
            return internalError();
        }
    }

    // cim_604: Modification approve by ICD_Authorizer
    public ResponseEntity<?> cim_604(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(modifyId)) {
                return failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationApprove(modifyId, STAGE_ICD);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_APPROVE, comment,
                    "Loan Authorizer approved Modification", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_604 (modification approve by ICD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_605: Modification reject by ICD_Authorizer
    public ResponseEntity<?> cim_605(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(modifyId)) {
                return failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationReject(modifyId, STAGE_ICD);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_REJECT, comment,
                    "Loan Authorizer rejected Modification", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_605 (modification reject by ICD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_606: Modification checked by CMD_Inputter
    public ResponseEntity<?> cim_606(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(modifyId)) {
                return failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationApprove(modifyId, STAGE_CMD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_APPROVE, comment,
                    "CMD Inputter checked Modification", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_606 (modification checked by CMD_Inputter)", e);
            return internalError();
        }
    }

    // cim_607: Modification reject by CMD_Inputter
    public ResponseEntity<?> cim_607(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(modifyId)) {
                return failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationReject(modifyId, STAGE_CMD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_REJECT, comment,
                    "CMD Inputter rejected Modification", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_607 (modification reject by CMD_Inputter)", e);
            return internalError();
        }
    }

    // cim_608: Modification approve by CMD_Authorizer
    public ResponseEntity<?> cim_608(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(modifyId)) {
                return failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationApprove(modifyId, STAGE_CMD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_APPROVE, comment,
                    "CMD Authorizer approved Modification", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_608 (modification approve by CMD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_609: Modification reject by CMD_Authorizer
    public ResponseEntity<?> cim_609(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(modifyId)) {
                return failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationReject(modifyId, STAGE_CMD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_REJECT, comment,
                    "CMD Authorizer rejected Modification", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_609 (modification reject by CMD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_610: Modification approve by CSD_Inputter
    public ResponseEntity<?> cim_610(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(modifyId)) {
                return failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationApprove(modifyId, STAGE_CSD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_APPROVE, comment,
                    "CSD Inputter checked Modification", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_610 (modification checked by CSD_Inputter)", e);
            return internalError();
        }
    }

    // cim_611: Modification reject by CSD_Inputter
    public ResponseEntity<?> cim_611(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(modifyId)) {
                return failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationReject(modifyId, STAGE_CSD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_REJECT, comment,
                    "CSD Inputter rejected Modification", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_611 (modification reject by CSD_Inputter)", e);
            return internalError();
        }
    }

    // cim_612: Modification approve by CSD_Authorizer
    public ResponseEntity<?> cim_612(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(modifyId)) {
                return failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationApprove(modifyId, STAGE_CSD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_APPROVE, comment,
                    "CSD Authorizer approved Modification", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_612 (modification approve by CSD_Authorizer)", e);
            return internalError();
        }
    }

    // cim_613: Modification reject by CSD_Authorizer
    public ResponseEntity<?> cim_613(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(modifyId)) {
                return failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationReject(modifyId, STAGE_CSD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_REJECT, comment,
                    "CSD Authorizer rejected Modification", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_613 (modification reject by CSD_Authorizer)", e);
            return internalError();
        }
    }

    private void updateMortgageItem(JsonNode mortgage, String modifyId, String envId) {
        String mortgageModId = mortgage.path("mortgageModId").asText();
        String mortgageId = mortgage.path("mortgageId").asText();
        String mortgageType = mortgage.path("mortgageType").asText();
        String mortgageRef = mortgage.path("mortgageRef").asText();
        String qty = mortgage.path("qty").asText();
        String original = mortgage.path("original").asText();
        String trueCopy = mortgage.path("trueCopy").asText();
        String copySign = mortgage.path("copySign").asText();
        String copy = mortgage.path("copy").asText();
        String status = mortgage.path("status").asText();

        modificationService.mortgageModificationEdit(mortgageModId, modifyId, envId,
                mortgageId, mortgageType, mortgageRef, qty, original, trueCopy, copySign, copy, status);
    }

    private void updateCollateralItem(JsonNode collateral, String modifyId, String envId) {
        String collateralModId = collateral.path("collateralModId").asText();
        String collateralId = collateral.path("collateralId").asText();
        String collateralNo = collateral.path("collateralNo").asText();
        String collateralType = collateral.path("collateralType").asText();
        String original = collateral.path("original").asText();
        String qty = collateral.path("qty").asText();
        String amountValuation = collateral.path("amountValuation").asText();
        String amountValuationKhr = collateral.path("amountValuationKhr").asText();
        String issuedDate = collateral.path("issuedDate").asText();
        String collateralStatus = collateral.has("collateralStatus")
                ? collateral.path("collateralStatus").asText()
                : collateral.path("collStatus").asText();
        String t24CollateralId = collateral.path("t24CollateralId").asText();
        String status = collateral.path("status").asText();

        modificationService.collateralModificationEdit(collateralModId, modifyId, envId,
                collateralId, collateralNo, collateralType, original, qty, amountValuation, amountValuationKhr,
                issuedDate,
                collateralStatus, t24CollateralId, status);
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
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
