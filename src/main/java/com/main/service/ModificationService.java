package com.main.service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.main.model.UserHistory;
import com.main.repository.ModificationRepository;

@Service
public class ModificationService {

    private static final Logger logger = LoggerFactory.getLogger(ModificationService.class);
    private final ModificationRepository modificationRepository;

    public ModificationService(ModificationRepository modificationRepository) {
        this.modificationRepository = modificationRepository;
    }

    public String modificationCreate(String branchId, String unitCode, String envId, String receiptSheet, String boxId,
            String customerCif,
            String customerName, String receiveDate, String registerDate, String address,
            String modifyBy, String modifyDepartment, String reason) {
        logger.info(
                "Initiating modification create for branchId: {}, unitCode: {}, envId: {}, customerCif: {}, modifyBy: {}",
                branchId, unitCode, envId, customerCif, modifyBy);
        try {
            String result = modificationRepository.modificationCreate(branchId, unitCode, envId, receiptSheet, boxId,
                    customerCif,
                    customerName, receiveDate, registerDate, address, modifyBy, modifyDepartment, reason);
            return result;
        } catch (Exception e) {
            logger.error("Error creating modification for envId {}, customerCif {}: {}", envId, customerCif,
                    e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String modificationCreate(String envId, String receiptSheet, String boxId, String customerCif,
            String customerName, String receiveDate, String registerDate, String address,
            String modifyBy, String modifyDepartment, String reason) {
        return modificationCreate(null, null, envId, receiptSheet, boxId, customerCif, customerName, receiveDate,
                registerDate, address, modifyBy, modifyDepartment, reason);
    }

    public String modificationEdit(String modifyId, String envId, String receiptSheet, String boxId,
            String customerCif, String customerName, String receiveDate, String registerDate,
            String address, String modifyBy, String modifyDepartment, String reason) {
        logger.info("Initiating modification edit for modifyId: {}, envId: {}, customerCif: {}", modifyId,
                envId, customerCif);
        try {
            String result = modificationRepository.modificationEdit(modifyId, envId, receiptSheet, boxId,
                    customerCif, customerName, receiveDate, registerDate, address, modifyBy, modifyDepartment, reason);
            return result;
        } catch (Exception e) {
            logger.error("Error editing modification for modifyId {}: {}", modifyId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String modificationApprove(String modifyId, String phase, String boxId, String receiptSheet) {
        logger.info("Initiating modification approve for modifyId: {}, phase: {}, boxId: {}, receiptSheet: {}",
                modifyId, phase, boxId, receiptSheet);
        try {
            String result = modificationRepository.modificationApprove(modifyId, phase, boxId, receiptSheet);
            return result;
        } catch (Exception e) {
            logger.error("Error approving modification for modifyId {}: {}", modifyId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String modificationReject(String modifyId, String phase) {
        logger.info("Initiating modification reject for modifyId: {}, phase: {}", modifyId, phase);
        try {
            String result = modificationRepository.modificationReject(modifyId, phase);
            return result;
        } catch (Exception e) {
            logger.error("Error rejecting modification for modifyId {}: {}", modifyId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String mortgageModificationCreate(String modifyId, String envId, String mortgageId,
            String mortgageType, String mortgageRef, String qty, String original,
            String trueCopy, String copySign, String copy) {
        logger.info("Initiating mortgage modification create for modifyId: {}, envId: {}, mortgageId: {}",
                modifyId, envId, mortgageId);
        try {
            String result = modificationRepository.mortgageModificationCreate(modifyId, envId, mortgageId,
                    mortgageType, mortgageRef, qty, original, trueCopy, copySign, copy);
            return result;
        } catch (Exception e) {
            logger.error("Error creating mortgage modification for modifyId {}, mortgageId {}: {}",
                    modifyId, mortgageId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String mortgageModificationEdit(String mortgageModId, String modifyId, String envId, String mortgageId,
            String mortgageType, String mortgageRef, String qty, String original,
            String trueCopy, String copySign, String copy, String status) {
        logger.info("Initiating mortgage modification edit for mortgageModId: {}, modifyId: {}, envId: {}",
                mortgageModId, modifyId, envId);
        try {
            String result = modificationRepository.mortgageModificationEdit(mortgageModId, modifyId, envId,
                    mortgageId, mortgageType, mortgageRef, qty, original, trueCopy, copySign, copy, status);
            return result;
        } catch (Exception e) {
            logger.error("Error editing mortgage modification for mortgageModId {}: {}", mortgageModId,
                    e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String modificationUserLog(String modifyId, String userId, String userName, String actionType,
            String comment, String description, String branchId, String unitCode) {
        logger.info("Initiating modification user log for modifyId: {}, userId: {}, branchId: {}, unitCode: {}",
                modifyId, userId, branchId, unitCode);
        try {
            String result = modificationRepository.modificationUserLog(modifyId, userId, userName, actionType,
                    comment, description, branchId, unitCode);
            return result;
        } catch (Exception e) {
            logger.error("Error creating modification user log for modifyId {}: {}", modifyId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String collateralModificationCreate(String modifyId, String envId, String collateralId,
            String collateralNo, String collateralType, String original, String qty,
            String amountValuation, String amountValuationKhr, String issuedDate, String collateralStatus,
            String t24CollateralId) {
        logger.info("Initiating collateral modification create for modifyId: {}, envId: {}, collateralId: {}",
                modifyId, envId, collateralId);
        try {
            String result = modificationRepository.collateralModificationCreate(modifyId, envId, collateralId,
                    collateralNo, collateralType, original, qty, amountValuation, amountValuationKhr, issuedDate,
                    collateralStatus,
                    t24CollateralId);
            return result;
        } catch (Exception e) {
            logger.error("Error creating collateral modification for modifyId {}, collateralId {}",
                    modifyId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String collateralModificationCreate(String modifyId, String envId, String collateralId,
            String collateralNo, String collateralType, String original, String qty,
            String amountValuation, String issuedDate, String collateralStatus, String t24CollateralId) {
        return collateralModificationCreate(modifyId, envId, collateralId, collateralNo, collateralType, original, qty,
                amountValuation, null, issuedDate, collateralStatus, t24CollateralId);
    }

    public String collateralModificationEdit(String collateralModId, String modifyId, String envId, String collateralId,
            String collateralNo, String collateralType, String original, String qty,
            String amountValuation, String amountValuationKhr, String issuedDate, String collateralStatus,
            String t24CollateralId, String status) {
        logger.info("Initiating collateral modification edit for collateralModId: {}, modifyId: {}, envId: {}",
                collateralModId, modifyId, envId);
        try {
            String result = modificationRepository.collateralModificationEdit(collateralModId, modifyId, envId,
                    collateralId, collateralNo, collateralType, original, qty, amountValuation, amountValuationKhr,
                    issuedDate, collateralStatus, t24CollateralId, status);

            return result;
        } catch (Exception e) {
            logger.error("Error editing collateral modification for collateralModId {}: {}", collateralModId,
                    e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String collateralModificationEdit(String collateralModId, String modifyId, String envId, String collateralId,
            String collateralNo, String collateralType, String original, String qty,
            String amountValuation, String issuedDate, String collateralStatus, String t24CollateralId, String status) {
        return collateralModificationEdit(collateralModId, modifyId, envId, collateralId, collateralNo, collateralType,
                original, qty, amountValuation, null, issuedDate, collateralStatus, t24CollateralId, status);
    }

    public String collateralModificationUpdateNo(String modifyId, String collateralId, String collateralNo) {
        logger.info(
                "Initiating collateral modification update no for modifyId: {}",
                modifyId);
        try {
            String result = modificationRepository.collateralModificationUpdateNo(modifyId, collateralId, collateralNo);
            return result;
        } catch (Exception e) {
            logger.error("Error updating collateral modification no for modifyId {}, collateralId {}: {}",
                    modifyId, collateralId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String collateralModificationValidation(String modifyId, String collateralId, String collateralNo) {
        logger.info(
                "Initiating collateral modification validation for modifyId: {}, collateralId: {}, collateralNo: {}",
                modifyId, collateralId, collateralNo);
        try {
            String result = modificationRepository.collateralModificationValidation(modifyId, collateralId,
                    collateralNo);
            return result;
        } catch (Exception e) {
            logger.error("Error validating collateral modification for modifyId {}, collateralId {}: {}",
                    modifyId, collateralId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public Map<String, Object> getModificationById(String modifyId) {
        logger.info("Fetching modification for modifyId: {}", modifyId);
        try {
            Map<String, Object> modification = modificationRepository.getModificationById(modifyId);
            return modification;
        } catch (Exception e) {
            logger.error("Error fetching modification for modifyId {}: {}", modifyId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getMortgageModificationByModifyId(String modifyId) {
        logger.info("Fetching mortgage modifications for modifyId: {}", modifyId);
        try {
            List<Map<String, Object>> mortgages = modificationRepository.getMortgageModificationByModifyId(modifyId);
            return mortgages;
        } catch (Exception e) {
            logger.error("Error fetching mortgage modifications for modifyId {}: {}", modifyId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getCollateralModificationByModifyId(String modifyId) {
        logger.info("Fetching collateral modifications for modifyId: {}", modifyId);
        try {
            List<Map<String, Object>> collaterals = modificationRepository
                    .getCollateralModificationByModifyId(modifyId);
            return collaterals;
        } catch (Exception e) {
            logger.error("Error fetching collateral modifications for modifyId {}: {}", modifyId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<UserHistory> getUserHistoriesByModifyId(String modifyId) {
        logger.info("Fetching user histories for modifyId: {}", modifyId);
        try {
            List<UserHistory> userHistories = modificationRepository.getUserHistoriesByModifyId(modifyId);
            return userHistories;
        } catch (Exception e) {
            logger.error("Error fetching user histories for modifyId {}: {}", modifyId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String modEnvValidate(String envId) {
        logger.info("Initiating mod env validate for envId: {}", envId);
        try {
            String result = modificationRepository.modEnvValidate(envId);
            return result;
        } catch (Exception e) {
            logger.error("Error validating mod env for envId {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String modificationEnvValidate(String envId) {
        return modEnvValidate(envId);
    }

    public String modEnvItemValidate(String itemType, String itemId) {
        logger.info("Initiating mod env item validate for itemType: {}, itemId: {}", itemType, itemId);
        try {
            String result = modificationRepository.modEnvItemValidate(itemType, itemId);
            return result;
        } catch (Exception e) {
            logger.error("Error validating mod env item for itemType {}, itemId {}: {}", itemType, itemId,
                    e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String modificationEnvItemValidate(String itemType, String itemId) {
        return modEnvItemValidate(itemType, itemId);
    }

    public String modItemRemoveable(String itemList, String itemType, String envId) {
        logger.info("Initiating mod item removeable for itemList: {}, itemType: {}, envId: {}", itemList, itemType,
                envId);
        try {
            String result = modificationRepository.modItemRemoveable(itemList, itemType, envId);
            return result;
        } catch (Exception e) {
            logger.error("Error validating mod item removeable for itemList {}, itemType {}, envId {}: {}",
                    itemList, itemType, envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String modificationItemRemoveable(String itemList, String itemType, String envId) {
        return modItemRemoveable(itemList, itemType, envId);
    }
}

