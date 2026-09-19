package com.main.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.main.model.Pagination;
import com.main.model.StockCycle;
import com.main.model.TemplateResponseWithPagination;
import com.main.service.StockCycleService;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class StockCycleController {
    private static final Logger logger = LoggerFactory.getLogger(StockCycleController.class);

    private static final String ACTION_CREATE_UPDATE = "CREATE/UPDATE";
    private static final String ACTION_APPROVE = "APPROVE";
    private static final String ACTION_REJECT = "REJECT";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Utilities utilities;
    private final StockCycleService stockCycleService;

    public StockCycleController(Utilities utilities, StockCycleService stockCycleService) {
        this.utilities = utilities;
        this.stockCycleService = stockCycleService;
    }

    // cim_301: Cycle Create
    public ResponseEntity<?> cim_301(JsonNode data, String branchId, String unitCode,
            String userId, String userName)
            throws Exception {
        try {
            String startDate = data.path("startDate").asText();
            String endDate = data.path("endDate").asText();
            String description = data.path("description").asText();

            // init cycle to DB
            String procedureResult = stockCycleService.cycleCreate(branchId, unitCode, startDate, endDate, description);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            String outId = procedureNode.path("out_id").asText();
            if (!isSuccess(pResult) || isBlank(outId)) {
                return failure("The process failed to execute: " + pResult);
            }
            // init members
            JsonNode members = data.path("members");
            if (members != null) {
                for (JsonNode member : members) {
                    String memberId = member.path("memberId").asText();
                    String memberName = member.path("memberName").asText();
                    String unit = member.path("unit").asText();

                    stockCycleService.cycleMembersCreate(outId, unit, memberId, memberName);
                }
            }
            // init cycle boxes
            JsonNode boxes = data.path("boxes");
            if (boxes != null) {
                for (JsonNode box : boxes) {
                    String boxId = box.path("boxId").asText();

                    stockCycleService.cycleBoxesCreate(outId, boxId);
                }
            }
            // user log
            stockCycleService.cycleUserLog(outId, userId, userName, ACTION_CREATE_UPDATE, "", "Stock Cycle Created",
                    branchId, unitCode);

            return success();
        } catch (Exception e) {
            logger.error("Error processing cim_301 (create cycle)", e);
            return internalError();
        }
    }

    // cim_302: Cycle Edit
    public ResponseEntity<?> cim_302(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String id = data.path("cycleId").asText();
            String startDate = data.path("startDate").asText();
            String endDate = data.path("endDate").asText();
            String description = data.path("description").asText();

            String procedureResult = stockCycleService.cycleEdit(id, startDate, endDate, description);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }

            // edit members
            JsonNode members = data.path("members");
            if (members != null) {
                for (JsonNode member : members) {
                    String cycleMemberId = member.path("cycleMemberId").asText();
                    String memberId = member.path("memberId").asText();
                    String memberName = member.path("memberName").asText();
                    String unit = member.path("unit").asText();
                    String status = member.path("status").asText();

                    stockCycleService.cycleMembersEdit(id, cycleMemberId, unit, memberId, memberName, status);
                }
            }

            // edit boxes
            JsonNode boxes = data.path("boxes");
            if (boxes != null) {
                for (JsonNode box : boxes) {
                    String cycleBoxId = box.path("cycleBoxId").asText();
                    String boxId = box.path("boxId").asText();
                    String status = box.path("status").asText();

                    stockCycleService.cycleBoxesEdit(id, cycleBoxId, boxId, status);
                }
            }

            // user log
            stockCycleService.cycleUserLog(id, userId, userName, ACTION_CREATE_UPDATE, "", "Stock Cycle Updated",
                    branchId, unitCode);

            return success();
        } catch (Exception e) {
            logger.error("Error processing cim_302 (edit cycle)", e);
            return internalError();
        }
    }

    // cim_303: Cycle Info
    public ResponseEntity<?> cim_303(JsonNode data) {
        try {
            String cycleId = data.path("cycleId").asText();
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);

            if (isBlank(cycleId))
                return failure("Cycle id is required");

            StockCycle stockCycle = stockCycleService.getCycleById(cycleId);
            stockCycle.setBoxes(stockCycleService.getCycleBoxByCycleId(page, size, cycleId));
            stockCycle.setMembers(stockCycleService.getCycleMemberByCycleId(cycleId));
            stockCycle.setUserHistories(stockCycleService.getUserHistoriesByCycleId(cycleId));
            int count = stockCycleService.countCycleBoxByCycleId(cycleId);

            TemplateResponseWithPagination<StockCycle> response = buildPagedResponse(stockCycle, count, page, size,
                    "Success");
            return ok(response);
        } catch (Exception e) {
            logger.error("Error processing cim_303 (cycle info)", e);
            return internalError();
        }
    }

    // cim_304: Cycle List
    public ResponseEntity<?> cim_304(JsonNode data, String branchId, String roleName) {
        try {
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);
            String startDate = data.path("startDate").asText();
            String endDate = data.path("endDate").asText();
            String search = data.path("search").asText();
            String status = data.path("status").asText();

            List<StockCycle> stockCycles = stockCycleService.getCyclePage(page, size, search, status, startDate,
                    endDate, roleName, branchId);
            int count = stockCycleService.countCyclePage(search, status, startDate, endDate, roleName, branchId);

            TemplateResponseWithPagination<List<StockCycle>> response = buildPagedResponse(stockCycles, count, page,
                    size, "Cycle list retrieved successfully");

            return ok(response);
        } catch (Exception e) {
            logger.error("Error processing cim_304 (cycle list)", e);
            return internalError();
        }
    }

    // cim_305: Cycle Approve
    public ResponseEntity<?> cim_305(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asText();
            String comment = data.path("comment").asText();

            if (isBlank(cycleId))
                return failure("Cycle id is required");

            String procedureResult = stockCycleService.cycleApprove(cycleId);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }

            // user log
            stockCycleService.cycleUserLog(cycleId, userId, userName, ACTION_APPROVE, comment, "Stock Cycle Approved",
                    branchId, unitCode);

            return success();
        } catch (Exception e) {
            logger.error("Error processing cim_305 (cycle approve)", e);
            return internalError();
        }
    }

    // cim_306: Cycle Reject
    public ResponseEntity<?> cim_306(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asText();
            String comment = data.path("comment").asText();

            if (isBlank(cycleId))
                return failure("Cycle id is required");

            String procedureResult = stockCycleService.cycleReject(cycleId);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asText();
            if (!isSuccess(pResult)) {
                return failure("The process failed to execute: " + pResult);
            }

            // user log
            stockCycleService.cycleUserLog(cycleId, userId, userName, ACTION_REJECT, comment, "Stock Cycle Rejected",
                    branchId, unitCode);

            return success();
        } catch (Exception e) {
            logger.error("Error processing cim_306 (cycle reject)", e);
            return internalError();
        }
    }

    // cim_307: List envelope by box id
    public ResponseEntity<?> cim_307(JsonNode data) {
        try {
            String cycleId = data.path("cycleId").asText();
            String boxId = data.path("boxId").asText();
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);

            if (isBlank(cycleId) || isBlank(boxId))
                return failure("Cycle id and box id are required");

            List<Map<String, Object>> listEnvelopByBoxCycle = stockCycleService.getListEnvelopByBoxCycle(page, size,
                    cycleId, boxId);
            int count = stockCycleService.countListEnvelopByBoxCycle(cycleId, boxId);

            TemplateResponseWithPagination<List<Map<String, Object>>> response = buildPagedResponse(
                    listEnvelopByBoxCycle,
                    count, page, size, "List envelop by box cycle retrieved successfully");

            return ok(response);
        } catch (Exception e) {
            logger.error("Error processing cim_307 (list envelop by box id)", e);
            return internalError();
        }
    }

    private <T> TemplateResponseWithPagination<T> buildPagedResponse(T data, int count,
            int page, int size, String message) {

        int totalPages = count / size;
        if (count % size > 0) {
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

    private ResponseEntity<?> failure(String detail) {
        return ok(Map.of("error", "1", "errorDetail", detail == null ? "" : detail));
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

    private ResponseEntity<?> internalError() {
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(utilities.buildErrorJson("Error Internal Server"));
    }

}
