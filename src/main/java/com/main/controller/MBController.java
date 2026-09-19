package com.main.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.main.model.Pagination;
import com.main.model.TemplateResponse;
import com.main.model.TemplateResponseWithPagination;
import com.main.service.StockCycleService;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class MBController {
    private static final Logger logger = LoggerFactory.getLogger(MBController.class);

    private static final String ACTION_SUBMIT = "SUBMIT";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Utilities utilities;
    private final StockCycleService stockCycleService;
    private final StockCycleController stockCycleController;

    public MBController(Utilities utilities, StockCycleService stockCycleService,
            StockCycleController stockCycleController) {
        this.utilities = utilities;
        this.stockCycleService = stockCycleService;
        this.stockCycleController = stockCycleController;
    }

    // cimb_001: Cycle List For MB Page
    public ResponseEntity<?> cimb_001(JsonNode data) {
        try {
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);
            String fromDate = data.path("fromDate").asText();
            String toDate = data.path("toDate").asText();
            String search = data.path("search").asText();

            List<Map<String, Object>> stockCycles = stockCycleService.getCycleForMBPage(page, size, search, fromDate,
                    toDate);
            int count = stockCycleService.countCycleForMBPage(search, fromDate, toDate);
            Map<String, Object> mbDashboard = stockCycleService.getMBDashboard(search, fromDate, toDate);

            Map<String, Object> mbData = new HashMap<>();
            mbData.put("dashboard", mbDashboard);
            mbData.put("stockCycles", stockCycles);

            TemplateResponseWithPagination<Map<String, Object>> response = buildPagedResponse(mbData, count,
                    page, size,
                    "Cycle list retrieved successfully");

            return ok(response);
        } catch (Exception e) {
            logger.error("Error processing cimb_001 (cycle list)", e);
            return internalError();
        }
    }

    // cimb_002: cycle detail MB
    public ResponseEntity<?> cimb_002(JsonNode data) {
        try {
            return stockCycleController.cim_303(data);
        } catch (Exception e) {
            logger.error("Error processing cimb_002 (cycle detail)", e);
            return internalError();
        }
    }

    // cimb_003: submit cycle
    public ResponseEntity<?> cimb_003(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asText();
            String comment = data.path("comment").asText();

            if (isBlank(cycleId)) {
                return failure("Cycle id is required");
            }

            String procedureResult = stockCycleService.cycleSubmit(cycleId);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }

            // user log
            if (!isBlank(userId)) {
                stockCycleService.cycleUserLog(cycleId, userId, userName, ACTION_SUBMIT, comment,
                        "Stock Cycle Submitted",
                        branchId, unitCode);
            }

            return success();
        } catch (Exception e) {
            logger.error("Error processing cimb_003 (submit cycle)", e);
            return internalError();
        }
    }

    // cimb_004: envelop found
    public ResponseEntity<?> cimb_004(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asText();
            String boxId = data.path("boxId").asText();
            String envId = data.path("envId").asText();
            String envNo = data.path("envNo").asText();
            String comment = data.path("comment").asText();

            if (isBlank(cycleId)) {
                return failure("Cycle id is required");
            }

            if (isBlank(envId)) {
                return failure("Envelop id is required");
            }

            String procedureResult = stockCycleService.cycleEnvStatus(cycleId, boxId, envId, "1", comment);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }

            // user log
            if (!isBlank(userId)) {
                stockCycleService.cycleUserLog(cycleId, userId, userName, "SCAN", comment,
                        "Stock Cycle Envelop " + envNo + " has found",
                        branchId, unitCode);
            }

            return success();
        } catch (Exception e) {
            logger.error("Error processing cimb_004 (envelop found)", e);
            return internalError();
        }
    }

    // cimb_005: envelop not found
    public ResponseEntity<?> cimb_005(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asText();
            String boxId = data.path("boxId").asText();
            String envId = data.path("envId").asText();
            String envNo = data.path("envNo").asText();
            String comment = data.path("comment").asText();

            if (isBlank(cycleId)) {
                return failure("Cycle id is required");
            }

            if (isBlank(envId)) {
                return failure("Envelop id is required");
            }

            String procedureResult = stockCycleService.cycleEnvStatus(cycleId, boxId, envId, "2", comment);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }

            // user log
            if (!isBlank(userId)) {
                stockCycleService.cycleUserLog(cycleId, userId, userName, "SCAN", comment,
                        "Stock Cycle Envelop " + envNo + " has not found",
                        branchId, unitCode);
            }

            return success();
        } catch (Exception e) {
            logger.error("Error processing cimb_005 (envelop not found)", e);
            return internalError();
        }
    }

    // cimb_006: envelop missing
    public ResponseEntity<?> cimb_006(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asText();
            String boxId = data.path("boxId").asText();
            String envId = data.path("envId").asText();
            String envNo = data.path("envNo").asText();
            String comment = data.path("comment").asText();

            if (isBlank(cycleId)) {
                return failure("Cycle id is required");
            }

            if (isBlank(envId)) {
                return failure("Envelop id is required");
            }

            String procedureResult = stockCycleService.cycleEnvStatus(cycleId, boxId, envId, "3", comment);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }

            // user log
            if (!isBlank(userId)) {
                stockCycleService.cycleUserLog(cycleId, userId, userName, "SCAN", comment,
                        "Stock Cycle Envelop " + envNo + " is missing",
                        branchId, unitCode);
            }

            return success();
        } catch (Exception e) {
            logger.error("Error processing cimb_006 (envelop not reconcile)", e);
            return internalError();
        }
    }

    // cimb_007: envelope by boxId and cycleId
    public ResponseEntity<?> cimb_007(JsonNode data) {
        try {
            String cycleId = data.path("cycleId").asText();
            String boxId = data.path("boxId").asText();
            String search = data.path("search").asText();
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);

            if (isBlank(cycleId)) {
                return failure("Cycle id is required");
            }

            if (isBlank(boxId)) {
                return failure("Box id is required");
            }

            Map<String, Object> map = stockCycleService.getBoxByCycle(cycleId, boxId);
            map.put("envelopes", stockCycleService.getListEnevelopeByBoxId(page, size, cycleId, boxId, search));
            int count = stockCycleService.countListEnevelopeByBoxId(cycleId, boxId, search);

            TemplateResponseWithPagination<Map<String, Object>> response = buildPagedResponse(map, count,
                    page, size,
                    "successs");

            return ok(response);
        } catch (Exception e) {
            logger.error("Error processing cimb_006 (envelop not reconcile)", e);
            return internalError();
        }
    }

    // cimb_008: envelope detail by cycleId, boxId and envId
    public ResponseEntity<?> cimb_008(JsonNode data) {
        try {
            String cycleId = data.path("cycleId").asText();
            String boxId = data.path("boxId").asText();
            String envId = data.path("envId").asText();

            if (isBlank(cycleId)) {
                return failure("Cycle id is required");
            }
            if (isBlank(boxId)) {
                return failure("Box id is required");
            }
            if (isBlank(envId)) {
                return failure("Envelope id is required");
            }
            
            TemplateResponse<Map<String, Object>> envelopeDetail = new TemplateResponse<>();
            envelopeDetail.setError("0");
            envelopeDetail.setErrorDetail("success");
            envelopeDetail.setData(stockCycleService.getEnvelopeDetail(cycleId, boxId, envId));
            return ok(envelopeDetail);
        } catch (Exception e) {
            logger.error("Error processing cimb_008 (envelop detail)", e);
            return internalError();
        }
    }

    private <T> TemplateResponseWithPagination<T> buildPagedResponse(T data, int count,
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
        response.setData(data);
        response.setPageable(pagination);
        return response;
    }

    private boolean isBlank(String s) {
        return s == null || s.isEmpty();
    }

    private boolean isSuccess(String result) {
        return result != null && "success".equalsIgnoreCase(result);
    }

    private ResponseEntity<?> success() {
        return ok(Map.of("error", "0", "errorDetail", "Process executed successfully"));
    }

    private ResponseEntity<?> failure(String detail) {
        return ok(Map.of("error", "1", "errorDetail", detail == null ? "" : detail));
    }

    private ResponseEntity<?> ok(Object body) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
    }

    private ResponseEntity<?> internalError() {
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(utilities.buildErrorJson("Error Internal Server"));
    }

}
