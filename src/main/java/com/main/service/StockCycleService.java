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

}
