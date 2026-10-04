package com.main.controller;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import com.main.model.Box;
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
            String vault = data.path("vault").asString();
            String capacity = data.path("capacity").asString();
            String noted = data.path("noted").asString();

            String procedureResult = boxService.boxCreate(branchId, unitCode, vault, capacity, noted);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);

            String pResult = procedureNode.path("p_result").asString();
            String outId = procedureNode.path("out_id").asString();
            if (!utilities.isSuccess(pResult) || utilities.isBlank(outId)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }

            // user log
            boxService.boxUserLog(outId, userId, userName, ACTION_CREATE_UPDATE, "", "Box Created", branchId, unitCode);

            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_201 (create box)", e);
            return utilities.internalError();
        }
    }

    // cim_202: update box
    public ResponseEntity<?> cim_202(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String boxId = data.path("boxId").asString();
            String vault = data.path("vault").asString();
            String capacity = data.path("capacity").asString();
            String noted = data.path("noted").asString();

            String procedureResult = boxService.boxUpdate(boxId, vault, capacity, noted);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);

            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure(pResult);
            }

            // user log
            boxService.boxUserLog(boxId, userId, userName, ACTION_CREATE_UPDATE, "", "Box Updated", branchId, unitCode);

            return utilities.success();
        } catch (Exception e) {
            log.error("Error processing cim_202 (update box)", e);
            return utilities.internalError();
        }
    }

    // cim_203: Box detail
    public ResponseEntity<?> cim_203(JsonNode data) {
        try {
            String boxId = data.path("boxId").asString();
            int page = data.path("pageIndex").asInt(0);
            int size = data.path("pageSize").asInt(10);

            if (utilities.isBlank(boxId)) {
                return utilities.failure("Box ID is required");
            }
            Box box = boxService.getBoxById(boxId);
            box.setEnvelopes(envelopeService.getEnvelopeByBoxId(page, size, boxId));
            box.setUserHistories(boxService.getUserHistoriesByBoxId(boxId));
            int count = envelopeService.getEnvelopeByBoxIdCount(boxId);

            TemplateResponseWithPagination<Box> response = utilities.buildPagedResponse(box, count, page, size,
                    "Success");
            return utilities.ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_203 (box detail)", e);
            return utilities.internalError();
        }
    }

    // cim_204: get list of box
    public ResponseEntity<?> cim_204(JsonNode data, String branchId, String roleName) {
        try {
            int page = data.path("pageIndex").asInt(0);
            int size = data.path("pageSize").asInt(10);
            String search = data.path("search").asString();
            String status = data.path("status").asString();

            List<Box> boxes = boxService.getListBoxPage(page, size, search, status, roleName, branchId);
            int count = boxService.getListBoxPageCount(search, status, roleName, branchId);

            TemplateResponseWithPagination<List<Box>> response = utilities.buildPagedResponse(boxes, count, page,
                    size, "Success");
            return utilities.ok(response);
        } catch (Exception e) {
            log.error("Error processing cim_204 (list boxes)", e);
            return utilities.internalError();
        }
    }
}
