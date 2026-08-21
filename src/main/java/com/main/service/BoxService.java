package com.main.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.main.model.Box;
import com.main.model.Envelope;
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
            String description) {
        logger.info("Initiating box user log for box: {}, user: {}", boxId, userId);
        try {
            String result = boxRepository.boxUserLog(boxId, userId, userName, actionType, comment, description);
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

    public List<Envelope> getEnvelopeByBoxId(int page, int size, String boxId) {
        logger.info("Initiating get list of envelope for page: {}, size: {}", page, size);
        try {
            List<Envelope> result = boxRepository.getEnvelopeByBoxId(page, size, boxId);
            return result;
        } catch (Exception e) {
            logger.error("Error getting list of envelope for page: {}, size: {}: {}", page, size, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int getEnvelopeByBoxIdCount(String boxId) {
        logger.info("Initiating get list of envelope count for boxId: {}", boxId);
        try {
            int result = boxRepository.getEnvelopeByBoxIdCount(boxId);
            return result;
        } catch (Exception e) {
            logger.error("Error getting list of envelope count for boxId {}: {}", boxId, e.getMessage());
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
}
