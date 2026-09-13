package com.main.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.main.model.Box;
import com.main.model.Pagination;
import com.main.model.TemplateResponseWithPagination;
import com.main.service.BoxService;
import com.main.service.EnvelopeService;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class BoxController {

    private static final Logger log = LoggerFactory.getLogger(BoxController.class);

    private static final String ACTION_CREATE_UPDATE = "CREATE/UPDATE";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Utilities utilities;
    private final BoxService boxService;
    private final EnvelopeService envelopeService;

    public BoxController(Utilities utilities, BoxService boxService, EnvelopeService envelopeService) {
        this.utilities = utilities;
        this.boxService = boxService;
        this.envelopeService = envelopeService;
    }

    // cim_201: create new box
    public ResponseEntity<?> cim_201(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String vault = data.path("vault").asText();
            String capacity = data.path("capacity").asText();
            String noted = data.path("noted").asText();

            String procedureResult = boxService.boxCreate(branchId, unitCode, vault, capacity, noted);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);

            String pResult = procedureNode.path("p_result").asText();
            String outId = procedureNode.path("out_id").asText();
            if (!isSuccess(pResult) || isBlank(outId)) {
                return failure("The process failed to execute: " + pResult);
            }

            // user log
            boxService.boxUserLog(outId, userId, userName, ACTION_CREATE_UPDATE, "", "Box Created", branchId, unitCode);

            return success();
        } catch (Exception e) {
            log.error("Error processing cim_201 (create box)", e);
            return internalError();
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
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }

            // user log
            boxService.boxUserLog(boxId, userId, userName, ACTION_CREATE_UPDATE, "", "Box Updated", branchId, unitCode);

            return success();
        } catch (Exception e) {
            log.error("Error processing cim_202 (update box)", e);
            return internalError();
        }
    }

    // cim_203: Box detail
    public ResponseEntity<?> cim_203(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String boxId = data.path("boxId").asText();
            int page = data.path("pageIndex").asInt(0);
            int size = data.path("pageSize").asInt(10);

            if (isBlank(boxId)) {
                return failure("Box ID is required");
            }
            Box box = boxService.getBoxById(boxId);
            box.setEnvelopes(envelopeService.getEnvelopeByBoxId(page, size, boxId));
            box.setUserHistories(boxService.getUserHistoriesByBoxId(boxId));
            int count = envelopeService.getEnvelopeByBoxIdCount(boxId);

            TemplateResponseWithPagination<Box> response = buildPagedResponse(box, count, page, size, "Success");
            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_203 (box detail)", e);
            return internalError();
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

            TemplateResponseWithPagination<List<Box>> response = buildPagedResponse(boxes, count, page, size,
                    "Success");
            return ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_204 (list boxes)", e);
            return internalError();
        }
    }

    private <T> TemplateResponseWithPagination<T> buildPagedResponse(T data, int count, int page, int size,
            String message) {
        int totalPages = size > 0 ? count / size : 0;
        if (size > 0 && count % size > 0) {
            totalPages++;
        }

        Pagination pagination = new Pagination();
        pagination.setTotalPages(totalPages);
        pagination.setPageIndex(page);
        pagination.setPageSize(size);
        pagination.setFirstPage(1);
        pagination.setLastPage(totalPages);
        pagination.setTotalElements(count);

        TemplateResponseWithPagination<T> response = new TemplateResponseWithPagination<>();
        response.setError("0");
        response.setErrorDetail(message);
        response.setData(data);
        response.setPageable(pagination);
        return response;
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

    private ResponseEntity<?> failure(String detail) {
        return ok(Map.of("error", "1", "errorDetail", detail == null ? "" : detail));
    }

    private ResponseEntity<?> internalError() {
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(utilities.buildErrorJson("Error Internal Server"));
    }

}
