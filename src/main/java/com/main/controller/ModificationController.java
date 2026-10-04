package com.main.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
            String envNo = data.path("envNo").asString();
            if (utilities.isBlank(envNo)) {
                return utilities.failure("envNo is required");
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
                return utilities.ok(response);
            } else {
                return utilities.success();
            }
        } catch (Exception e) {
            log.error("Error processing cim_600 (get modification envelope by envNo)", e);
            return utilities.internalError();
        }
    }

    // cim_601: Modification Create
    public ResponseEntity<?> cim_601(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String envId = data.path("envId").asString();
            String receiptSheet = data.path("receiptSheet").asString();
            String boxId = data.path("boxId").asString();
            String customerCif = data.path("customerCif").asString();
            String customerName = data.path("customerName").asString();
            String receiveDate = data.path("receiveDate").asString();
            String registerDate = data.path("registerDate").asString();
            String address = data.path("address").asString();
            String modifyBy = data.path("modifyBy").asString();
            String modifyDepartment = data.path("modifyDepartment").asString();
            String reason = data.path("reason").asString();

            // envelope validation
            if (utilities.isBlank(envId)) {
                return utilities.failure("envId is required");
            }
            String envValidate = modificationService.modEnvValidate(envId);
            JsonNode envValidateNode = objectMapper.readTree(envValidate);
            String envValidateResult = envValidateNode.path("p_result").asString();
            if (!utilities.isSuccess(envValidateResult)) {
                return utilities.failure(envValidateResult);
            }

            // envelope item validation
            JsonNode mortgages = data.path("mortgages");
            String mortgageIdJoined = StreamSupport.stream(mortgages.spliterator(), false)
                    .map(n -> n.path("mortgageId"))
                    .filter(n -> !n.isMissingNode() && !n.isNull())
                    .map(n -> n.asString())
                    .filter(s -> !s.isBlank())
                    .collect(Collectors.joining(", "));

            if (mortgageIdJoined != null && !mortgageIdJoined.isEmpty()) {
                String result = modificationService.modItemRemoveable(mortgageIdJoined, "1", envId);
                JsonNode validateNode = objectMapper.readTree(result);
                String validateResult = validateNode.path("p_result").asString();
                if (!utilities.isSuccess(validateResult)) {
                    return utilities.failure(validateResult);
                }
            }
            JsonNode collaterals = data.path("collaterals");
            String collateralIdJoined = StreamSupport.stream(collaterals.spliterator(), false)
                    .map(n -> n.path("collateralId"))
                    .filter(n -> !n.isMissingNode() && !n.isNull())
                    .map(n -> n.asString())
                    .filter(s -> !s.isBlank())
                    .collect(Collectors.joining(", "));

            if (collateralIdJoined != null && !collateralIdJoined.isEmpty()) {
                String result = modificationService.modItemRemoveable(collateralIdJoined, "2", envId);
                JsonNode validateNode = objectMapper.readTree(result);
                String validateResult = validateNode.path("p_result").asString();
                if (!utilities.isSuccess(validateResult)) {
                    return utilities.failure(validateResult);
                }
            }

            String validateResult = "";
            // mortgage
            if (mortgages != null && mortgages.isArray()) {
                for (JsonNode mortgage : mortgages) {
                    String mortgageId = mortgage.path("mortgageId").asString();
                    String mortgageValidate = modificationService.modEnvItemValidate("1", mortgageId);
                    JsonNode mortgageValidateNode = objectMapper.readTree(mortgageValidate);
                    String mortgageValidateResult = mortgageValidateNode.path("p_result").asString();
                    if (!utilities.isSuccess(mortgageValidateResult)) {
                        if (validateResult == null || validateResult.isEmpty()) {
                            validateResult = mortgageValidateResult;
                        } else {
                            validateResult += ", " + mortgageValidateResult;
                        }
                    }
                }
            } else {
                return utilities.failure("Mortgage item not allow null or empty");
            }

            // collateral
            if (collaterals != null && collaterals.isArray()) {
                for (JsonNode collateral : collaterals) {
                    String collateralId = collateral.path("collateralId").asString();
                    String collateralValidate = modificationService.modEnvItemValidate("2", collateralId);
                    JsonNode collateralValidateNode = objectMapper.readTree(collateralValidate);
                    String collateralValidateResult = collateralValidateNode.path("p_result").asString();
                    if (!utilities.isSuccess(collateralValidateResult)) {
                        if (validateResult == null || validateResult.isEmpty()) {
                            validateResult = collateralValidateResult;
                        } else {
                            validateResult += ", " + collateralValidateResult;
                        }
                    }
                }
                if (validateResult != null && !validateResult.isEmpty()) {
                    return utilities.failure(validateResult + " are processing in other modules, unable to modify");
                }
            } else {
                return utilities.failure("Collateral item not allow null or empty");
            }

            // init modification
            String procedureResult = modificationService.modificationCreate(branchId, unitCode, envId, receiptSheet,
                    boxId, customerCif,
                    customerName, receiveDate, registerDate, address, modifyBy, modifyDepartment, reason);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            String outId = procedureNode.path("out_id").asString();
            if (!utilities.isSuccess(pResult) || utilities.isBlank(outId)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(outId, userId, userName, ACTION_CREATE, "", "Modification Created",
                    branchId, unitCode);

            // Mortgages list
            if (mortgages != null && mortgages.isArray()) {
                for (JsonNode mortgage : mortgages) {
                    String mortgageId = mortgage.path("mortgageId").asString();
                    String mortgageType = mortgage.path("mortgageType").asString();
                    String mortgageRef = mortgage.path("mortgageRef").asString();
                    String qty = mortgage.path("qty").asString();
                    String original = mortgage.path("original").asString();
                    String trueCopy = mortgage.path("trueCopy").asString();
                    String copySign = mortgage.path("copySign").asString();
                    String copy = mortgage.path("copy").asString();

                    modificationService.mortgageModificationCreate(outId, envId, mortgageId,
                            mortgageType, mortgageRef, qty, original, trueCopy, copySign, copy);
                }
            }
            // Collaterals list
            if (collaterals != null && collaterals.isArray()) {
                for (JsonNode collateral : collaterals) {
                    String collateralId = collateral.path("collateralId").asString();
                    String collateralNo = collateral.path("collateralNo").asString();
                    String collateralType = collateral.path("collateralType").asString();
                    String original = collateral.path("original").asString();
                    String qty = collateral.path("qty").asString();
                    String amountValuation = collateral.path("amountValuation").asString();
                    String amountValuationKhr = collateral.path("amountValuationKhr").asString();
                    String issuedDate = collateral.path("issuedDate").asString();
                    String collStatus = collateral.path("collStatus").asString();
                    String t24CollateralId = collateral.path("t24CollateralId").asString();

                    modificationService.collateralModificationCreate(outId, envId, collateralId,
                            collateralNo, collateralType, original, qty, amountValuation, amountValuationKhr,
                            issuedDate, collStatus, t24CollateralId);
                }
            }

            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_601 (create modification)", e);
            return utilities.internalError();
        }
    }

    // cim_602: Modification Edit / Update
    public ResponseEntity<?> cim_602(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asString();
            if (utilities.isBlank(modifyId)) {
                return utilities.failure("Modify ID is required");
            }

            String envId = data.path("envId").asString();
            String receiptSheet = data.path("receiptSheet").asString();
            String boxId = data.path("boxId").asString();
            String customerCif = data.path("customerCif").asString();
            String customerName = data.path("customerName").asString();
            String receiveDate = data.path("receiveDate").asString();
            String registerDate = data.path("registerDate").asString();
            String address = data.path("address").asString();
            String modifyBy = data.path("modifyBy").asString();
            String modifyDepartment = data.path("modifyDepartment").asString();
            String reason = data.path("reason").asString();

            // envelope validation
            if (utilities.isBlank(envId)) {
                return utilities.failure("envId is required");
            }
            String envValidate = modificationService.modEnvValidate(envId);
            JsonNode envValidateNode = objectMapper.readTree(envValidate);
            String envValidateResult = envValidateNode.path("p_result").asString();
            if (!utilities.isSuccess(envValidateResult)) {
                return utilities.failure(envValidateResult);
            }
            // envelope item validation
            JsonNode mortgages = data.path("mortgages");
            String mortgageIdJoined = StreamSupport.stream(mortgages.spliterator(), false)
                    .map(n -> n.path("mortgageId"))
                    .filter(n -> !n.isMissingNode() && !n.isNull())
                    .map(n -> n.asString())
                    .filter(s -> !s.isBlank())
                    .collect(Collectors.joining(", "));

            if (mortgageIdJoined != null && !mortgageIdJoined.isEmpty()) {
                String result = modificationService.modItemRemoveable(mortgageIdJoined, "1", envId);
                JsonNode validateNode = objectMapper.readTree(result);
                String validateResult = validateNode.path("p_result").asString();
                if (!utilities.isSuccess(validateResult)) {
                    return utilities.failure(validateResult);
                }
            }
            JsonNode collaterals = data.path("collaterals");
            String collateralIdJoined = StreamSupport.stream(collaterals.spliterator(), false)
                    .map(n -> n.path("collateralId"))
                    .filter(n -> !n.isMissingNode() && !n.isNull())
                    .map(n -> n.asString())
                    .filter(s -> !s.isBlank())
                    .collect(Collectors.joining(", "));

            if (collateralIdJoined != null && !collateralIdJoined.isEmpty()) {
                String result = modificationService.modItemRemoveable(collateralIdJoined, "2", envId);
                JsonNode validateNode = objectMapper.readTree(result);
                String validateResult = validateNode.path("p_result").asString();
                if (!utilities.isSuccess(validateResult)) {
                    return utilities.failure(validateResult);
                }
            }

            String validateResult = "";
            // mortgage
            if (mortgages != null && mortgages.isArray()) {
                for (JsonNode mortgage : mortgages) {
                    String mortgageId = mortgage.path("mortgageId").asString();
                    String mortgageValidate = modificationService.modEnvItemValidate("1", mortgageId);
                    JsonNode mortgageValidateNode = objectMapper.readTree(mortgageValidate);
                    String mortgageValidateResult = mortgageValidateNode.path("p_result").asString();
                    if (!utilities.isSuccess(mortgageValidateResult)) {
                        if (validateResult == null || validateResult.isEmpty()) {
                            validateResult = mortgageValidateResult;
                        } else {
                            validateResult += ", " + mortgageValidateResult;
                        }
                    }
                }
            } else {
                return utilities.failure("Mortgage item not allow null or empty");
            }
            // collateral
            if (collaterals != null && collaterals.isArray()) {
                for (JsonNode collateral : collaterals) {
                    String collateralId = collateral.path("collateralId").asString();
                    String collateralValidate = modificationService.modEnvItemValidate("2", collateralId);
                    JsonNode collateralValidateNode = objectMapper.readTree(collateralValidate);
                    String collateralValidateResult = collateralValidateNode.path("p_result").asString();
                    if (!utilities.isSuccess(collateralValidateResult)) {
                        if (validateResult == null || validateResult.isEmpty()) {
                            validateResult = collateralValidateResult;
                        } else {
                            validateResult += ", " + collateralValidateResult;
                        }
                    }
                }
                if (validateResult != null && !validateResult.isEmpty()) {
                    return utilities.failure(validateResult + " are processing in other scope, unable to modify");
                }
            } else {
                return utilities.failure("Collateral item not allow null or empty");
            }

            String procedureResult = modificationService.modificationEdit(modifyId, envId, receiptSheet, boxId,
                    customerCif, customerName, receiveDate, registerDate, address, modifyBy, modifyDepartment, reason);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);

            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_EDIT, "", "Modification Edited",
                    branchId, unitCode);

            // Mortgages list (top-level)
            if (mortgages != null && mortgages.isArray()) {
                for (JsonNode mortgage : mortgages) {
                    updateMortgageItem(mortgage, modifyId, envId);
                }
            }
            // Collaterals list (top-level)
            if (collaterals != null && collaterals.isArray()) {
                for (JsonNode collateral : collaterals) {
                    updateCollateralItem(collateral, modifyId, envId);
                }
            }

            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_602 (update modification)", e);
            return utilities.internalError();
        }
    }

    // cim_603: Modification detail
    public ResponseEntity<?> cim_603(JsonNode data) {
        try {
            String modifyId = data.path("modifyId").asString();
            if (utilities.isBlank(modifyId)) {
                return utilities.failure("Modify ID is required");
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

                return utilities.ok(response);
            } else {
                return utilities.success();
            }
        } catch (Exception e) {

            log.error("Error processing cim_603 (modification detail)", e);
            return utilities.internalError();
        }
    }

    // cim_604: Modification approve by ICD_Authorizer
    public ResponseEntity<?> cim_604(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(modifyId)) {
                return utilities.failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationApprove(modifyId, STAGE_ICD, "", "");
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_APPROVE, comment,
                    "Loan Authorizer approved Modification", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_604 (modification approve by ICD_Authorizer)", e);
            return utilities.internalError();
        }
    }

    // cim_605: Modification reject by ICD_Authorizer
    public ResponseEntity<?> cim_605(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(modifyId)) {
                return utilities.failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationReject(modifyId, STAGE_ICD);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_REJECT, comment,
                    "Loan Authorizer rejected Modification", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_605 (modification reject by ICD_Authorizer)", e);
            return utilities.internalError();
        }
    }

    // cim_606: Modification checked by CMD_Inputter
    public ResponseEntity<?> cim_606(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(modifyId)) {
                return utilities.failure("Modify ID is required");
            }

            // validation
            JsonNode collaterals = data.path("collaterals");
            boolean hasDuplicates = StreamSupport.stream(collaterals.spliterator(), false)
                    .map(node -> node.path("t24CollateralId").asString())
                    .distinct()
                    .count() != collaterals.size();
            if (hasDuplicates) {
                return utilities.failure("T24 Collateral ID has duplicates");
            }

            if (collaterals.isArray() && !collaterals.isEmpty()) {
                for (JsonNode collateral : collaterals) {
                    String collateralId = collateral.path("collateralModId").asString();
                    String collateralNo = collateral.path("t24CollateralId").asString();

                    if (utilities.isBlank(collateralNo)) {
                        return utilities.failure("T24 Collateral ID is required");
                    } else {

                        String procedureResult = modificationService.collateralModificationValidation(modifyId,
                                collateralId, collateralNo);
                        JsonNode procedureNode = objectMapper.readTree(procedureResult);
                        String pResult = procedureNode.path("p_result").asString();
                        System.out.println(modifyId + "," + collateralNo + pResult);
                        if (!utilities.isSuccess(pResult)) {
                            return utilities.failure(pResult);
                        }
                    }
                }
            } else {
                return utilities.failure("Collateral Item not allow null or empty");
            }

            // update modification to db
            String procedureResult = modificationService.modificationApprove(modifyId, STAGE_CMD_INPUTTER, "", "");
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }

            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_APPROVE, comment,
                    "CMD Inputter checked Modification", branchId, unitCode);

            // collaterals
            if (collaterals != null && collaterals.isArray()) {
                for (JsonNode collateral : collaterals) {
                    String collateralId = collateral.path("collateralModId").asString();
                    String collateralNo = collateral.path("t24CollateralId").asString();

                    String collateralValidate = modificationService.collateralModificationUpdateNo(modifyId,
                            collateralId, collateralNo);
                    JsonNode collateralValidateNode = objectMapper.readTree(collateralValidate);
                    String collateralValidateResult = collateralValidateNode.path("p_result").asString();
                    if (!utilities.isSuccess(collateralValidateResult)) {
                        return utilities.failure("The process failed to execute: " + collateralValidateResult);
                    }
                }
            }

            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_606 (modification checked by CMD_Inputter)", e);
            return utilities.internalError();
        }
    }

    // cim_607: Modification reject by CMD_Inputter
    public ResponseEntity<?> cim_607(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(modifyId)) {
                return utilities.failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationReject(modifyId, STAGE_CMD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_REJECT, comment,
                    "CMD Inputter rejected Modification", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_607 (modification reject by CMD_Inputter)", e);
            return utilities.internalError();
        }
    }

    // cim_608: Modification approve by CMD_Authorizer
    public ResponseEntity<?> cim_608(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(modifyId)) {
                return utilities.failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationApprove(modifyId, STAGE_CMD_AUTHORIZER, "", "");
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_APPROVE, comment,
                    "CMD Authorizer approved Modification", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_608 (modification approve by CMD_Authorizer)", e);
            return utilities.internalError();
        }
    }

    // cim_609: Modification reject by CMD_Authorizer
    public ResponseEntity<?> cim_609(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(modifyId)) {
                return utilities.failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationReject(modifyId, STAGE_CMD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_REJECT, comment,
                    "CMD Authorizer rejected Modification", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_609 (modification reject by CMD_Authorizer)", e);
            return utilities.internalError();
        }
    }

    // cim_610: Modification approve by CSD_Inputter
    public ResponseEntity<?> cim_610(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asString();
            String comment = data.path("comment").asString();
            String boxId = data.path("boxId").asString();
            String receiptSheet = data.path("receiptSheet").asString();

            if (utilities.isBlank(modifyId)) {
                return utilities.failure("Modify ID is required");
            }

            if (utilities.isBlank(boxId) || utilities.isBlank(receiptSheet)) {
                return utilities.failure("Box ID and Receipt Sheet is required");
            }

            String procedureResult = modificationService.modificationApprove(modifyId, STAGE_CSD_INPUTTER, boxId,
                    receiptSheet);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_APPROVE, comment,
                    "CSD Inputter checked Modification", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_610 (modification checked by CSD_Inputter)", e);
            return utilities.internalError();
        }
    }

    // cim_611: Modification reject by CSD_Inputter
    public ResponseEntity<?> cim_611(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(modifyId)) {
                return utilities.failure("Modify ID is required");
            }

            String procedureResult = modificationService.modificationReject(modifyId, STAGE_CSD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_REJECT, comment,
                    "CSD Inputter rejected Modification", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_611 (modification reject by CSD_Inputter)", e);
            return utilities.internalError();
        }
    }

    // cim_612: Modification approve by CSD_Authorizer
    public ResponseEntity<?> cim_612(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(modifyId)) {
                return utilities.failure("Modify ID is required");
            }

            String procedureResult = modificationService.modificationApprove(modifyId, STAGE_CSD_AUTHORIZER, "", "");
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_APPROVE, comment,
                    "CSD Authorizer approved Modification", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_612 (modification approve by CSD_Authorizer)", e);
            return utilities.internalError();
        }
    }

    // cim_613: Modification reject by CSD_Authorizer
    public ResponseEntity<?> cim_613(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String modifyId = data.path("modifyId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(modifyId)) {
                return utilities.failure("Modify ID is required");
            }
            String procedureResult = modificationService.modificationReject(modifyId, STAGE_CSD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            modificationService.modificationUserLog(modifyId, userId, userName, ACTION_REJECT, comment,
                    "CSD Authorizer rejected Modification", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_613 (modification reject by CSD_Authorizer)", e);
            return utilities.internalError();
        }
    }

    private void updateMortgageItem(JsonNode mortgage, String modifyId, String envId) {
        String mortgageModId = mortgage.path("mortgageModId").asString();
        String mortgageId = mortgage.path("mortgageId").asString();
        String mortgageType = mortgage.path("mortgageType").asString();
        String mortgageRef = mortgage.path("mortgageRef").asString();
        String qty = mortgage.path("qty").asString();
        String original = mortgage.path("original").asString();
        String trueCopy = mortgage.path("trueCopy").asString();
        String copySign = mortgage.path("copySign").asString();
        String copy = mortgage.path("copy").asString();
        String status = mortgage.path("status").asString();

        modificationService.mortgageModificationEdit(mortgageModId, modifyId, envId,
                mortgageId, mortgageType, mortgageRef, qty, original, trueCopy, copySign, copy, status);
    }

    private void updateCollateralItem(JsonNode collateral, String modifyId, String envId) {
        String collateralModId = collateral.path("collateralModId").asString();
        String collateralId = collateral.path("collateralId").asString();
        String collateralNo = collateral.path("collateralNo").asString();
        String collateralType = collateral.path("collateralType").asString();
        String original = collateral.path("original").asString();
        String qty = collateral.path("qty").asString();
        String amountValuation = collateral.path("amountValuation").asString();
        String amountValuationKhr = collateral.path("amountValuationKhr").asString();
        String issuedDate = collateral.path("issuedDate").asString();
        String collateralStatus = collateral.has("collateralStatus")
                ? collateral.path("collateralStatus").asString()
                : collateral.path("collStatus").asString();
        String t24CollateralId = collateral.path("t24CollateralId").asString();
        String status = collateral.path("status").asString();

        modificationService.collateralModificationEdit(collateralModId, modifyId, envId,
                collateralId, collateralNo, collateralType, original, qty, amountValuation, amountValuationKhr,
                issuedDate,
                collateralStatus, t24CollateralId, status);
    }
}
