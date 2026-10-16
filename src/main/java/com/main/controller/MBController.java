package com.main.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import com.main.model.TemplateResponse;
import com.main.model.TemplateResponseWithPagination;
import com.main.service.StockCycleService;
import com.main.utils.HmacJsonSigner;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class MBController {
    private static final Logger logger = LoggerFactory.getLogger(MBController.class);

    private static final String ACTION_SUBMIT = "SUBMIT";

    private final String hmacKey;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Utilities utilities;
    private final StockCycleService stockCycleService;
    private final StockCycleController stockCycleController;
    private final HmacJsonSigner hmacJsonSigner;

    public MBController(Utilities utilities, StockCycleService stockCycleService,
            StockCycleController stockCycleController, HmacJsonSigner hmacJsonSigner,
            String hmacKey) {
        this.utilities = utilities;
        this.stockCycleService = stockCycleService;
        this.stockCycleController = stockCycleController;
        this.hmacJsonSigner = hmacJsonSigner;
        this.hmacKey = hmacKey;
    }

    // cimb_001: Cycle List For MB Page
    public ResponseEntity<?> cimb_001(JsonNode data, String userId, String roleName) {
        try {
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);
            String fromDate = data.path("fromDate").asString();
            String toDate = data.path("toDate").asString();
            String search = data.path("search").asString();

            List<Map<String, Object>> stockCycles = stockCycleService.getCycleForMBPage(page, size, search, fromDate,
                    toDate, roleName, userId);
            int count = stockCycleService.countCycleForMBPage(search, fromDate, toDate, roleName, userId);
            Map<String, Object> mbDashboard = stockCycleService.getMBDashboard(search, fromDate, toDate, roleName,
                    userId);

            Map<String, Object> mbData = new HashMap<>();
            mbData.put("dashboard", mbDashboard);
            mbData.put("stockCycles", stockCycles);

            TemplateResponseWithPagination<Map<String, Object>> response = utilities.buildPagedResponse(mbData, count,
                    page, size,
                    "Cycle list retrieved successfully");

            return utilities.ok(response);
        } catch (Exception e) {
            logger.error("Error processing cimb_001 (cycle list)", e);
            return utilities.internalError();
        }
    }

    // cimb_002: cycle detail MB
    public ResponseEntity<?> cimb_002(JsonNode data) {
        try {
            return stockCycleController.cim_303(data);
        } catch (Exception e) {
            logger.error("Error processing cimb_002 (cycle detail)", e);
            return utilities.internalError();
        }
    }

    // cimb_003: submit cycle
    public ResponseEntity<?> cimb_003(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asString();
            String comment = data.path("comment").asString();

            if (utilities.isBlank(cycleId)) {
                return utilities.failure("Cycle id is required");
            }

            String procedureResult = stockCycleService.cycleSubmit(cycleId);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // user log
            if (!utilities.isBlank(userId)) {
                stockCycleService.cycleUserLog(cycleId, userId, userName, ACTION_SUBMIT, comment,
                        "Stock Cycle Submitted",
                        branchId, unitCode);
            }

            return utilities.success();
        } catch (Exception e) {
            logger.error("Error processing cimb_003 (submit cycle)", e);
            return utilities.internalError();
        }
    }

    // cimb_004: envelop found
    public ResponseEntity<?> cimb_004(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asString();
            String boxId = data.path("boxId").asString();
            String envId = data.path("envId").asString();
            String envNo = data.path("envNo").asString();
            String qrContent = data.path("qrContent").asString();
            String comment = data.path("comment").asString();

            if (utilities.isBlank(cycleId)) {
                return utilities.failure("Cycle id is required");
            }
            if (utilities.isBlank(boxId)) {
                return utilities.failure("Box id is required");
            }
            if (utilities.isBlank(envId)) {
                return utilities.failure("Envelop id is required");
            }

            if (utilities.isBlank(qrContent)) {
                return utilities.failure("QR code is required");
            }

            // validate qr signature
            String dbQRContent = stockCycleService.getEnvelopeQR(cycleId, boxId, envId);
            if (utilities.isBlank(dbQRContent)) {
                return utilities.failure("QR code for envelope not found");
            }
            String dbSignature = hmacJsonSigner.sign(hmacKey, dbQRContent);
            if (!hmacJsonSigner.verify(hmacKey, qrContent, dbSignature)) {
                return utilities.failure("Invalid QR code");
            }

            // process update status in DB
            String procedureResult = stockCycleService.cycleEnvStatus(cycleId, boxId, envId, "1", comment);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // user log
            stockCycleService.cycleUserLog(cycleId, userId, userName, "SCAN", comment,
                    "Stock Cycle Envelop " + envNo + " has found",
                    branchId, unitCode);
            // envelope user log
            Map<String, Object> map = stockCycleService.getEnvByCycleBoxEnvId(cycleId, boxId, envId);
            if (map != null && map.get("id") != null) {
                String envelopeId = map.get("id").toString();
                stockCycleService.cycleEnvUserLog(envelopeId, userId, userName, "SCAN", comment,
                        "Stock Cycle Envelope " + envNo + " has found",
                        branchId, unitCode);
            }

            return utilities.success();
        } catch (Exception e) {
            logger.error("Error processing cimb_004 (envelop found)", e);
            return utilities.internalError();
        }
    }

    // cimb_005: envelop not found
    public ResponseEntity<?> cimb_005(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asString();
            String boxId = data.path("boxId").asString();
            String envId = data.path("envId").asString();
            String envNo = data.path("envNo").asString();
            String comment = data.path("comment").asString();

            if (utilities.isBlank(cycleId)) {
                return utilities.failure("Cycle id is required");
            }
            if (utilities.isBlank(boxId)) {
                return utilities.failure("Box id is required");
            }
            if (utilities.isBlank(envId)) {
                return utilities.failure("Envelop id is required");
            }

            String procedureResult = stockCycleService.cycleEnvStatus(cycleId, boxId, envId, "2", comment);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }

            // user log
            stockCycleService.cycleUserLog(cycleId, userId, userName, "SCAN", comment,
                    "Stock Cycle Envelop " + envNo + " has not found",
                    branchId, unitCode);
            // envelope user log
            Map<String, Object> map = stockCycleService.getEnvByCycleBoxEnvId(cycleId, boxId, envId);
            if (map != null) {
                String envelopeId = map.get("id").toString();
                stockCycleService.cycleEnvUserLog(envelopeId, userId, userName, "SCAN", comment,
                        "Stock Cycle Envelope " + envNo + " has not found",
                        branchId, unitCode);
            }

            return utilities.success();
        } catch (Exception e) {
            logger.error("Error processing cimb_005 (envelop not found)", e);
            return utilities.internalError();
        }
    }

    // cimb_006: envelop missing
    public ResponseEntity<?> cimb_006(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asString();
            String boxId = data.path("boxId").asString();
            String envId = data.path("envId").asString();
            String envNo = data.path("envNo").asString();
            String comment = data.path("comment").asString();

            if (utilities.isBlank(cycleId)) {
                return utilities.failure("Cycle id is required");
            }
            if (utilities.isBlank(boxId)) {
                return utilities.failure("Box id is required");
            }
            if (utilities.isBlank(envId)) {
                return utilities.failure("Envelop id is required");
            }

            String procedureResult = stockCycleService.cycleEnvStatus(cycleId, boxId, envId, "3", comment);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }

            // user log
            stockCycleService.cycleUserLog(cycleId, userId, userName, "SCAN", comment,
                    "Stock Cycle Envelop " + envNo + " is missing",
                    branchId, unitCode);
            // envelope user log
            Map<String, Object> map = stockCycleService.getEnvByCycleBoxEnvId(cycleId, boxId, envId);
            if (map != null) {
                String envelopeId = map.get("id").toString();
                stockCycleService.cycleEnvUserLog(envelopeId, userId, userName, "SCAN", comment,
                        "Stock Cycle Envelope " + envNo + " is missing",
                        branchId, unitCode);
            }

            return utilities.success();
        } catch (Exception e) {
            logger.error("Error processing cimb_006 (envelop not reconcile)", e);
            return utilities.internalError();
        }
    }

    // cimb_007: envelope by boxId and cycleId
    public ResponseEntity<?> cimb_007(JsonNode data) {
        try {
            String cycleId = data.path("cycleId").asString();
            String boxId = data.path("boxId").asString();
            String search = data.path("search").asString();
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);

            if (utilities.isBlank(cycleId)) {
                return utilities.failure("Cycle id is required");
            }

            if (utilities.isBlank(boxId)) {
                return utilities.failure("Box id is required");
            }

            Map<String, Object> map = stockCycleService.getBoxByCycle(cycleId, boxId);
            if (map == null) {
                return utilities.failure("Box or cycle not found");
            }
            map.put("envelopes", stockCycleService.getListEnevelopeByBoxId(page, size, cycleId, boxId, search));
            int count = stockCycleService.countListEnevelopeByBoxId(cycleId, boxId, search);

            TemplateResponseWithPagination<Map<String, Object>> response = utilities.buildPagedResponse(map, count,
                    page, size,
                    "successs");

            return utilities.ok(response);
        } catch (Exception e) {
            logger.error("Error processing cimb_006 (envelop not reconcile)", e);
            return utilities.internalError();
        }
    }

    // cimb_008: envelope detail by cycleId, boxId and envId
    public ResponseEntity<?> cimb_008(JsonNode data) {
        try {
            String cycleId = data.path("cycleId").asString();
            String boxId = data.path("boxId").asString();
            String envId = data.path("envId").asString();

            if (utilities.isBlank(cycleId)) {
                return utilities.failure("Cycle id is required");
            }
            if (utilities.isBlank(boxId)) {
                return utilities.failure("Box id is required");
            }
            if (utilities.isBlank(envId)) {
                return utilities.failure("Envelope id is required");
            }

            TemplateResponse<Map<String, Object>> envelopeDetail = new TemplateResponse<>();
            envelopeDetail.setError("0");
            envelopeDetail.setErrorDetail("success");
            envelopeDetail.setData(stockCycleService.getEnvelopeDetail(cycleId, boxId, envId));
            return utilities.ok(envelopeDetail);
        } catch (Exception e) {
            logger.error("Error processing cimb_008 (envelop detail)", e);
            return utilities.internalError();
        }
    }

    // cimb_009: undo envelope scaned
    public ResponseEntity<?> cimb_009(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asString();
            String boxId = data.path("boxId").asString();
            String envId = data.path("envId").asString();
            String envNo = data.path("envNo").asString();
            String comment = data.path("comment").asString();

            if (utilities.isBlank(cycleId)) {
                return utilities.failure("Cycle id is required");
            }
            if (utilities.isBlank(boxId)) {
                return utilities.failure("Box id is required");
            }
            if (utilities.isBlank(envId)) {
                return utilities.failure("Envelope id is required");
            }

            String procedureResult = stockCycleService.cycleEnvUndo(cycleId, boxId, envId);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // user log
            stockCycleService.cycleUserLog(cycleId, userId, userName, "UNDO_SCAN", comment,
                    "Stock Cycle Envelope " + envNo + " undo scan",
                    branchId, unitCode);
            // envelope user log
            Map<String, Object> map = stockCycleService.getEnvByCycleBoxEnvId(cycleId, boxId, envId);
            if (map != null && map.get("id") != null) {
                String envelopeId = map.get("id").toString();
                stockCycleService.cycleEnvUserLog(envelopeId, userId, userName, "UNDO_SCAN", comment,
                        "Stock Cycle Envelope " + envNo + " undo scan",
                        branchId, unitCode);
            }

            return utilities.success();
        } catch (Exception e) {
            logger.error("Error processing cimb_009 (undo envelope scaned)", e);
            return utilities.internalError();
        }
    }
}
