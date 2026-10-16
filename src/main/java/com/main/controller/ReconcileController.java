package com.main.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;

import com.main.model.TemplateResponse;
import com.main.model.TemplateResponseWithPagination;
import com.main.service.EnvelopeService;
import com.main.service.ReconciliationService;
import com.main.utils.Utilities;
import tools.jackson.databind.JsonNode;

public class ReconcileController {

    private static final Logger log = LoggerFactory.getLogger(ReconcileController.class);

    private final Utilities utilities;
    private final ReconciliationService reconciliationService;
    private final EnvelopeService envelopeService;

    public ReconcileController(Utilities utilities, ReconciliationService reconciliationService,
            EnvelopeService envelopeService) {
        this.utilities = utilities;
        this.reconciliationService = reconciliationService;
        this.envelopeService = envelopeService;
    }

    // cim_701: reconciliation dashboard
    public ResponseEntity<?> cim_701(JsonNode data) {
        try {
            String search = data.path("search").asString("");
            String status = data.path("status").asString("");
            String reconcileDate = data.path("reconcileDate").asString("");

            Map<String, Object> reconciliations = reconciliationService.reconcileDashboard(search, status,
                    reconcileDate);
            TemplateResponse<Map<String, Object>> response = utilities.buildResponse(reconciliations,
                    "Process executed successfully");

            return utilities.ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_701 (reconciliation dashboard)", e);
            return utilities.internalError();
        }
    }

    // cim_702: list page reconciliation
    public ResponseEntity<?> cim_702(JsonNode data) {
        try {
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);

            String search = data.path("search").asString("");
            String status = data.path("status").asString("");
            String reconcileDate = data.path("reconcileDate").asString("");

            List<Map<String, Object>> reconciliations = reconciliationService.listPageReconciliation(page, size,
                    search, status, reconcileDate);
            int count = reconciliationService.countReconciliation(search, status, reconcileDate);
            TemplateResponseWithPagination<List<Map<String, Object>>> response = utilities.buildPagedResponse(
                    reconciliations,
                    count, page, size, "Process executed successfully");

            return utilities.ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_702 (list page reconciliation)", e);
            return utilities.internalError();
        }
    }

    // cim_703: reconcile detail
    public ResponseEntity<?> cim_703(JsonNode data) {
        try {
            String customerCif = data.path("customerCif").asString();
            String reconcileDate = data.path("reconcileDate").asString();
            if (utilities.isBlank(customerCif)) {
                return utilities.failure("Customer CIF is required.");
            }
            List<Map<String, Object>> details = reconciliationService.getReconcileDetailByCif(customerCif,
                    reconcileDate);
            TemplateResponse<List<Map<String, Object>>> response = utilities.buildResponse(details,
                    "Process executed successfully");

            return utilities.ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_703 (reconcile detail)", e);
            return utilities.internalError();
        }
    }

    // cim_801: Dashboard count
    public ResponseEntity<?> cim_801(JsonNode data, String userId, String branchId, String unitCode, String roleName) {
        try {
            String search = data.path("search").asString();
            String type = data.path("type").asString();
            String reconcileSearch = data.path("reconcileSearch").asString();
            String recolcileStatus = data.path("recolcileStatus").asString();
            String reconcileDate = data.path("reconcileDate").asString();

            Map<String, Object> result = reconciliationService.getDashboardCount(branchId, unitCode, userId, roleName);
            Map<String, Object> reconcileResult = reconciliationService.reconcileDashboard(reconcileSearch,
                    recolcileStatus, reconcileDate);

            result.put("countApproval",
                    envelopeService.countApprovalEnvelope(search, type, roleName, branchId, unitCode, userId));

            if (reconcileResult != null) {
                Object totalCollaterals = reconcileResult.get("totalCollaterals");
                result.put("totalReconcile", totalCollaterals != null ? totalCollaterals.toString() : "0");
                int mismatchCount = 0;
                int missingCount = 0;
                try {
                    if (reconcileResult.get("mismatchCount") != null) {
                        mismatchCount = (int) Double.parseDouble(reconcileResult.get("mismatchCount").toString().trim());
                    }
                    if (reconcileResult.get("missingCount") != null) {
                        missingCount = (int) Double.parseDouble(reconcileResult.get("missingCount").toString().trim());
                    }
                } catch (Exception ex) {
                    log.warn("Failed to parse mismatch or missing count: {}", ex.getMessage());
                }
                int totalMismatch = mismatchCount + missingCount;
                result.put("mismatch", totalMismatch);
                result.put("countReconcile", totalMismatch);
            } else {
                result.put("totalReconcile", 0);
                result.put("mismatch", 0);
                result.put("countReconcile", 0);
            }

            TemplateResponse<Map<String, Object>> response = utilities.buildResponse(result,
                    "Process executed successfully");
            return utilities.ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_801 (dashboard count)", e);
            return utilities.internalError();
        }
    }

    // cim_802: dashboard page of borrow alert
    public ResponseEntity<?> cim_802(JsonNode data, String userId, String branchId, String unitCode, String roleName) {
        try {
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);

            List<Map<String, Object>> reconciliations = reconciliationService.borrowAlertPage(page, size, userId,
                    branchId, unitCode, roleName);
            int count = reconciliationService.countBorrowAlert(userId, branchId, unitCode, roleName);

            // data
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("borrowAlert", reconciliations);
            responseData.put("lastAction", reconciliationService.getDashbaordLastAction(branchId, unitCode, roleName));

            TemplateResponseWithPagination<Map<String, Object>> response = utilities.buildPagedResponse(responseData,
                    count, page, size, "Process executed successfully");
            return utilities.ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_802 (borrow alert page)", e);
            return utilities.internalError();
        }
    }
}
