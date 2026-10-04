package com.main.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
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
            String requestedUnit = data.path("unitCode").asString("");
            String searchUnit = utilities.isBlank(requestedUnit) ? unitCode : requestedUnit;

            String staffList = appManagementGateWay.getListStaffByUnit(searchUnit);
            JsonNode dataNode = objectMapper.readTree(staffList);

            String errorCode = dataNode.path("errorCode").asString("");
            if (!"0".equalsIgnoreCase(errorCode)) {
                return utilities.failure(dataNode.path("errorDetail").asString("User information retrieval failed"));
            }
            JsonNode listStaffNode = dataNode.path("staffs");

            List<TemplateSelect> selects = new ArrayList<>();
            if (listStaffNode.isArray()) {
                selects = StreamSupport.stream(listStaffNode.spliterator(), false)
                        .map(node -> {
                            TemplateSelect select = new TemplateSelect();
                            select.setValue(node.path("employeeId").asString());
                            select.setText(node.path("lastName").asString() + " " + node.path("firstName").asString());
                            return select;
                        })
                        .collect(Collectors.toList());
            }

            return utilities.ok(utilities.buildResponse(selects, "Successfully retrieved list staff by unit"));
        } catch (Exception e) {
            log.error("Error processing cim_001 (list staff by unit)", e);
            return utilities.internalError();
        }
    }

    // cim_002: get list mortgage type
    public ResponseEntity<?> cim_002(JsonNode data) {
        try {
            String search = data.path("search").asString("");
            List<TemplateSelect> selects = envelopeService.getMortgageType(search);

            return utilities.ok(utilities.buildResponse(selects, "Successfully retrieved list mortgage type"));
        } catch (Exception e) {
            log.error("Error processing cim_002 (list mortgage type)", e);
            return utilities.internalError();
        }
    }

    // cim_003: get CIF info
    public ResponseEntity<?> cim_003(JsonNode data) {
        try {
            String cif = data.path("customerCif").asString();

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
                return utilities.ok(utilities.buildResponse(cifAccountList, "Successfully retrieved CIF info"));
            }
            return utilities.ok(utilities.buildResponse(null, "Successfully retrieved CIF info"));
        } catch (Exception e) {
            log.error("Error processing cim_003 (CIF info)", e);
            return utilities.internalError();
        }
    }

    // cim_004: get active box
    public ResponseEntity<?> cim_004(JsonNode data, String branchId, String roleName) {
        try {
            String search = data.path("search").asString("");
            List<Map<String, String>> selects = boxService.getActiveBox(search, branchId, roleName);

            return utilities.ok(utilities.buildResponse(selects, "Successfully retrieved list of active box"));
        } catch (Exception e) {
            log.error("Error processing cim_004 (list of active box)", e);
            return utilities.internalError();
        }
    }

    // cim_005: get list unit
    public ResponseEntity<?> cim_005(JsonNode data) {
        try {
            String search = data.path("search").asString("");
            List<Map<String, String>> selects = envelopeService.getUnitSelect(search);

            return utilities.ok(utilities.buildResponse(selects, "Successfully retrieved list of unit"));
        } catch (Exception e) {
            log.error("Error processing cim_005 (list of unit)", e);
            return utilities.internalError();
        }
    }

    // cim_006: get all boxes
    public ResponseEntity<?> cim_006(JsonNode data) {
        try {
            String search = data.path("search").asString("");
            List<Map<String, String>> selects = boxService.getAllBoxes(search);

            return utilities.ok(utilities.buildResponse(selects, "Successfully retrieved all boxes"));
        } catch (Exception e) {
            log.error("Error processing cim_006 (all boxes)", e);
            return utilities.internalError();
        }
    }

    // cim_007: get list vault
    public ResponseEntity<?> cim_007(JsonNode data, String branchId, String roleName) {
        try {
            String search = data.path("search").asString("");
            List<Map<String, Object>> selects = stockCycleService.getVaultSelect(search, branchId, roleName);

            return utilities.ok(utilities.buildResponse(selects, "Successfully retrieved list of vault"));
        } catch (Exception e) {
            log.error("Error processing cim_007 (list of vault)", e);
            return utilities.internalError();
        }
    }

    // cim_008: get list envelope by cif for borrow
    public ResponseEntity<?> cim_008(JsonNode data) {
        try {
            String cif = data.path("customerCif").asString();
            List<Map<String, String>> selects = envelopeService.getEnvelopeByCif(cif);

            return utilities.ok(utilities.buildResponse(selects, "Successfully retrieved list of envelope"));
        } catch (Exception e) {
            log.error("Error processing cim_008 (list of envelope)", e);
            return utilities.internalError();
        }
    }

    // cim_009: get list envelope by cif for release
    public ResponseEntity<?> cim_009(JsonNode data) {
        try {
            String cif = data.path("customerCif").asString();
            List<Map<String, String>> selects = envelopeService.getEnvelopeByCifForRelease(cif);

            return utilities
                    .ok(utilities.buildResponse(selects, "Successfully retrieved list of envelope for release"));
        } catch (Exception e) {
            log.error("Error processing cim_009 (list of envelope for release)", e);
            return utilities.internalError();
        }
    }
}
