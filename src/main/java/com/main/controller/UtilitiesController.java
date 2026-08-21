package com.main.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.main.model.TemplateResponse;
import com.main.model.TemplateSelect;
import com.main.service.AppManagementGateWay;
import com.main.service.EnvelopeService;
import com.main.service.T24Service;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class UtilitiesController {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AppManagementGateWay appManagementGateWay;
    private final Utilities utilities;
    private final EnvelopeService envelopeService;
    private final T24Service t24Service;

    public UtilitiesController(AppManagementGateWay appManagementGateWay, Utilities utilities,
            EnvelopeService envelopeService, T24Service t24Service) {
        this.appManagementGateWay = appManagementGateWay;
        this.utilities = utilities;
        this.envelopeService = envelopeService;
        this.t24Service = t24Service;
    }

    // cim_001: get list staff by unit
    public ResponseEntity<?> cim_001(JsonNode data, String unitCode) {
        try {
            String searchUnit = data.has("unitCode") && data.path("unitCode") != null
                    && !data.path("unitCode").asText().isEmpty()
                            ? data.path("unitCode").asText()
                            : unitCode;

            String staffList = appManagementGateWay.getListStaffByUnit(searchUnit);
            JsonNode dataNode = objectMapper.readTree(staffList);

            String errorCode = dataNode.path("errorCode").asText("");
            if (!"0".equalsIgnoreCase(errorCode)) {
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                        .body(utilities.buildErrorJson(
                                dataNode.path("errorDetail").asText("User information retrieval failed")));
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

            TemplateResponse<List<TemplateSelect>> response = new TemplateResponse<>();
            response.setError("0");
            response.setErrorDetail("Successfully retrieved list staff by unit");
            response.setData(selects);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_002: get list mortgage type
    public ResponseEntity<?> cim_002(JsonNode data) {
        try {
            String search = data.path("search").asText("");
            List<TemplateSelect> selects = envelopeService.getMortgageType(search);

            TemplateResponse<List<TemplateSelect>> response = new TemplateResponse<>();
            response.setError("0");
            response.setErrorDetail("Successfully retrieved list mortgage type");
            response.setData(selects);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(utilities.buildErrorJson("Error Internal Server"));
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

                TemplateResponse<Map<String, Object>> response = new TemplateResponse<>();
                response.setError("0");
                response.setErrorDetail("Successfully retrieved CIF info");
                response.setData(cifAccountList);

                return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                        .body(response);
            }
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }
}
