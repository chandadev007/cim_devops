package com.main.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.main.model.TemplateResponse;
import com.main.model.TemplateSelect;
import com.main.service.AppManagementGateWay;
import com.main.service.EnvelopeService;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class UtilitiesController {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AppManagementGateWay appManagementGateWay;
    private final Utilities utilities;
    private final EnvelopeService envelopeService;

    public UtilitiesController(AppManagementGateWay appManagementGateWay, Utilities utilities,
            EnvelopeService envelopeService) {
        this.appManagementGateWay = appManagementGateWay;
        this.utilities = utilities;
        this.envelopeService = envelopeService;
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
                return ResponseEntity.status(HttpStatus.OK)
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
            return ResponseEntity.status(HttpStatus.OK)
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
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }
}
