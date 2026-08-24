package com.main.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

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

    public String cycleUserLog(String cycleId, String userId, String userName, String actionType, String comment,
            String description) {
        logger.info("Initiating cycle user log for cycle id: {}, user id: {}", cycleId, userId);
        try {
            String result = stockCycleRepository.cycleUserLog(cycleId, userId, userName, actionType, comment,
                    description);
            return result;
        } catch (Exception e) {
            logger.error("Error creating cycle user log for cycle id {}: {}", cycleId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }
}
