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
            String search = data.path("search").asText("");
            String status = data.path("status").asText("");
            String reconcileDate = data.path("reconcileDate").asText("");

            Map<String, Object> reconciliations = reconciliationService.reconcileDashboard(search, status,
                    reconcileDate);
            TemplateResponse<Map<String, Object>> response = buildResponse(reconciliations,
                    "Process executed successfully");

            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_701 (reconciliation dashboard)", e);
            return internalError();
        }
    }

    // cim_702: list page reconciliation
    public ResponseEntity<?> cim_702(JsonNode data) {
        try {
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);

            String search = data.path("search").asText("");
            String status = data.path("status").asText("");
            String reconcileDate = data.path("reconcileDate").asText("");

            List<Map<String, Object>> reconciliations = reconciliationService.listPageReconciliation(page, size,
                    search, status, reconcileDate);
            int count = reconciliationService.countReconciliation(search, status, reconcileDate);
            TemplateResponseWithPagination<List<Map<String, Object>>> response = buildPagedResponse(reconciliations,
                    count, page, size, "Process executed successfully");

            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_702 (list page reconciliation)", e);
            return internalError();
        }
    }

    // cim_703: reconcile detail
    public ResponseEntity<?> cim_703(JsonNode data) {
        try {
            String customerCif = data.path("customerCif").asText();
            String reconcileDate = data.path("reconcileDate").asText();
            if (isBlank(customerCif)) {
                return failure("Customer CIF is required.");
            }
            List<Map<String, Object>> details = reconciliationService.getReconcileDetailByCif(customerCif,
                    reconcileDate);
            TemplateResponse<List<Map<String, Object>>> response = buildResponse(details,
                    "Process executed successfully");

            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_703 (reconcile detail)", e);
            return internalError();
        }
    }

    // cim_801: Dashboard count
    public ResponseEntity<?> cim_801(JsonNode data, String userId, String branchId, String unitCode, String roleName) {
        try {
            String search = data.path("search").asText();
            String type = data.path("type").asText();
            String reconcileSearch = data.path("reconcileSearch").asText();
            String recolcileStatus = data.path("recolcileStatus").asText();
            String reconcileDate = data.path("reconcileDate").asText();

            Map<String, Object> result = reconciliationService.getDashboardCount(branchId, unitCode, userId, roleName);
            Map<String, Object> reconcileResult = reconciliationService.reconcileDashboard(reconcileSearch,
                    recolcileStatus, reconcileDate);
            result.put("totalReconcile", reconcileResult.get("totalCollaterals").toString());
            result.put("mismatch", (Integer.parseInt(reconcileResult.get("mismatchCount").toString())
                    + Integer.parseInt(reconcileResult.get("missingCount").toString())));
            result.put("countApproval",
                    envelopeService.countApprovalEnvelope(search, type, roleName, branchId, unitCode, userId));
            result.put("countReconcile", (Integer.parseInt(reconcileResult.get("mismatchCount").toString())
                    + Integer.parseInt(reconcileResult.get("missingCount").toString())));

            TemplateResponse<Map<String, Object>> response = buildResponse(result,
                    "Process executed successfully");
            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_801 (dashboard count)", e);
            return internalError();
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

            TemplateResponseWithPagination<Map<String, Object>> response = buildPagedResponse(responseData,
                    count, page, size, "Process executed successfully");
            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_802 (borrow alert page)", e);
            return internalError();
        }
    }

    private <T> TemplateResponseWithPagination<T> buildPagedResponse(T data, int count, int page, int size,
            String message) {

        Pagination pagination = new Pagination();
        if (count != 0) {
            int totalPages = size > 0 ? count / size : 0;
            if (size > 0 && count % size > 0) {
                totalPages++;
            }
            pagination.setTotalPages(totalPages);
            pagination.setPageIndex(page);
            pagination.setPageSize(size);
            pagination.setFirstPage(1);
            pagination.setLastPage(totalPages);
            pagination.setTotalElements(count);
        } else {
            pagination.setTotalPages(0);
            pagination.setPageIndex(page);
            pagination.setPageSize(size);
            pagination.setFirstPage(1);
            pagination.setLastPage(0);
            pagination.setTotalElements(0);
        }

        TemplateResponseWithPagination<T> response = new TemplateResponseWithPagination<>();
        response.setError("0");
        response.setErrorDetail(message);
        response.setData(data);
        response.setPageable(pagination);
        return response;
    }

    private <T> TemplateResponse<T> buildResponse(T data, String message) {
        TemplateResponse<T> response = new TemplateResponse<>();
        response.setError("0");
        response.setErrorDetail(message);
        response.setData(data);
        return response;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private ResponseEntity<?> ok(Object body) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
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
