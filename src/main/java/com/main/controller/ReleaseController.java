package com.main.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import com.main.model.Envelope;
import com.main.model.TemplateResponse;
import com.main.service.BorrowService;
import com.main.service.EnvelopeService;
import com.main.service.ModificationService;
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
    private final BorrowService borrowService;
    private final ModificationService modificationService;

    public ReleaseController(Utilities utilities, ReleaseService releaseService, EnvelopeService envelopeService,
            BorrowService borrowService, ModificationService modificationService) {
        this.utilities = utilities;
        this.releaseService = releaseService;
        this.envelopeService = envelopeService;
        this.borrowService = borrowService;
        this.modificationService = modificationService;
    }

    // cim_501: Release Create
    public ResponseEntity<?> cim_501(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String reason = data.path("reason").asString();
            String releaseDate = data.path("releaseDate").asString();
            String customerCif = data.path("customerCif").asString();
            String releaseType = data.path("releaseType").asString();

            // validateion
            if (utilities.isBlank(reason) || utilities.isBlank(releaseDate) || utilities.isBlank(customerCif)
                    || utilities.isBlank(releaseType)) {
                return utilities.failure("Reason, Release Date, Customer CIF and Release Type is required");
            }

            String envValidate = "";
            String envItemValidate = "";
            JsonNode envelopes = data.path("envelopes");
            if (envelopes != null && envelopes.isArray()) {
                for (JsonNode envelope : envelopes) {
                    String subMessage = "";

                    String envId = envelope.path("envId").asString();
                    String procedureResult = borrowService.borrowEnvValidate(envId, "");
                    JsonNode procedureNode = objectMapper.readTree(procedureResult);
                    String pResult = procedureNode.path("p_result").asString();

                    if (utilities.isSuccess(pResult)) {
                        JsonNode mortgages = envelope.path("mortgages");
                        JsonNode collaterals = envelope.path("collaterals");

                        if (mortgages != null && mortgages.isArray()) {
                            for (JsonNode mortgage : mortgages) {
                                String mortgageId = mortgage.path("mortgageId").asString();
                                String mortgageValidate = modificationService.modEnvItemValidate("1", mortgageId);
                                JsonNode mortgageValidateNode = objectMapper.readTree(mortgageValidate);
                                String mortgageValidateResult = mortgageValidateNode.path("p_result").asString();
                                if (!utilities.isSuccess(mortgageValidateResult)) {
                                    if (subMessage == null || subMessage.isEmpty()) {
                                        subMessage = mortgageValidateResult;
                                    } else {
                                        subMessage += ", " + mortgageValidateResult;
                                    }
                                }
                            }
                        }
                        if (collaterals != null && collaterals.isArray()) {
                            for (JsonNode collateral : collaterals) {
                                String collateralId = collateral.path("collateralId").asString();
                                String collateralValidate = modificationService.modEnvItemValidate("2", collateralId);
                                JsonNode collateralValidateNode = objectMapper.readTree(collateralValidate);
                                String collateralValidateResult = collateralValidateNode.path("p_result").asString();
                                if (!utilities.isSuccess(collateralValidateResult)) {
                                    if (subMessage == null || subMessage.isEmpty()) {
                                        subMessage = collateralValidateResult;
                                    } else {
                                        subMessage += ", " + collateralValidateResult;
                                    }
                                }
                            }
                        } else {
                            return utilities.failure("Colleral item not allow null or empty");
                        }

                        if (subMessage == null || subMessage.isEmpty()) {
                            if (envItemValidate == null || envItemValidate.isEmpty()) {
                                envItemValidate = subMessage;
                            } else {
                                envItemValidate += "; " + subMessage;
                            }
                        }
                    } else {
                        if (utilities.isBlank(envValidate)) {
                            envValidate = pResult;
                        } else {
                            envValidate += ", " + pResult;
                        }
                    }
                }
            } else {
                return utilities.failure("Envelope have at least one item for release.");
            }
            // if validation is failed, return failure
            if (!utilities.isBlank(envValidate)) {
                return utilities.failure(envValidate + " are processing in other modules");
            } else if (!utilities.isBlank(envItemValidate)) {
                return utilities.failure(envItemValidate + " are already borrowed or released");
            }

            // init release item to DB
            String procedureResult = releaseService.releaseCreate(branchId, unitCode, reason, releaseDate, customerCif,
                    releaseType);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            String outId = procedureNode.path("out_id").asString();
            if (!utilities.isSuccess(pResult) || utilities.isBlank(outId)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(outId, userId, userName, ACTION_CREATE, "", "Release Created", branchId,
                    unitCode);

            // release item
            if (envelopes != null) {
                for (JsonNode envelope : envelopes) {
                    String envId = envelope.path("envId").asString();

                    JsonNode mortgages = envelope.path("mortgages");
                    JsonNode collaterals = envelope.path("collaterals");

                    // mortgage
                    if (mortgages != null) {
                        for (JsonNode mortgage : mortgages) {
                            String mortgageId = mortgage.path("mortgageId").asString();
                            String mortgageQty = mortgage.path("qty").asString("");
                            releaseService.releaseItem(outId, envId, "1", mortgageId, mortgageQty);
                        }
                    }

                    // collateral
                    if (collaterals != null) {
                        for (JsonNode collateral : collaterals) {
                            String collateralId = collateral.path("collateralId").asString();
                            String collateralQty = collateral.path("qty").asString("");
                            releaseService.releaseItem(outId, envId, "2", collateralId, collateralQty);
                        }
                    }
                }
            }

            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_501 (create release)", e);
            return utilities.internalError();
        }
    }

    // cim_502: Release Detail View
    public ResponseEntity<?> cim_502(JsonNode data) {
        try {
            String releaseId = data.path("releaseId").asString();
            if (utilities.isBlank(releaseId)) {
                return utilities.failure("Release ID is required");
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

            return utilities.ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_502 (release detail view)", e);
            return utilities.internalError();
        }
    }

    // cim_503: Release Edit
    public ResponseEntity<?> cim_503(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asString();
            if (utilities.isBlank(releaseId)) {
                return utilities.failure("Release ID is required");
            }
            String reason = data.path("reason").asString();
            String releaseDate = data.path("releaseDate").asString();
            String customerCif = data.path("customerCif").asString();
            String releaseType = data.path("releaseType").asString();

            // validateion
            if (utilities.isBlank(reason) || utilities.isBlank(releaseDate) || utilities.isBlank(customerCif)
                    || utilities.isBlank(releaseType)) {
                return utilities.failure("Reason, Release Date, Customer CIF and Release Type is required");
            }

            String envValidate = "";
            String envItemValidate = "";
            JsonNode envelopes = data.path("envelopes");
            if (envelopes != null && envelopes.isArray()) {
                for (JsonNode envelope : envelopes) {
                    String subMessage = "";

                    String envId = envelope.path("envId").asString();
                    String procedureResult = borrowService.borrowEnvValidate(envId, releaseId);
                    JsonNode procedureNode = objectMapper.readTree(procedureResult);
                    String pResult = procedureNode.path("p_result").asString();

                    if (utilities.isSuccess(pResult)) {
                        JsonNode mortgages = envelope.path("mortgages");
                        JsonNode collaterals = envelope.path("collaterals");

                        if (mortgages != null && mortgages.isArray()) {
                            for (JsonNode mortgage : mortgages) {
                                String mortgageId = mortgage.path("mortgageId").asString();
                                String mortgageValidate = modificationService.modEnvItemValidate("1", mortgageId);
                                JsonNode mortgageValidateNode = objectMapper.readTree(mortgageValidate);
                                String mortgageValidateResult = mortgageValidateNode.path("p_result").asString();
                                if (!utilities.isSuccess(mortgageValidateResult)) {
                                    if (subMessage == null || subMessage.isEmpty()) {
                                        subMessage = mortgageValidateResult;
                                    } else {
                                        subMessage += ", " + mortgageValidateResult;
                                    }
                                }
                            }
                        }
                        if (collaterals != null && collaterals.isArray()) {
                            for (JsonNode collateral : collaterals) {
                                String collateralId = collateral.path("collateralId").asString();
                                String collateralValidate = modificationService.modEnvItemValidate("2", collateralId);
                                JsonNode collateralValidateNode = objectMapper.readTree(collateralValidate);
                                String collateralValidateResult = collateralValidateNode.path("p_result").asString();
                                if (!utilities.isSuccess(collateralValidateResult)) {
                                    if (subMessage == null || subMessage.isEmpty()) {
                                        subMessage = collateralValidateResult;
                                    } else {
                                        subMessage += ", " + collateralValidateResult;
                                    }
                                }
                            }
                        } else {
                            return utilities.failure("Collateral item not allow null or empty");
                        }

                        if (subMessage == null || subMessage.isEmpty()) {
                            if (envItemValidate == null || envItemValidate.isEmpty()) {
                                envItemValidate = subMessage;
                            } else {
                                envItemValidate += "; " + subMessage;
                            }
                        }
                    } else {
                        if (utilities.isBlank(envValidate)) {
                            envValidate = pResult;
                        } else {
                            envValidate += ", " + pResult;
                        }
                    }
                }
            } else {
                return utilities.failure("Envelope have at least one item for release.");
            }
            // if validation is failed, return failure
            if (!utilities.isBlank(envValidate)) {
                return utilities.failure(envValidate + " are processing in other modules");
            } else if (!utilities.isBlank(envItemValidate)) {
                return utilities.failure(envItemValidate + " are already borrowed or released");
            }

            // edit release to DB
            String procedureResult = releaseService.releaseEdit(releaseId, branchId, unitCode, reason, releaseDate,
                    customerCif, releaseType);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_EDIT, "", "Release Edited", branchId,
                    unitCode);

            // release item
            if (envelopes != null) {
                for (JsonNode envelope : envelopes) {
                    String envId = envelope.path("envId").asString();

                    JsonNode mortgages = envelope.path("mortgages");
                    JsonNode collaterals = envelope.path("collaterals");

                    // mortgage
                    if (mortgages != null) {
                        for (JsonNode mortgage : mortgages) {
                            String releaseItemId = mortgage.path("releaseItemId").asString();
                            String mortgageId = mortgage.path("mortgageId").asString();
                            String qty = mortgage.path("qty").asString("");
                            String status = mortgage.path("status").asString();
                            releaseService.releaseItemEdit(releaseItemId, releaseId, envId, "1", mortgageId,
                                    qty, status);
                        }
                    }
                    // collateral
                    if (collaterals != null) {
                        for (JsonNode collateral : collaterals) {
                            String releaseItemId = collateral.path("releaseItemId").asString();
                            String collateralId = collateral.path("collateralId").asString();
                            String qty = collateral.path("qty").asString("");
                            String status = collateral.path("status").asString();
                            releaseService.releaseItemEdit(releaseItemId, releaseId, envId, "2", collateralId,
                                    qty, status);
                        }
                    }
                }
            }
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_503 (release edit)", e);
            return utilities.internalError();
        }
    }

    // cim_504: Release approve by ICD_Authorizer
    public ResponseEntity<?> cim_504(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(releaseId)) {
                return utilities.failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseApprove(releaseId, STAGE_ICD);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_APPROVE, comment,
                    "Loan Authorizer approved Release", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_504 (release approve by ICD_Authorizer)", e);
            return utilities.internalError();
        }
    }

    // cim_505: Release reject by ICD_Authorizer
    public ResponseEntity<?> cim_505(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(releaseId)) {
                return utilities.failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseReject(releaseId, STAGE_ICD);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_REJECT, comment,
                    "Loan Authorizer rejected Release", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_505 (release reject by ICD_Authorizer)", e);
            return utilities.internalError();
        }
    }

    // cim_506: Release approve by CMD_Inputter
    public ResponseEntity<?> cim_506(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(releaseId)) {
                return utilities.failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseApprove(releaseId, STAGE_CMD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_APPROVE, comment,
                    "CMD Inputter checked Release", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_506 (release checked by CMD_Inputter)", e);
            return utilities.internalError();
        }
    }

    // cim_507: Release reject by CMD_Inputter
    public ResponseEntity<?> cim_507(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(releaseId)) {
                return utilities.failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseReject(releaseId, STAGE_CMD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_REJECT, comment,
                    "CMD Inputter rejected Release", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_507 (release reject by CMD_Inputter)", e);
            return utilities.internalError();
        }
    }

    // cim_508: Release approve by CMD_Authorizer
    public ResponseEntity<?> cim_508(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(releaseId)) {
                return utilities.failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseApprove(releaseId, STAGE_CMD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_APPROVE, comment,
                    "CMD Authorizer approved Release", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_508 (release approve by CMD_Authorizer)", e);
            return utilities.internalError();
        }
    }

    // cim_509: Release reject by CMD_Authorizer
    public ResponseEntity<?> cim_509(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(releaseId)) {
                return utilities.failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseReject(releaseId, STAGE_CMD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_REJECT, comment,
                    "CMD Authorizer rejected Release", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_509 (release reject by CMD_Authorizer)", e);
            return utilities.internalError();
        }
    }

    // cim_510: Release approve by CSD_Inputter
    public ResponseEntity<?> cim_510(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(releaseId)) {
                return utilities.failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseApprove(releaseId, STAGE_CSD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_APPROVE, comment,
                    "CSD Inputter checked Release", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_510 (release checked by CSD_Inputter)", e);
            return utilities.internalError();
        }
    }

    // cim_511: Release reject by CSD_Inputter
    public ResponseEntity<?> cim_511(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(releaseId)) {
                return utilities.failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseReject(releaseId, STAGE_CSD_INPUTTER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_REJECT, comment,
                    "CSD Inputter rejected Release", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_511 (release reject by CSD_Inputter)", e);
            return utilities.internalError();
        }
    }

    // cim_512: Release approve by CSD_Authorizer
    public ResponseEntity<?> cim_512(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(releaseId)) {
                return utilities.failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseApprove(releaseId, STAGE_CSD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_APPROVE, comment,
                    "CSD Authorizer approved Release", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_512 (release approve by CSD_Authorizer)", e);
            return utilities.internalError();
        }
    }

    // cim_513: Release reject by CSD_Authorizer
    public ResponseEntity<?> cim_513(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String releaseId = data.path("releaseId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(releaseId)) {
                return utilities.failure("Release ID is required");
            }
            String procedureResult = releaseService.releaseReject(releaseId, STAGE_CSD_AUTHORIZER);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // create user log
            releaseService.releaseUserLog(releaseId, userId, userName, ACTION_REJECT, comment,
                    "CSD Authorizer rejected Release", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_513 (release reject by CSD_Authorizer)", e);
            return utilities.internalError();
        }
    }
}
