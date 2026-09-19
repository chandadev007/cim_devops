package com.main.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.main.model.TemplateResponse;
import com.main.model.TemplateSelect;
import com.main.service.AppManagementGateWay;
import com.main.service.BoxService;
import com.main.service.EnvelopeService;
import com.main.service.StockCycleService;
import com.main.service.T24Service;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class UtilitiesController {

    private static final Logger log = LoggerFactory.getLogger(UtilitiesController.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AppManagementGateWay appManagementGateWay;
    private final Utilities utilities;
    private final EnvelopeService envelopeService;
    private final T24Service t24Service;
    private final BoxService boxService;
    private final StockCycleService stockCycleService;

    public UtilitiesController(AppManagementGateWay appManagementGateWay, Utilities utilities,
            EnvelopeService envelopeService, T24Service t24Service, BoxService boxService,
            StockCycleService stockCycleService) {
        this.appManagementGateWay = appManagementGateWay;
        this.utilities = utilities;
        this.envelopeService = envelopeService;
        this.t24Service = t24Service;
        this.boxService = boxService;
        this.stockCycleService = stockCycleService;
    }

    // cim_001: get list staff by unit
    public ResponseEntity<?> cim_001(JsonNode data, String unitCode) {
        try {
            String requestedUnit = data.path("unitCode").asText("");
            String searchUnit = isBlank(requestedUnit) ? unitCode : requestedUnit;

            String staffList = appManagementGateWay.getListStaffByUnit(searchUnit);
            JsonNode dataNode = objectMapper.readTree(staffList);

            String errorCode = dataNode.path("errorCode").asText("");
            if (!"0".equalsIgnoreCase(errorCode)) {
                return failure(dataNode.path("errorDetail").asText("User information retrieval failed"));
            }
            JsonNode listStaffNode = dataNode.path("staffs");

            List<TemplateSelect> selects = new ArrayList<>();
            if (listStaffNode.isArray()) {
                selects = StreamSupport.stream(listStaffNode.spliterator(), false)
                        .map(node -> {
                            TemplateSelect select = new TemplateSelect();
                            select.setValue(node.path("employeeId").asText());
                            select.setText(node.path("lastName").asText() + " " + node.path("firstName").asText());
                            return select;
                        })
                        .collect(Collectors.toList());
            }

            return ok(buildResponse(selects, "Successfully retrieved list staff by unit"));
        } catch (Exception e) {
            log.error("Error processing cim_001 (list staff by unit)", e);
            return internalError();
        }
    }

    // cim_002: get list mortgage type
    public ResponseEntity<?> cim_002(JsonNode data) {
        try {
            String search = data.path("search").asText("");
            List<TemplateSelect> selects = envelopeService.getMortgageType(search);

            return ok(buildResponse(selects, "Successfully retrieved list mortgage type"));
        } catch (Exception e) {
            log.error("Error processing cim_002 (list mortgage type)", e);
            return internalError();
        }
    }

    // cim_003: get CIF info
    public ResponseEntity<?> cim_003(JsonNode data) {
        try {
            String cif = data.path("customerCif").asText();

            if (cif != null && !cif.isEmpty()) {
                List<Map<String, String>> selects = t24Service.getCifInfo(cif);

                Map<String, Object> cifAccountList = new HashMap<>();
                if (selects.size() > 0) {
                    cifAccountList.put("customerCif", cif);
                    cifAccountList.put("customerName", selects.get(0).get("customerName"));
                    cifAccountList.put("address", selects.get(0).get("address"));

                    List<Map<String, Object>> collateralList = new ArrayList<>();
                    for (Map<String, String> map : selects) {
                        Map<String, Object> collateral = new HashMap<>();

                        collateral.put("collateralNo", map.get("collateralNo"));
                        collateral.put("collStatus", map.get("collStatus"));
                        collateral.put("amountValuation", map.get("executionValue"));
                        collateral.put("description", map.get("description"));
                        collateral.put("issuedDate", map.get("issuedDate"));

                        collateralList.add(collateral);
                    }
                    cifAccountList.put("collaterals", collateralList);
                }
                return ok(buildResponse(cifAccountList, "Successfully retrieved CIF info"));
            }
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            log.error("Error processing cim_003 (CIF info)", e);
            return internalError();
        }
    }

    // cim_004: get active box
    public ResponseEntity<?> cim_004(JsonNode data, String branchId, String roleName) {
        try {
            String search = data.path("search").asText("");
            List<Map<String, String>> selects = boxService.getActiveBox(search, branchId, roleName);

            return ok(buildResponse(selects, "Successfully retrieved list of active box"));
        } catch (Exception e) {
            log.error("Error processing cim_004 (list of active box)", e);
            return internalError();
        }
    }

    // cim_005: get list unit
    public ResponseEntity<?> cim_005(JsonNode data) {
        try {
            String search = data.path("search").asText("");
            List<Map<String, String>> selects = envelopeService.getUnitSelect(search);

            return ok(buildResponse(selects, "Successfully retrieved list of unit"));
        } catch (Exception e) {
            log.error("Error processing cim_005 (list of unit)", e);
            return internalError();
        }
    }

    // cim_006: get all boxes
    public ResponseEntity<?> cim_006(JsonNode data) {
        try {
            String search = data.path("search").asText("");
            List<Map<String, String>> selects = boxService.getAllBoxes(search);

            return ok(buildResponse(selects, "Successfully retrieved all boxes"));
        } catch (Exception e) {
            log.error("Error processing cim_006 (all boxes)", e);
            return internalError();
        }
    }

    // cim_007: get list vault
    public ResponseEntity<?> cim_007(JsonNode data, String branchId, String roleName) {
        try {
            String search = data.path("search").asText("");
            List<Map<String, Object>> selects = stockCycleService.getVaultSelect(search, branchId, roleName);

            return ok(buildResponse(selects, "Successfully retrieved list of vault"));
        } catch (Exception e) {
            log.error("Error processing cim_007 (list of vault)", e);
            return internalError();
        }
    }

    // cim_008: get list envelope by cif for borrow
    public ResponseEntity<?> cim_008(JsonNode data) {
        try {
            String cif = data.path("customerCif").asText();
            List<Map<String, String>> selects = envelopeService.getEnvelopeByCif(cif);

            return ok(buildResponse(selects, "Successfully retrieved list of envelope"));
        } catch (Exception e) {
            log.error("Error processing cim_008 (list of envelope)", e);
            return internalError();
        }
    }

    // cim_009: get list envelope by cif for release
    public ResponseEntity<?> cim_009(JsonNode data) {
        try {
            String cif = data.path("customerCif").asText();
            List<Map<String, String>> selects = envelopeService.getEnvelopeByCifForRelease(cif);

            return ok(buildResponse(selects, "Successfully retrieved list of envelope for release"));
        } catch (Exception e) {
            log.error("Error processing cim_009 (list of envelope for release)", e);
            return internalError();
        }
    }

    private <T> TemplateResponse<T> buildResponse(T data, String message) {
        TemplateResponse<T> response = new TemplateResponse<>();
        response.setError("0");
        response.setErrorDetail(message);
        response.setData(data);
        return response;
    }

    private boolean isBlank(String s) {
        return s == null || s.isEmpty();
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
