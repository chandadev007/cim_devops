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
import com.main.service.BorrowService;
import com.main.service.EnvelopeService;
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

    public BorrowController(Utilities utilities, BorrowService borrowService, EnvelopeService envelopeService) {
        this.utilities = utilities;
        this.borrowService = borrowService;
        this.envelopeService = envelopeService;
    }

    // cim_401: Borrow Create
    public ResponseEntity<?> cim_401(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String unit = data.has("unit") && !data.path("unit").asText().isEmpty() ? data.path("unit").asText()
                    : unitCode;
            String department = data.path("department").asText();
            String borrowType = data.path("borrowType").asText();
            String borrowName = data.path("borrowerName").asText();
            String borrowerCif = data.path("borrowerCif").asText();
            String purpose = data.path("purpose").asText();
            String exReturnDate = data.path("exReturnDate").asText();

            String procedureResult = borrowService.borrowCreate(branchId, unit, department, borrowType, borrowName,
                    borrowerCif, purpose, exReturnDate);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);

            String pResult = procedureNode.path("p_result").asText();
            String outId = procedureNode.path("out_id").asText();
            if (!isSuccess(pResult) || isBlank(outId)) {
                return failure("The process failed to execute: " + pResult);
            }

            // create user log
            borrowService.borrowUserLog(outId, userId, userName, ACTION_CREATE, "", "Borrow Created", branchId,
                    unitCode);

            // envelopes
            JsonNode envelopes = data.path("envelopes");
            if (envelopes != null) {
                for (JsonNode envelope : envelopes) {
                    JsonNode mortgages = envelope.path("mortgages");
                    JsonNode collaterals = envelope.path("collaterals");
                    String envId = envelope.path("envId").asText();

                    if (mortgages != null) {
                        for (JsonNode mortgage : mortgages) {
                            String mortgageId = mortgage.path("mortgageId").asText();
                            String mortgageQty = mortgage.path("qty").asText("");
                            borrowService.borrowItem(outId, envId, "1", mortgageId, mortgageQty);
                        }
                    }

                    if (collaterals != null) {
                        for (JsonNode collateral : collaterals) {
                            String collateralId = collateral.path("collateralId").asText();
                            String collateralQty = collateral.path("qty").asText("");
                            borrowService.borrowItem(outId, envId, "2", collateralId, collateralQty);
                        }
                    }
                }
            }
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_401 (create borrow)", e);
            return internalError();
        }
    }

    // cim_402: Borrow detail
    public ResponseEntity<?> cim_402(JsonNode data) {
        try {
            String borrowId = data.path("borrowId").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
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

            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_402 (borrow check)", e);
            return internalError();
        }
    }

    // cim_403: Borrow approve by ICD_Authorizer
    public ResponseEntity<?> cim_403(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
            }

            String result = borrowService.borrowApprove(borrowId, STAGE_ICD);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_APPROVE, comment,
                    "Loan Authorizer approved Borrow", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_403 (borrow approve)", e);
            return internalError();
        }
    }

    // cim_404: Borrow reject by ICD_Authorizer
    public ResponseEntity<?> cim_404(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
            }

            String result = borrowService.borrowReject(borrowId, STAGE_ICD);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_REJECT, comment,
                    "Loan Authorizer rejected Borrow", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_404 (borrow reject)", e);
            return internalError();
        }
    }

    // cim_405: Borrow approve by CMD_Inputter
    public ResponseEntity<?> cim_405(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
            }

            String result = borrowService.borrowApprove(borrowId, STAGE_CMD_INPUTTER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_APPROVE, comment,
                    "CMD Inputter checked Borrow", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_405 (borrow approve)", e);
            return internalError();
        }
    }

    // cim_406: Borrow reject by CMD_Inputter
    public ResponseEntity<?> cim_406(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
            }

            String result = borrowService.borrowReject(borrowId, STAGE_CMD_INPUTTER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_REJECT, comment,
                    "CMD Inputter rejected Borrow", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_406 (borrow reject)", e);
            return internalError();
        }
    }

    // cim_407: Borrow approve by CMD_Authorizer
    public ResponseEntity<?> cim_407(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
            }

            String result = borrowService.borrowApprove(borrowId, STAGE_CMD_AUTHORIZER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_APPROVE, comment,
                    "CMD Authorizer approved Borrow", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_407 (borrow approve)", e);
            return internalError();
        }
    }

    // cim_408: Borrow reject by CMD_Authorizer
    public ResponseEntity<?> cim_408(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
            }

            String result = borrowService.borrowReject(borrowId, STAGE_CMD_AUTHORIZER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_REJECT, comment,
                    "CMD Authorizer rejected Borrow", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_408 (borrow reject)", e);
            return internalError();
        }
    }

    // cim_409: Borrow approve by CSD_Inputter
    public ResponseEntity<?> cim_409(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
            }

            String result = borrowService.borrowApprove(borrowId, STAGE_CSD_INPUTTER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_APPROVE, comment,
                    "CSD Inputter checked Borrow", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_409 (borrow approve)", e);
            return internalError();
        }
    }

    // cim_410: Borrow reject by CSD_Inputter
    public ResponseEntity<?> cim_410(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
            }

            String result = borrowService.borrowReject(borrowId, STAGE_CSD_INPUTTER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_REJECT, comment,
                    "CSD Inputter rejected Borrow", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_410 (borrow reject)", e);
            return internalError();
        }
    }

    // cim_411: Borrow approve by CSD_Authorizer
    public ResponseEntity<?> cim_411(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
            }

            String result = borrowService.borrowApprove(borrowId, STAGE_CSD_AUTHORIZER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_APPROVE, comment,
                    "CSD Authorizer approved Borrow", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_411 (borrow approve)", e);
            return internalError();
        }
    }

    // cim_412: Borrow reject by CSD_Authorizer
    public ResponseEntity<?> cim_412(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asText();
            String comment = data.path("comment").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
            }

            String result = borrowService.borrowReject(borrowId, STAGE_CSD_AUTHORIZER);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_REJECT, comment,
                    "CSD Authorizer rejected Borrow", branchId, unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_412 (borrow reject)", e);
            return internalError();
        }
    }

    // cim_413: Borrow update
    public ResponseEntity<?> cim_413(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
            }
            String department = data.path("department").asText();
            String borrowType = data.path("borrowType").asText();
            String borrowName = data.path("borrowerName").asText();
            String borrowerCif = data.path("borrowerCif").asText();
            String purpose = data.path("purpose").asText();
            String exReturnDate = data.path("exReturnDate").asText();

            String result = borrowService.borrowEdit(borrowId, branchId, unitCode, department, borrowType, borrowName,
                    borrowerCif, purpose, exReturnDate);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }
            // user action log
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_EDIT, "", "Borrow updated", branchId,
                    unitCode);

            // borrow item edit
            JsonNode envelopes = data.path("envelopes");
            if (envelopes.isArray()) {
                for (JsonNode envelope : envelopes) {
                    String envId = envelope.path("envId").asText();
                    JsonNode mortgages = envelope.path("mortgages");
                    JsonNode collaterals = envelope.path("collaterals");

                    // mortgage update
                    if (mortgages != null) {
                        for (JsonNode mortgage : mortgages) {
                            String borrowItemId = mortgage.path("borrowItemId").asText();
                            String docId = mortgage.path("docId").asText();
                            String qty = mortgage.path("qty").asText();
                            String status = mortgage.path("status").asText();

                            borrowService.borrowItemEdit(borrowItemId, borrowId, envId, "1", docId, qty, status);
                        }
                    }
                    // collateral update
                    if (collaterals != null) {
                        for (JsonNode collateral : collaterals) {
                            String borrowItemId = collateral.path("borrowItemId").asText();
                            String docId = collateral.path("docId").asText();
                            String qty = collateral.path("qty").asText();
                            String status = collateral.path("status").asText();

                            borrowService.borrowItemEdit(borrowItemId, borrowId, envId, "2", docId, qty, status);
                        }
                    }
                }
            }

            return success();
        } catch (Exception e) {
            log.error("Error processing cim_413 (borrow update)", e);
            return internalError();
        }
    }

    // cim_414: Borrow return by ICD_Authorizer
    public ResponseEntity<?> cim_414(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String borrowId = data.path("borrowId").asText();
            if (isBlank(borrowId)) {
                return failure("Borrow id is required.");
            }
            String result = borrowService.borrowReturn(borrowId);
            JsonNode resultNode = objectMapper.readTree(result);
            String pResult = resultNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("Failed to return borrow.");
            }
            // user action log
            borrowService.borrowUserLog(borrowId, userId, userName, ACTION_RETURN, "", "Borrow returned", branchId,
                    unitCode);
            return success();
        } catch (Exception e) {
            log.error("Error processing cim_414 (borrow return)", e);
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
