package com.main.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.main.service.StockCycleService;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class StockCycleController {
    private static final Logger logger = LoggerFactory.getLogger(StockCycleController.class);

    private static final String ACTION_CREATE_UPDATE = "CREATE/UPDATE";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Utilities utilities;
    private final StockCycleService stockCycleService;

    public StockCycleController(Utilities utilities, StockCycleService stockCycleService) {
        this.utilities = utilities;
        this.stockCycleService = stockCycleService;
    }

    // cim_301: Cycle Create
    public ResponseEntity<?> cim_301(JsonNode data, String branchId, String unit,
            String userId, String userName)
            throws Exception {
        try {
            String startDate = data.path("startDate").asText();
            String endDate = data.path("endDate").asText();
            String description = data.path("description").asText();

            // init cycle to DB
            String procedureResult = stockCycleService.cycleCreate(branchId, unit, startDate, endDate, description);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            String outId = procedureNode.path("out_id").asText();
            if (!isSuccess(pResult) || isBlank(outId)) {
                return failure("The process failed to execute: " + pResult);
            }

            // user log
            stockCycleService.cycleUserLog(outId, userId, userName, ACTION_CREATE_UPDATE, "", "Stock Cycle Created");

            return success();
        } catch (Exception e) {
            logger.error("Error processing cim_301 (create cycle)", e);
            return internalError();
        }
    }

    private ResponseEntity<?> failure(String detail) {
        return ok(Map.of("error", "1", "errorDetail", detail == null ? "" : detail));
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

    private ResponseEntity<?> internalError() {
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(utilities.buildErrorJson("Error Internal Server"));
    }

}
