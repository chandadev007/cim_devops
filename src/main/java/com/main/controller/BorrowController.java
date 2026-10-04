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
import com.main.utils.Utilities;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class BorrowController {

    private static final Logger log = LoggerFactory.getLogger(BorrowController.class);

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
    private static final String ACTION_RETURN = "RETURN";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Utilities utilities;
    private final BorrowService borrowService;
    private final EnvelopeService envelopeService;
    private final ModificationService modificationService;

    public BorrowController(Utilities utilities, BorrowService borrowService, EnvelopeService envelopeService,
            ModificationService modificationService) {
        this.utilities = utilities;
        this.borrowService = borrowService;
        this.envelopeService = envelopeService;
        this.modificationService = modificationService;
    }

    // cim_401: Borrow Create
    public ResponseEntity<?> cim_401(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String unit = data.has("unit") && !data.path("unit").asString().isEmpty() ? data.path("unit").asString()
                    : unitCode;
            String department = data.path("department").asString();
            String borrowType = data.path("borrowType").asString();
            String borrowName = data.path("borrowerName").asString();
            String borrowerCif = data.path("borrowerCif").asString();
            String purpose = data.path("purpose").asString();
            String exReturnDate = data.path("exReturnDate").asString();

            department = (department == null || department.isEmpty()) ? unitCode : department;
            borrowName = (borrowName == null || borrowName.isEmpty()) ? userName : borrowName;
            borrowerCif = (borrowerCif == null || borrowerCif.isEmpty()) ? userId : borrowerCif;
            // validation
            if (utilities.isBlank(borrowName) || utilities.isBlank(borrowerCif) || utilities.isBlank(purpose)
                    || utilities.isBlank(exReturnDate) || utilities.isBlank(department)) {
                return utilities
                        .failure("Borrow Name, Borrower CIF, Department, Purpose and Ex Return Date is required");
            }

            // validateion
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
                return utilities.failure("Envelope have at least one item for borrow.");
            }

            // if validation is failed, return failure
            if (!utilities.isBlank(envValidate)) {
                return utilities.failure(envValidate + " are processing in other modules");
            } else if (!utilities.isBlank(envItemValidate)) {
                return utilities.failure(envItemValidate + " are already borrowed or released");
            }

            // init borrow to db
            String procedureResult = borrowService.borrowCreate(branchId, unit, department, borrowType, borrowName,
                    borrowerCif, purpose, exReturnDate);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            String outId = procedureNode.path("out_id").asString();
            if (!utilities.isSuccess(pResult) || utilities.isBlank(outId)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }

            // create user log
            borrowService.borrowUserLog(outId, userId, userName, ACTION_CREATE, "", "Borrow Created", branchId,
                    unitCode);

            // envelopes
            if (envelopes != null) {
                for (JsonNode envelope : envelopes) {
                    JsonNode mortgages = envelope.path("mortgages");
                    JsonNode collaterals = envelope.path("collaterals");
                    String envId = envelope.path("envId").asString();

                    if (mortgages != null) {
                        for (JsonNode mortgage : mortgages) {
                            String mortgageId = mortgage.path("mortgageId").asString();
                            String mortgageQty = mortgage.path("qty").asString("");
                            borrowService.borrowItem(outId, envId, "1", mortgageId, mortgageQty);
                        }
                    }

                    if (collaterals != null) {
                        for (JsonNode collateral : collaterals) {
                            String collateralId = collateral.path("collateralId").asString();
                            String collateralQty = collateral.path("qty").asString("");
                            borrowService.borrowItem(outId, envId, "2", collateralId, collateralQty);
                        }
                    }
                }
            }
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_401 (create borrow)", e);
            return utilities.internalError();
        }
    }

    // cim_402: Borrow detail
    public ResponseEntity<?> cim_402(JsonNode data) {
        try {
            String borrowId = data.path("borrowId").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }

            // get borrow by borrowId
            Map<String, Object> borrow = borrowService.getBorrowById(borrowId);
            List<Map<String, Object>> envelopes = borrowService.getEnvelopeByBorrowId(borrowId);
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

                List<Map<String, Object>> collaterals = borrowService.getCollateralDocByBorrowId(borrowId, envId);
                List<Map<String, Object>> mortgages = borrowService.getMortgageDocByBorrowId(borrowId, envId);
                envelope.put("collaterals", collaterals);
                envelope.put("mortgages", mortgages);
            }
            borrow.put("envelopes", envelopes);
            borrow.put("userHistories", borrowService.getUserHistoriesByBorrowId(borrowId));

            // build response
            TemplateResponse<Map<String, Object>> response = new TemplateResponse<>();
            response.setError("0");
            response.setErrorDetail("Process executed successfully");
            response.setData(borrow);

            return utilities.ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_402 (borrow check)", e);
            return utilities.internalError();
        }
    }

    // cim_403: Borrow approve by ICD_Authorizer
    public ResponseEntity<?> cim_403(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }

            String result = borrowService.borrowApprove(borrowId, STAGE_ICD);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_APPROVE, comment,
                    "Loan Authorizer approved Borrow", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_403 (borrow approve)", e);
            return utilities.internalError();
        }
    }

    // cim_404: Borrow reject by ICD_Authorizer
    public ResponseEntity<?> cim_404(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }

            String result = borrowService.borrowReject(borrowId, STAGE_ICD);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_REJECT, comment,
                    "Loan Authorizer rejected Borrow", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_404 (borrow reject)", e);
            return utilities.internalError();
        }
    }

    // cim_405: Borrow approve by CMD_Inputter
    public ResponseEntity<?> cim_405(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }

            String result = borrowService.borrowApprove(borrowId, STAGE_CMD_INPUTTER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_APPROVE, comment,
                    "CMD Inputter checked Borrow", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_405 (borrow approve)", e);
            return utilities.internalError();
        }
    }

    // cim_406: Borrow reject by CMD_Inputter
    public ResponseEntity<?> cim_406(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }

            String result = borrowService.borrowReject(borrowId, STAGE_CMD_INPUTTER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_REJECT, comment,
                    "CMD Inputter rejected Borrow", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_406 (borrow reject)", e);
            return utilities.internalError();
        }
    }

    // cim_407: Borrow approve by CMD_Authorizer
    public ResponseEntity<?> cim_407(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }

            String result = borrowService.borrowApprove(borrowId, STAGE_CMD_AUTHORIZER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_APPROVE, comment,
                    "CMD Authorizer approved Borrow", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_407 (borrow approve)", e);
            return utilities.internalError();
        }
    }

    // cim_408: Borrow reject by CMD_Authorizer
    public ResponseEntity<?> cim_408(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }

            String result = borrowService.borrowReject(borrowId, STAGE_CMD_AUTHORIZER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_REJECT, comment,
                    "CMD Authorizer rejected Borrow", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_408 (borrow reject)", e);
            return utilities.internalError();
        }
    }

    // cim_409: Borrow approve by CSD_Inputter
    public ResponseEntity<?> cim_409(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }

            String result = borrowService.borrowApprove(borrowId, STAGE_CSD_INPUTTER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_APPROVE, comment,
                    "CSD Inputter checked Borrow", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_409 (borrow approve)", e);
            return utilities.internalError();
        }
    }

    // cim_410: Borrow reject by CSD_Inputter
    public ResponseEntity<?> cim_410(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }

            String result = borrowService.borrowReject(borrowId, STAGE_CSD_INPUTTER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_REJECT, comment,
                    "CSD Inputter rejected Borrow", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_410 (borrow reject)", e);
            return utilities.internalError();
        }
    }

    // cim_411: Borrow approve by CSD_Authorizer
    public ResponseEntity<?> cim_411(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }

            String result = borrowService.borrowApprove(borrowId, STAGE_CSD_AUTHORIZER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_APPROVE, comment,
                    "CSD Authorizer approved Borrow", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_411 (borrow approve)", e);
            return utilities.internalError();
        }
    }

    // cim_412: Borrow reject by CSD_Authorizer
    public ResponseEntity<?> cim_412(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asString();
            String comment = data.path("comment").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }

            String result = borrowService.borrowReject(borrowId, STAGE_CSD_AUTHORIZER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_REJECT, comment,
                    "CSD Authorizer rejected Borrow", branchId, unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_412 (borrow reject)", e);
            return utilities.internalError();
        }
    }

    // cim_413: Borrow update
    public ResponseEntity<?> cim_413(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }
            String department = data.path("department").asString();
            String borrowType = data.path("borrowType").asString();
            String borrowName = data.path("borrowerName").asString();
            String borrowerCif = data.path("borrowerCif").asString();
            String purpose = data.path("purpose").asString();
            String exReturnDate = data.path("exReturnDate").asString();

            department = (department == null || department.isEmpty()) ? unitCode : department;
            borrowName = (borrowName == null || borrowName.isEmpty()) ? userName : borrowName;
            borrowerCif = (borrowerCif == null || borrowerCif.isEmpty()) ? userId : borrowerCif;
            // validation
            if (utilities.isBlank(borrowName) || utilities.isBlank(borrowerCif) || utilities.isBlank(purpose)
                    || utilities.isBlank(exReturnDate) || utilities.isBlank(department)) {
                return utilities
                        .failure("Borrow Name, Borrower CIF, Department, Purpose and Ex Return Date is required");
            }

            String envValidate = "";
            String envItemValidate = "";
            JsonNode envelopes = data.path("envelopes");
            if (envelopes != null && envelopes.isArray()) {
                for (JsonNode envelope : envelopes) {
                    String subMessage = "";

                    String envId = envelope.path("envId").asString();
                    String procedureResult = borrowService.borrowEnvValidate(envId, borrowId);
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
                return utilities.failure("Envelope have at least one item for borrow.");
            }

            // if validation is failed, return failure
            if (!utilities.isBlank(envValidate)) {
                return utilities.failure(envValidate + " are processing in other modules");
            } else if (!utilities.isBlank(envItemValidate)) {
                return utilities.failure(envItemValidate + " are already borrowed or released");
            }

            // edit borrow to db
            String result = borrowService.borrowEdit(borrowId, branchId, unitCode, department, borrowType, borrowName,
                    borrowerCif, purpose, exReturnDate);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // user action log
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_EDIT, "", "Borrow updated", branchId,
                    unitCode);

            // borrow item edit
            if (envelopes != null) {
                for (JsonNode envelope : envelopes) {
                    String envId = envelope.path("envId").asString();
                    JsonNode mortgages = envelope.path("mortgages");
                    JsonNode collaterals = envelope.path("collaterals");

                    // mortgage update
                    if (mortgages != null) {
                        for (JsonNode mortgage : mortgages) {
                            String borrowItemId = mortgage.path("borrowItemId").asString();
                            String docId = mortgage.path("docId").asString();
                            String qty = mortgage.path("qty").asString();
                            String status = mortgage.path("status").asString();

                            borrowService.borrowItemEdit(borrowItemId, borrowId, envId, "1", docId, qty, status);
                        }
                    }
                    // collateral update
                    if (collaterals != null) {
                        for (JsonNode collateral : collaterals) {
                            String borrowItemId = collateral.path("borrowItemId").asString();
                            String docId = collateral.path("docId").asString();
                            String qty = collateral.path("qty").asString();
                            String status = collateral.path("status").asString();

                            borrowService.borrowItemEdit(borrowItemId, borrowId, envId, "2", docId, qty, status);
                        }
                    }
                }
            }

            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_413 (borrow update)", e);
            return utilities.internalError();
        }
    }

    // cim_414: Borrow return by ICD_Authorizer
    public ResponseEntity<?> cim_414(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asString();
            if (utilities.isBlank(borrowId)) {
                return utilities.failure("Borrow id is required.");
            }
            String result = borrowService.borrowReturn(borrowId);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("Failed to return borrow.");
            }
            // user action log
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_RETURN, "", "Borrow returned", branchId,
                    unitCode);
            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_414 (borrow return)", e);
            return utilities.internalError();
        }
    }
}
