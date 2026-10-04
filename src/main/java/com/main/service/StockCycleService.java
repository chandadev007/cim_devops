package com.main.service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.main.model.StockCycle;
import com.main.model.UserHistory;
import com.main.repository.StockCycleRepository;

@Service
public class StockCycleService {

    private static final Logger logger = LoggerFactory.getLogger(StockCycleService.class);
    private final StockCycleRepository stockCycleRepository;

    public StockCycleService(StockCycleRepository stockCycleRepository) {
        this.stockCycleRepository = stockCycleRepository;
    }

    public String cycleCreate(String branchId, String unit, String startDate, String endDate, String description) {
        logger.info("Initiating cycle create for unit: {}", unit);
        try {
            String result = stockCycleRepository.cycleCreate(branchId, unit, startDate, endDate, description);
            return result;
        } catch (Exception e) {
            logger.error("Error creating cycle for unit {}: {}", unit, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleMembersCreate(String cycleId, String unit, String memberId, String memberName) {
        logger.info("Initiating cycle members create for cycle id: {}, member id: {}", cycleId, memberId);
        try {
            String result = stockCycleRepository.cycleMembersCreate(cycleId, unit, memberId, memberName);
            return result;
        } catch (Exception e) {
            logger.error("Error creating cycle member for cycle id {}, member id {}: {}", cycleId, memberId,
                    e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleMembersEdit(String cycleId, String cycleMemberId, String unit, String memberId,
            String memberName, String status) {
        logger.info("Initiating cycle members edit for cycle id: {}, member id: {}", cycleId, memberId);
        try {
            String result = stockCycleRepository.cycleMembersEdit(cycleId, cycleMemberId, unit, memberId, memberName,
                    status);
            return result;
        } catch (Exception e) {
            logger.error("Error editing cycle member for cycle id {}, member id {}: {}", cycleId, memberId,
                    e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleBoxesCreate(String cycleId, String boxId) {
        logger.info("Initiating cycle boxes create for cycle id: {}, box id: {}", cycleId, boxId);
        try {
            String result = stockCycleRepository.cycleBoxesCreate(cycleId, boxId);
            return result;
        } catch (Exception e) {
            logger.error("Error creating cycle box for cycle id {}, box id {}: {}", cycleId, boxId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleBoxesEdit(String cycleId, String cycleBoxId, String boxId, String status) {
        logger.info("Initiating cycle boxes edit for cycle id: {}, box id: {}", cycleId, boxId);
        try {
            String result = stockCycleRepository.cycleBoxesEdit(cycleId, cycleBoxId, boxId, status);
            return result;
        } catch (Exception e) {
            logger.error("Error editing cycle box for cycle id {}, box id {}: {}", cycleId, boxId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleItemValidate(String boxId) {
        logger.info("Initiating cycle item validate for box id: {}", boxId);
        try {
            String result = stockCycleRepository.cycleItemValidate(boxId);
            return result;
        } catch (Exception e) {
            logger.error("Error validating cycle item for box id {}: {}", boxId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleBoxValidate(String boxId) {
        logger.info("Initiating cycle box validate for box id: {}", boxId);
        try {
            String result = stockCycleRepository.cycleBoxValidate(boxId);
            return result;
        } catch (Exception e) {
            logger.error("Error validating cycle box for box id {}: {}", boxId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleEnvEditValidate(String cycleId, String boxId, String status) {
        logger.info("Initiating cycle env edit validate for cycle id: {}, box id: {}, status: {}", cycleId, boxId,
                status);
        try {
            String result = stockCycleRepository.cycleEnvEditValidate(cycleId, boxId, status);
            return result;
        } catch (Exception e) {
            logger.error("Error validating cycle env edit for cycle id {}, box id {}, status {}: {}", cycleId, boxId,
                    status, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleApprove(String cycleId) {
        logger.info("Initiating cycle approve for cycle id: {}", cycleId);
        try {
            String result = stockCycleRepository.cycleApprove(cycleId);
            return result;
        } catch (Exception e) {
            logger.error("Error approving cycle for cycle id {}: {}", cycleId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleReject(String cycleId) {
        logger.info("Initiating cycle reject for cycle id: {}", cycleId);
        try {
            String result = stockCycleRepository.cycleReject(cycleId);
            return result;
        } catch (Exception e) {
            logger.error("Error rejecting cycle for cycle id {}: {}", cycleId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleSubmit(String cycleId) {
        logger.info("Initiating cycle submit for cycle id: {}", cycleId);
        try {
            String result = stockCycleRepository.cycleSubmit(cycleId);
            return result;
        } catch (Exception e) {
            logger.error("Error submitting cycle for cycle id {}: {}", cycleId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleEnvStatus(String cycleId, String boxId, String envId, String status, String comment) {
        logger.info("Initiating cycle env status for cycle id: {}, box id: {}, env id: {}, status: {}, comment: {}",
                cycleId, boxId, envId, status, comment);
        try {
            String result = stockCycleRepository.cycleEnvStatus(cycleId, boxId, envId, status, comment);
            return result;
        } catch (Exception e) {
            logger.error("Error updating cycle env status for cycle id {}, box id {}, env id {}: {}", cycleId, boxId,
                    envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleEnvUndo(String cycleId, String boxId, String envId) {
        logger.info("Initiating cycle env undo for cycle id: {}, box id: {}, env id: {}", cycleId, boxId, envId);
        try {
            String result = stockCycleRepository.cycleEnvUndo(cycleId, boxId, envId);
            return result;
        } catch (Exception e) {
            logger.error("Error updating cycle env undo for cycle id {}, box id {}, env id {}: {}", cycleId, boxId,
                    envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleUserLog(String cycleId, String userId, String userName, String actionType, String comment,
            String description, String branchId, String unitCode) {
        logger.info("Initiating cycle user log for cycle id: {}, user id: {}, branchId: {}, unitCode: {}", cycleId,
                userId, branchId, unitCode);
        try {
            String result = stockCycleRepository.cycleUserLog(cycleId, userId, userName, actionType, comment,
                    description, branchId, unitCode);
            return result;
        } catch (Exception e) {
            logger.error("Error creating cycle user log for cycle id {}: {}", cycleId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleEnvUserLog(String id, String userId, String userName, String actionType, String comment,
            String description, String branchId, String unitCode) {
        logger.info("Initiating cycle env user log for id: {}, user id: {}, branchId: {}, unitCode: {}", id,
                userId, branchId, unitCode);
        try {
            String result = stockCycleRepository.cycleEnvUserLog(id, userId, userName, actionType, comment,
                    description, branchId, unitCode);
            return result;
        } catch (Exception e) {
            logger.error("Error creating cycle env user log for id {}: {}", id, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String cycleEdit(String cycleId, String startDate, String endDate, String description) {
        logger.info("Initiating cycle edit for cycle id: {}", cycleId);
        try {
            String result = stockCycleRepository.cycleEdit(cycleId, startDate, endDate, description);
            return result;
        } catch (Exception e) {
            logger.error("Error editing cycle for cycle id {}: {}", cycleId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<StockCycle> getCyclePage(int page, int size, String search, String status, String startDate,
            String endDate, String roleName,
            String branchId) {
        logger.info(
                "Initiating get cycle page for page: {}, size: {}, search: {}, status: {}, roleName: {}, branchId: {}",
                page, size, search, status, roleName, branchId);
        try {
            return stockCycleRepository.getCyclePage(page, size, search, status, startDate, endDate, roleName,
                    branchId);
        } catch (Exception e) {
            logger.error("Error getting cycle page: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int countCyclePage(String search, String status, String startDate, String endDate, String roleName,
            String branchId) {
        logger.info("Initiating count cycle page for search: {}, status: {}, roleName: {}, branchId: {}", search,
                status, roleName, branchId);
        try {
            return stockCycleRepository.countCyclePage(search, status, startDate, endDate, roleName, branchId);
        } catch (Exception e) {
            logger.error("Error counting cycle page: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public StockCycle getCycleById(String cycleId) {
        logger.info("Initiating get cycle by id for cycle id: {}", cycleId);
        try {
            return stockCycleRepository.getCycleById(cycleId);
        } catch (Exception e) {
            logger.error("Error getting cycle by id: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<UserHistory> getUserHistoriesByCycleId(String cycleId) {
        logger.info("Initiating get user histories by cycle id for cycle id: {}", cycleId);
        try {
            return stockCycleRepository.getUserHistoriesByCycleId(cycleId);
        } catch (Exception e) {
            logger.error("Error getting user histories by cycle id: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getCycleBoxByCycleId(int page, int size, String cycleId) {
        logger.info("Initiating get cycle box by cycle id for cycle id: {}", cycleId);
        try {
            return stockCycleRepository.getCycleBoxByCycleId(page, size, cycleId);
        } catch (Exception e) {
            logger.error("Error getting cycle box by cycle id: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int countCycleBoxByCycleId(String cycleId) {
        logger.info("Initiating count cycle box by cycle id for cycle id: {}", cycleId);
        try {
            return stockCycleRepository.countCycleBoxByCycleId(cycleId);
        } catch (Exception e) {
            logger.error("Error counting cycle box by cycle id: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getCycleMemberByCycleId(String cycleId) {
        logger.info("Initiating get cycle member by cycle id for cycle id: {}", cycleId);
        try {
            return stockCycleRepository.getCycleMemberByCycleId(cycleId);
        } catch (Exception e) {
            logger.error("Error getting cycle member by cycle id: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getVaultSelect(String search, String branchCode, String roleName) {
        logger.info("Initiating get vault select for search: {}, branchCode: {}, roleName: {}", search,
                branchCode, roleName);
        try {
            return stockCycleRepository.getVaultSelect(search, branchCode, roleName);
        } catch (Exception e) {
            logger.error("Error getting vault select: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getCycleForMBPage(int page, int size, String search, String fromDate,
            String toDate, String roleName, String userId) {
        logger.info(
                "Initiating get cycle page for mb for page: {}, size: {}, search: {}, fromDate: {}, toDate: {}, roleName: {}, userId: {}",
                page, size, search, fromDate, toDate, roleName, userId);
        try {
            return stockCycleRepository.getCycleForMBPage(page, size, search, fromDate, toDate, roleName, userId);
        } catch (Exception e) {
            logger.error("Error getting cycle page for mb: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int countCycleForMBPage(String search, String fromDate, String toDate, String roleName, String userId) {
        try {
            return stockCycleRepository.countCycleForMBPage(search, fromDate, toDate, roleName, userId);
        } catch (Exception e) {
            logger.error("Error counting cycle page for mb: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public Map<String, Object> getMBDashboard(String search, String fromDate, String toDate, String roleName,
            String userId) {
        try {
            return stockCycleRepository.getMBDashboard(search, fromDate, toDate, roleName, userId);
        } catch (Exception e) {
            logger.error("Error getting mb dashboard: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getListEnvelopByBoxCycle(int page, int size, String cycleId, String boxId) {
        logger.info("Initiating get list envelop by box cycle for page: {}, size: {}, cycleId: {}, boxId: {}", page,
                size, cycleId, boxId);
        try {
            return stockCycleRepository.getListEnvelopByBoxCycle(page, size, cycleId, boxId);
        } catch (Exception e) {
            logger.error("Error getting list envelop by box cycle: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int countListEnvelopByBoxCycle(String cycleId, String boxId) {
        logger.info("Initiating count list envelop by box cycle for cycleId: {}, boxId: {}", cycleId, boxId);
        try {
            return stockCycleRepository.countListEnvelopByBoxCycle(cycleId, boxId);
        } catch (Exception e) {
            logger.error("Error counting list envelop by box cycle: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getListEnevelopeByBoxId(int page, int size, String cycleId, String boxId,
            String search) {
        try {
            return stockCycleRepository.getListEnevelopeByBoxId(page, size, cycleId, boxId, search);
        } catch (Exception e) {
            logger.error("Error list envelope in cycle box {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int countListEnevelopeByBoxId(String cycleId, String boxId, String search) {
        try {
            return stockCycleRepository.countListEnevelopeByBoxId(cycleId, boxId, search);
        } catch (Exception e) {
            logger.error("Error list envelope in cycle box count {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public Map<String, Object> getBoxByCycle(String cycleId, String boxId) {
        try {
            return stockCycleRepository.getBoxByCycle(cycleId, boxId);
        } catch (Exception e) {
            logger.error("Error get Box detail by cycle {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public Map<String, Object> getEnvelopeDetail(String cycleId, String boxId, String envId) {
        try {
            return stockCycleRepository.getEnvelopeDetail(cycleId, boxId, envId);
        } catch (Exception e) {
            logger.error("Error get Envelope detail by cycle {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public Map<String, Object> getEnvByCycleBoxEnvId(String cycleId, String boxId, String envId) {
        try {
            return stockCycleRepository.getEnvByCycleBoxEnvId(cycleId, boxId, envId);
        } catch (Exception e) {
            logger.error("Error get env by cycle, box and envId {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String getEnvelopeQR(String cycleId, String boxId, String envId) {
        try {
            return stockCycleRepository.getEnvelopeQR(cycleId, boxId, envId);
        } catch (Exception e) {
            logger.error("Error get env by cycle, box and envId {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }
}
