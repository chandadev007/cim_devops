package com.main.service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.main.model.Box;
import com.main.model.UserHistory;
import com.main.repository.BoxRepository;

@Service
public class BoxService {

    private static final Logger logger = LoggerFactory.getLogger(BoxService.class);
    private final BoxRepository boxRepository;

    public BoxService(BoxRepository boxRepository) {
        this.boxRepository = boxRepository;
    }

    public String boxCreate(String branchId, String unit, String vault, String capacity, String noted) {
        logger.info("Initiating box create for vault: {}, unit: {}", vault, unit);
        try {
            String result = boxRepository.boxCreate(branchId, unit, vault, capacity, noted);
            return result;
        } catch (Exception e) {
            logger.error("Error creating box for vault {}: {}", vault, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String boxUserLog(String boxId, String userId, String userName, String actionType, String comment,
            String description, String branchId, String unitCode) {
        logger.info("Initiating box user log for box: {}, user: {}, branchId: {}, unitCode: {}", boxId, userId,
                branchId, unitCode);
        try {
            String result = boxRepository.boxUserLog(boxId, userId, userName, actionType, comment, description,
                    branchId, unitCode);
            return result;
        } catch (Exception e) {
            logger.error("Error creating box user log for box {}: {}", boxId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String boxUpdate(String boxId, String vault, String capacity, String noted) {
        logger.info("Initiating box update for boxId: {}, vault: {}", boxId, vault);
        try {
            String result = boxRepository.boxUpdate(boxId, vault, capacity, noted);
            return result;
        } catch (Exception e) {
            logger.error("Error updating box for boxId {}: {}", boxId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public Box getBoxById(String boxId) {
        logger.info("Initiating get box detail for boxId: {}", boxId);
        try {
            Box box = boxRepository.getBoxById(boxId);
            return box;
        } catch (Exception e) {
            logger.error("Error getting box detail for boxId {}: {}", boxId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Box> getListBoxPage(int page, int size, String search, String status, String roleName,
            String branchId) {
        logger.info("Initiating get list of box for page: {}, size: {}", page, size);
        try {
            List<Box> result = boxRepository.getListBoxPage(page, size, search, status, roleName, branchId);
            return result;
        } catch (Exception e) {
            logger.error("Error getting list of box for page: {}, size: {}: {}", page, size, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int getListBoxPageCount(String search, String status, String roleName,
            String branchId) {
        logger.info("Initiating get list of box count for search: {}, status: {}, roleName: {}, branchId: {}", search,
                status, roleName, branchId);
        try {
            int result = boxRepository.getListBoxPageCount(search, status, roleName, branchId);
            return result;
        } catch (Exception e) {
            logger.error("Error getting list of box count for search: {}, status: {}, roleName: {}, branchId: {}: {}",
                    search, status, roleName, branchId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<UserHistory> getUserHistoriesByBoxId(String boxId) {
        logger.info("Initiating get list of user histories for boxId: {}", boxId);
        try {
            List<UserHistory> result = boxRepository.getUserHistoriesByBoxId(boxId);
            return result;
        } catch (Exception e) {
            logger.error("Error getting list of user histories for boxId {}: {}", boxId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, String>> getActiveBox(String search, String branchId, String roleName) {
        logger.info("Initiating get list of active box for search: {}, branchId: {}, roleName: {}", search,
                branchId, roleName);
        try {
            List<Map<String, String>> result = boxRepository.getActiveBox(search, branchId, roleName);
            return result;
        } catch (Exception e) {
            logger.error("Error getting list of active box for search: {}, branchId: {}, roleName: {}: {}", search,
                    branchId, roleName, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, String>> getAllBoxes(String search) {
        logger.info("Initiating get list of all boxes for search: {}", search);
        try {
            List<Map<String, String>> result = boxRepository.getAllBoxes(search);
            return result;
        } catch (Exception e) {
            logger.error("Error getting list of all boxes for search: {}: {}", search, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }
}
