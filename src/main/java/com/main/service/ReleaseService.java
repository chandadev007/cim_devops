package com.main.service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.main.model.UserHistory;
import com.main.repository.ReleaseRepository;

@Service
public class ReleaseService {

    private static final Logger logger = LoggerFactory.getLogger(ReleaseService.class);
    private final ReleaseRepository releaseRepository;

    public ReleaseService(ReleaseRepository releaseRepository) {
        this.releaseRepository = releaseRepository;
    }

    public String releaseCreate(String branchId, String unit, String reason, String releaseDate, String customerCif,
            String releaseType) {
        logger.info("Initiating release create for branchId: {}, unit: {}, customerCif: {}, releaseType: {}", branchId,
                unit, customerCif, releaseType);
        try {
            String result = releaseRepository.releaseCreate(branchId, unit, reason, releaseDate, customerCif,
                    releaseType);
            return result;
        } catch (Exception e) {
            logger.error("Error creating release for branchId {}, customerCif {}: {}", branchId, customerCif,
                    e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String releaseEdit(String releaseId, String branchId, String unit, String reason, String releaseDate,
            String customerCif, String releaseType) {
        logger.info(
                "Initiating release edit for releaseId: {}, branchId: {}, unit: {}, customerCif: {}, releaseType: {}",
                releaseId, branchId, unit, customerCif, releaseType);
        try {
            String result = releaseRepository.releaseEdit(releaseId, branchId, unit, reason, releaseDate,
                    customerCif, releaseType);
            return result;
        } catch (Exception e) {
            logger.error("Error editing release for releaseId {}: {}", releaseId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String releaseApprove(String releaseId, String phase) {
        logger.info("Initiating release approve for releaseId: {}, phase: {}", releaseId, phase);
        try {
            String result = releaseRepository.releaseApprove(releaseId, phase);
            return result;
        } catch (Exception e) {
            logger.error("Error approving release for releaseId {}: {}", releaseId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String releaseReject(String releaseId, String phase) {
        logger.info("Initiating release reject for releaseId: {}, phase: {}", releaseId, phase);
        try {
            String result = releaseRepository.releaseReject(releaseId, phase);
            return result;
        } catch (Exception e) {
            logger.error("Error rejecting release for releaseId {}: {}", releaseId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String releaseUserLog(String releaseId, String userId, String userName, String actionType, String comment,
            String description, String branchId, String unitCode) {
        logger.info("Initiating release user log for releaseId: {}, userId: {}, branchId: {}, unitCode: {}", releaseId,
                userId, branchId, unitCode);
        try {
            String result = releaseRepository.releaseUserLog(releaseId, userId, userName, actionType, comment,
                    description, branchId, unitCode);
            return result;
        } catch (Exception e) {
            logger.error("Error creating release user log for releaseId {}: {}", releaseId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String releaseItem(String releaseId, String envId, String docType, String docId, String qty) {
        logger.info("Initiating release item for releaseId: {}, envId: {}", releaseId, envId);
        try {
            String result = releaseRepository.releaseItem(releaseId, envId, docType, docId, qty);
            return result;
        } catch (Exception e) {
            logger.error("Error creating release item for releaseId {}: {}", releaseId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String releaseItem(String releaseId, String envId, String docType, String docId) {
        return releaseItem(releaseId, envId, docType, docId, "");
    }

    public String releaseItemEdit(String releaseItemId, String releaseId, String envId, String docType, String docId,
            String qty, String status) {
        logger.info("Initiating release item edit for releaseItemId: {}, releaseId: {}, envId: {}", releaseItemId,
                releaseId, envId);
        try {
            String result = releaseRepository.releaseItemEdit(releaseItemId, releaseId, envId, docType, docId, qty,
                    status);
            return result;
        } catch (Exception e) {
            logger.error("Error editing release item for releaseItemId {}: {}", releaseItemId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String releaseItemEdit(String releaseItemId, String releaseId, String envId, String docType, String docId,
            String status) {
        return releaseItemEdit(releaseItemId, releaseId, envId, docType, docId, "", status);
    }

    public List<UserHistory> getUserHistoriesByReleaseId(String releaseId) {
        logger.info("Fetching user histories for releaseId: {}", releaseId);
        try {
            return releaseRepository.getUserHistoriesByReleaseId(releaseId);
        } catch (Exception e) {
            logger.error("Error fetching user histories for releaseId {}: {}", releaseId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public Map<String, Object> getReleaseDetailsById(String releaseId) {
        logger.info("Fetching release details for releaseId: {}", releaseId);
        try {
            return releaseRepository.getReleaseDetailsById(releaseId);
        } catch (Exception e) {
            logger.error("Error fetching release details for releaseId {}: {}", releaseId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getEnvelopesByReleaseId(String releaseId) {
        logger.info("Fetching envelopes for releaseId: {}", releaseId);
        try {
            return releaseRepository.getEnvelopesByReleaseId(releaseId);
        } catch (Exception e) {
            logger.error("Error fetching envelopes for releaseId {}: {}", releaseId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getMortgageDocsByReleaseId(String releaseId, String envId) {
        logger.info("Fetching mortgage docs for releaseId: {}, envId: {}", releaseId, envId);
        try {
            return releaseRepository.getMortgageDocsByReleaseId(releaseId, envId);
        } catch (Exception e) {
            logger.error("Error fetching mortgage docs for releaseId {}: {}", releaseId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getCollateralDocsByReleaseId(String releaseId, String envId) {
        logger.info("Fetching collateral docs for releaseId: {}, envId: {}", releaseId, envId);
        try {
            return releaseRepository.getCollateralDocsByReleaseId(releaseId, envId);
        } catch (Exception e) {
            logger.error("Error fetching collateral docs for releaseId {}: {}", releaseId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }
}
