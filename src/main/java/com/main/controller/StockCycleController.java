package com.main.controller;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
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
            String startDate = data.path("startDate").asString();
            String endDate = data.path("endDate").asString();
            String description = data.path("description").asString();

            // cycle item validate
            if (utilities.isBlank(startDate) || utilities.isBlank(endDate)) {
                return utilities.failure("Start Date and End Date is required");
            }
            String message = "";
            JsonNode boxes = data.path("boxes");
            if (boxes != null && boxes.isArray()) {
                for (JsonNode box : boxes) {
                    String boxId = box.path("boxId").asString();

                    String result = stockCycleService.cycleBoxValidate(boxId);
                    JsonNode resultNode = objectMapper.readTree(result);
                    String pResult = resultNode.path("p_result").asString();
                    if (!utilities.isSuccess(pResult)) {
                        if (utilities.isBlank(message)) {
                            message = pResult;
                        } else {
                            message += ", " + pResult;
                        }
                    }
                }
                if (!utilities.isBlank(message)) {
                    return utilities.failure(message + " no have envelope item");
                }

                for (JsonNode box : boxes) {
                    String boxId = box.path("boxId").asString();

                    String result = stockCycleService.cycleItemValidate(boxId);
                    JsonNode resultNode = objectMapper.readTree(result);
                    String pResult = resultNode.path("p_result").asString();
                    String pOutMessage = resultNode.path("p_out_message").asString();
                    if (!utilities.isSuccess(pResult)) {
                        return utilities.failure("The process failed to execute: " + pResult);
                    } else if (pOutMessage != null && !pOutMessage.isEmpty()) {
                        return utilities.failure(pOutMessage + " are released");
                    }
                }
            } else {
                return utilities.failure("Boxes are required");
            }

            // init cycle to DB
            String procedureResult = stockCycleService.cycleCreate(branchId, unitCode, startDate, endDate, description);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            String outId = procedureNode.path("out_id").asString();
            if (!utilities.isSuccess(pResult) || utilities.isBlank(outId)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }
            // init members
            JsonNode members = data.path("members");
            if (members != null && members.isArray()) {
                for (JsonNode member : members) {
                    String memberId = member.path("memberId").asString();
                    String memberName = member.path("memberName").asString();
                    String unit = member.path("unit").asString();

                    stockCycleService.cycleMembersCreate(outId, unit, memberId, memberName);
                }
            } else {
                return utilities.failure("Member is required to select");
            }
            // init cycle boxes
            if (boxes != null) {
                for (JsonNode box : boxes) {
                    String boxId = box.path("boxId").asString();
                    stockCycleService.cycleBoxesCreate(outId, boxId);
                }
            }
            // user log
            stockCycleService.cycleUserLog(outId, userId, userName, ACTION_CREATE_UPDATE, "", "Stock Cycle Created",
                    branchId, unitCode);

            return utilities.success();
        } catch (Exception e) {
            logger.error("Error processing cim_301 (create cycle)", e);
            return utilities.internalError();
        }
    }

    // cim_302: Cycle Edit
    public ResponseEntity<?> cim_302(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String id = data.path("cycleId").asString();
            String startDate = data.path("startDate").asString();
            String endDate = data.path("endDate").asString();
            String description = data.path("description").asString();

            // cycle item validate
            String message = "";
            JsonNode boxes = data.path("boxes");
            if (boxes != null) {
                for (JsonNode box : boxes) {
                    String boxId = box.path("boxId").asString();
                    String status = box.path("status").asString();
                    String result = stockCycleService.cycleEnvEditValidate(id, boxId, status);
                    JsonNode resultNode = objectMapper.readTree(result);
                    String pResult = resultNode.path("p_result").asString();
                    if (!utilities.isSuccess(pResult)) {
                        if (utilities.isBlank(message)) {
                            message = pResult;
                        } else {
                            message += ", " + pResult;
                        }
                    }
                }
                if (!utilities.isBlank(message)) {
                    return utilities.failure("Unavle to remove, Evelope in " + message + " scaned already");
                }

                for (JsonNode box : boxes) {
                    String boxId = box.path("boxId").asString();

                    String result = stockCycleService.cycleBoxValidate(boxId);
                    JsonNode resultNode = objectMapper.readTree(result);
                    String pResult = resultNode.path("p_result").asString();
                    if (!utilities.isSuccess(pResult)) {
                        if (utilities.isBlank(message)) {
                            message = pResult;
                        } else {
                            message += ", " + pResult;
                        }
                    }
                }
                if (!utilities.isBlank(message)) {
                    return utilities.failure(message + " no have envelope items");
                }

                for (JsonNode box : boxes) {
                    String boxId = box.path("boxId").asString();
                    String result = stockCycleService.cycleItemValidate(boxId);
                    JsonNode resultNode = objectMapper.readTree(result);
                    String pResult = resultNode.path("p_result").asString();
                    String pOutMessage = resultNode.path("p_out_message").asString();

                    if (!utilities.isSuccess(pResult)) {
                        return utilities.failure("The process failed to execute: " + pResult);
                    } else if (pOutMessage != null && !pOutMessage.isEmpty()) {
                        return utilities.failure(pOutMessage + " are released");
                    }
                }
            }

            // edit cycle in DB
            String procedureResult = stockCycleService.cycleEdit(id, startDate, endDate, description);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }

            // edit members
            JsonNode members = data.path("members");
            if (members != null) {
                for (JsonNode member : members) {
                    String cycleMemberId = member.path("cycleMemberId").asString();
                    String memberId = member.path("memberId").asString();
                    String memberName = member.path("memberName").asString();
                    String unit = member.path("unit").asString();
                    String status = member.path("status").asString();

                    stockCycleService.cycleMembersEdit(id, cycleMemberId, unit, memberId, memberName, status);
                }
            }

            // edit boxes
            if (boxes != null) {
                for (JsonNode box : boxes) {
                    String cycleBoxId = box.path("cycleBoxId").asString();
                    String boxId = box.path("boxId").asString();
                    String status = box.path("status").asString();

                    stockCycleService.cycleBoxesEdit(id, cycleBoxId, boxId, status);
                }
            }

            // user log
            stockCycleService.cycleUserLog(id, userId, userName, ACTION_CREATE_UPDATE, "", "Stock Cycle Updated",
                    branchId, unitCode);

            return utilities.success();
        } catch (Exception e) {
            logger.error("Error processing cim_302 (edit cycle)", e);
            return utilities.internalError();
        }
    }

    // cim_303: Cycle Info
    public ResponseEntity<?> cim_303(JsonNode data) {
        try {
            String cycleId = data.path("cycleId").asString();
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);

            if (utilities.isBlank(cycleId))
                return utilities.failure("Cycle id is required");

            StockCycle stockCycle = stockCycleService.getCycleById(cycleId);
            stockCycle.setBoxes(stockCycleService.getCycleBoxByCycleId(page, size, cycleId));
            stockCycle.setMembers(stockCycleService.getCycleMemberByCycleId(cycleId));
            stockCycle.setUserHistories(stockCycleService.getUserHistoriesByCycleId(cycleId));
            int count = stockCycleService.countCycleBoxByCycleId(cycleId);

            TemplateResponseWithPagination<StockCycle> response = utilities.buildPagedResponse(stockCycle, count, page,
                    size, "Success");
            return utilities.ok(response);
        } catch (Exception e) {
            logger.error("Error processing cim_303 (cycle info)", e);
            return utilities.internalError();
        }
    }

    // cim_304: Cycle List
    public ResponseEntity<?> cim_304(JsonNode data, String branchId, String roleName) {
        try {
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);
            String startDate = data.path("startDate").asString();
            String endDate = data.path("endDate").asString();
            String search = data.path("search").asString();
            String status = data.path("status").asString();

            List<StockCycle> stockCycles = stockCycleService.getCyclePage(page, size, search, status, startDate,
                    endDate, roleName, branchId);
            int count = stockCycleService.countCyclePage(search, status, startDate, endDate, roleName, branchId);

            TemplateResponseWithPagination<List<StockCycle>> response = utilities.buildPagedResponse(stockCycles, count,
                    page, size, "Cycle list retrieved successfully");

            return utilities.ok(response);
        } catch (Exception e) {
            logger.error("Error processing cim_304 (cycle list)", e);
            return utilities.internalError();
        }
    }

    // cim_305: Cycle Approve
    public ResponseEntity<?> cim_305(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asString();
            String comment = data.path("comment").asString();

            if (utilities.isBlank(cycleId))
                return utilities.failure("Cycle id is required");

            String procedureResult = stockCycleService.cycleApprove(cycleId);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }

            // user log
            stockCycleService.cycleUserLog(cycleId, userId, userName, ACTION_APPROVE, comment, "Stock Cycle Approved",
                    branchId, unitCode);

            return utilities.success();
        } catch (Exception e) {
            logger.error("Error processing cim_305 (cycle approve)", e);
            return utilities.internalError();
        }
    }

    // cim_306: Cycle Reject
    public ResponseEntity<?> cim_306(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {
            String cycleId = data.path("cycleId").asString();
            String comment = data.path("comment").asString();

            if (utilities.isBlank(cycleId))
                return utilities.failure("Cycle id is required");

            String procedureResult = stockCycleService.cycleReject(cycleId);
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();
            if (!utilities.isSuccess(pResult)) {
                return utilities.failure("The process failed to execute: " + pResult);
            }

            // user log
            stockCycleService.cycleUserLog(cycleId, userId, userName, ACTION_REJECT, comment, "Stock Cycle Rejected",
                    branchId, unitCode);

            return utilities.success();
        } catch (Exception e) {
            logger.error("Error processing cim_306 (cycle reject)", e);
            return utilities.internalError();
        }
    }

    // cim_307: List envelope by box id
    public ResponseEntity<?> cim_307(JsonNode data) {
        try {
            String cycleId = data.path("cycleId").asString();
            String boxId = data.path("boxId").asString();
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);

            if (utilities.isBlank(cycleId) || utilities.isBlank(boxId))
                return utilities.failure("Cycle id and box id are required");

            List<Map<String, Object>> listEnvelopByBoxCycle = stockCycleService.getListEnvelopByBoxCycle(page, size,
                    cycleId, boxId);
            int count = stockCycleService.countListEnvelopByBoxCycle(cycleId, boxId);

            TemplateResponseWithPagination<List<Map<String, Object>>> response = utilities.buildPagedResponse(
                    listEnvelopByBoxCycle,
                    count, page, size, "List envelop by box cycle retrieved successfully");

            return utilities.ok(response);
        } catch (Exception e) {
            logger.error("Error processing cim_307 (list envelop by box id)", e);
            return utilities.internalError();
        }
    }
}
