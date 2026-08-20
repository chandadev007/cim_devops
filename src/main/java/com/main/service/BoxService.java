package com.main.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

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
}
