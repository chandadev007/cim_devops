package com.main.service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.main.model.UserHistory;
import com.main.repository.BorrowRepository;

@Service
public class BorrowService {

    private static final Logger logger = LoggerFactory.getLogger(BorrowService.class);
    private final BorrowRepository borrowRepository;

    public BorrowService(BorrowRepository borrowRepository) {
        this.borrowRepository = borrowRepository;
    }

    public String borrowCreate(String branchId, String unit, String department, String borrowType, String borrowName,
            String borrowerCif, String purpose, String exReturnDate) {
        logger.info("Initiating borrow create for department: {}, borrowName: {}", department, borrowName);
        try {
            String result = borrowRepository.borrowCreate(branchId, unit, department, borrowType, borrowName,
                    borrowerCif, purpose, exReturnDate);
            return result;
        } catch (Exception e) {
            logger.error("Error creating borrow request for department {}: {}", department, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String borrowItem(String borrowId, String envId, String docType, String docId, String qty) {
        logger.info("Initiating borrow item for borrowId: {}, envId: {}", borrowId, envId);
        try {
            String result = borrowRepository.borrowItem(borrowId, envId, docType, docId, qty);
            return result;
        } catch (Exception e) {
            logger.error("Error creating borrow item for borrowId {}: {}", borrowId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String borrowUserLog(String borrowId, String userId, String userName, String actionType, String comment,
            String description, String branchId, String unitCode) {
        logger.info("Initiating borrow user log for borrowId: {}, userId: {}, branchId: {}, unitCode: {}", borrowId,
                userId, branchId, unitCode);
        try {
            String result = borrowRepository.borrowUserLog(borrowId, userId, userName, actionType, comment,
                    description, branchId, unitCode);
            return result;
        } catch (Exception e) {
            logger.error("Error creating borrow user log for borrowId {}: {}", borrowId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String borrowApprove(String borrowId, String phase) {
        logger.info("Initiating borrow approve for borrowId: {}, phase: {}", borrowId, phase);
        try {
            String result = borrowRepository.borrowApprove(borrowId, phase);
            return result;
        } catch (Exception e) {
            logger.error("Error approving borrow for borrowId {}: {}", borrowId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String borrowReject(String borrowId, String phase) {
        logger.info("Initiating borrow reject for borrowId: {}, phase: {}", borrowId, phase);
        try {
            String result = borrowRepository.borrowReject(borrowId, phase);
            return result;
        } catch (Exception e) {
            logger.error("Error rejecting borrow for borrowId {}: {}", borrowId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String borrowEdit(String borrowId, String branchId, String unit, String department, String borrowType,
            String borrowName, String borrowerCif, String purpose, String exReturnDate) {
        logger.info("Initiating borrow edit for borrowId: {}, department: {}", borrowId, department);
        try {
            String result = borrowRepository.borrowEdit(borrowId, branchId, unit, department, borrowType, borrowName,
                    borrowerCif, purpose, exReturnDate);
            return result;
        } catch (Exception e) {
            logger.error("Error editing borrow request for borrowId {}: {}", borrowId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String borrowItemEdit(String borrowItemId, String borrowId, String envId, String docType, String docId,
            String qty, String status) {
        logger.info("Initiating borrow item edit for borrowItemId: {}, borrowId: {}", borrowItemId, borrowId);
        try {
            String result = borrowRepository.borrowItemEdit(borrowItemId, borrowId, envId, docType, docId, qty,
                    status);
            return result;
        } catch (Exception e) {
            logger.error("Error editing borrow item for borrowItemId {}: {}", borrowItemId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public Map<String, Object> getBorrowById(String borrowId) {
        logger.info("Initiating get borrow by id for borrowId: {}", borrowId);
        try {
            return borrowRepository.getBorrowById(borrowId);
        } catch (Exception e) {
            logger.error("Error getting borrow by id for borrowId {}: {}", borrowId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getEnvelopeByBorrowId(String borrowId) {
        logger.info("Initiating get envelope by borrowId for borrowId: {}", borrowId);
        try {
            return borrowRepository.getEnvelopeByBorrowId(borrowId);
        } catch (Exception e) {
            logger.error("Error getting envelope by borrowId for borrowId {}: {}", borrowId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getCollateralDocByBorrowId(String borrowId, String envId) {
        logger.info("Initiating get collateral doc by borrowId for borrowId: {}, envId: {}", borrowId, envId);
        try {
            return borrowRepository.getCollateralDocByBorrowId(borrowId, envId);
        } catch (Exception e) {
            logger.error("Error getting collateral doc by borrowId for borrowId {}: {}", borrowId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getMortgageDocByBorrowId(String borrowId, String envId) {
        logger.info("Initiating get mortgage doc by borrowId for borrowId: {}, envId: {}", borrowId, envId);
        try {
            return borrowRepository.getMortgageDocByBorrowId(borrowId, envId);
        } catch (Exception e) {
            logger.error("Error getting mortgage doc by borrowId for borrowId {}: {}", borrowId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<UserHistory> getUserHistoriesByBorrowId(String borrowId) {
        logger.info("Initiating get user histories by borrowId for borrowId: {}", borrowId);
        try {
            return borrowRepository.getUserHistoriesByBorrowId(borrowId);
        } catch (Exception e) {
            logger.error("Error getting user histories by borrowId for borrowId {}: {}", borrowId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String borrowReturn(String borrowId) {
        logger.info("Initiating borrow return procedure for borrowId: {}", borrowId);
        try {
            String result = borrowRepository.borrowReturn(borrowId);
            return result;
        } catch (Exception e) {
            logger.error("Error executing borrow return for borrowId {}: {}", borrowId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String borrowEnvValidate(String envId, String mainId) {
        logger.info("Initiating borrow env validate for envId: {}, mainId: {}", envId, mainId);
        try {
            String result = borrowRepository.borrowEnvValidate(envId, mainId);
            return result;
        } catch (Exception e) {
            logger.error("Error validating borrow env for envId {}, mainId {}: {}", envId, mainId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }
}
