package com.main.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.main.service.BoxService;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class BoxController {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Utilities utilities;
    private final BoxService boxService;

    public BoxController(Utilities utilities, BoxService boxService) {
        this.utilities = utilities;
        this.boxService = boxService;
    }

    // cim_201: create new box
    public ResponseEntity<?> cim_201(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String vault = data.path("vault").asText();
            String capacity = data.path("capacity").asText();
            String noted = data.path("noted").asString();

            String procedureResult = boxService.boxCreate(branchId, unitCode, vault, capacity, noted);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);

            String pResult = procedureNode.path("result").asText();
            String outId = procedureNode.path("out_id").asText();
            if (pResult == null || pResult.isEmpty() || outId == null || outId.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK)
                        .body(utilities.buildErrorJson("The process failed to execute: " + pResult));
            }

            // user log
            boxService.boxUserLog(outId, userId, userName, "CREATE/UPDATE", "", "Box Created");

            return ResponseEntity.status(HttpStatus.OK)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }
}
