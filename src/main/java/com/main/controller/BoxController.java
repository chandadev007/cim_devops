package com.main.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.main.model.Box;
import com.main.model.Pagination;
import com.main.model.TemplateResponseWithPagination;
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

            String pResult = procedureNode.path("p_result").asText();
            String outId = procedureNode.path("out_id").asText();
            if (pResult == null || pResult.isEmpty() || outId == null || outId.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK)
                        .body(utilities.buildErrorJson("The process failed to execute: " + pResult));
            }

            // user log
            boxService.boxUserLog(outId, userId, userName, "CREATE/UPDATE", "", "Box Created");

            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_202: update box
    public ResponseEntity<?> cim_202(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String boxId = data.path("boxId").asText();
            String vault = data.path("vault").asText();
            String capacity = data.path("capacity").asText();
            String noted = data.path("noted").asText();

            String procedureResult = boxService.boxUpdate(boxId, vault, capacity, noted);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);

            String pResult = procedureNode.path("p_result").asText();
            if (pResult == null || pResult.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK)
                        .body(utilities.buildErrorJson("The process failed to execute: " + pResult));
            }

            // user log
            boxService.boxUserLog(boxId, userId, userName, "CREATE/UPDATE", "", "Box Updated");

            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_203: Box detail
    public ResponseEntity<?> cim_203(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String boxId = data.path("boxId").asText();
            int page = data.path("pageIndex").asInt(0);
            int size = data.path("pageSize").asInt(10);

            if (boxId == null || boxId.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK)
                        .body(utilities.buildErrorJson("Box ID is required"));
            }
            Box box = boxService.getBoxById(boxId);
            box.setEnvelopes(boxService.getEnvelopeByBoxId(page, size, boxId));
            box.setUserHistories(boxService.getUserHistoriesByBoxId(boxId));
            int count = boxService.getEnvelopeByBoxIdCount(boxId);

            Pagination pagination = new Pagination();
            int totalPages = count / size;
            if (count % size > 0) {
                totalPages++;
            }
            pagination.setTotalPages(totalPages);
            pagination.setPageIndex(page);
            pagination.setPageSize(size);
            pagination.setFirstPage(1);
            pagination.setLastPage(totalPages);
            pagination.setTotalElements(count);

            TemplateResponseWithPagination<Box> responseWithPagination = new TemplateResponseWithPagination<>();
            responseWithPagination.setError("0");
            responseWithPagination.setErrorDetail("Success");
            responseWithPagination.setData(box);
            responseWithPagination.setPageable(pagination);

            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(responseWithPagination);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_204: get list of box
    public ResponseEntity<?> cim_204(JsonNode data, String branchId, String roleName) {
        try {
            int page = data.path("pageIndex").asInt(0);
            int size = data.path("pageSize").asInt(10);
            String search = data.path("search").asText();
            String status = data.path("status").asText();

            List<Box> boxes = boxService.getListBoxPage(page, size, search, status, roleName, branchId);
            int count = boxService.getListBoxPageCount(search, status, roleName, branchId);

            Pagination pagination = new Pagination();
            int totalPages = count / size;
            if (count % size > 0) {
                totalPages++;
            }
            pagination.setTotalPages(totalPages);
            pagination.setPageIndex(page);
            pagination.setPageSize(size);
            pagination.setFirstPage(1);
            pagination.setLastPage(totalPages);
            pagination.setTotalElements(count);

            TemplateResponseWithPagination<List<Box>> response = new TemplateResponseWithPagination<>();
            response.setError("0");
            response.setErrorDetail("Success");
            response.setData(boxes);
            response.setPageable(pagination);

            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

}
