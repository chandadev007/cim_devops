package com.main.service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.main.model.Collateral;
import com.main.model.Envelope;
import com.main.model.Mortgage;
import com.main.model.TemplateSelect;
import com.main.model.UserHistory;
import com.main.repository.EnvelopeRepository;

@Service
public class EnvelopeService {

    private static final Logger logger = LoggerFactory.getLogger(EnvelopeService.class);
    private final EnvelopeRepository envelopeRepository;

    public EnvelopeService(EnvelopeRepository envelopeRepository) {
        this.envelopeRepository = envelopeRepository;
    }

    public String evelopeCreate(String branchId, String unit, String custCif, String custName,
            String receiveDate, String registerDate, String address) {
        logger.info("Initiating envelope create for customer name: {}", custName);
        try {
            String result = envelopeRepository.evelopeCreate(branchId, unit, custCif, custName, receiveDate,
                    registerDate, address);

            return result;
        } catch (Exception e) {
            logger.error("Error creating envelope for customer name {}: {}", custName, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String envelopeEdit(String envId, String branchId, String unit, String custCif, String custName,
            String receiveDate, String registerDate, String address) {
        logger.info("Initiating envelope edit for customer name: {}", custName);
        try {
            String result = envelopeRepository.envelopeEdit(envId, branchId, unit, custCif, custName, receiveDate,
                    registerDate, address);

            return result;
        } catch (Exception e) {
            logger.error("Error editing envelope for customer name {}: {}", custName, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String mortgageCreate(String envId, String mortgageType, String mortgageRef, String qty,
            String original, String trueCopy, String copySign, String copy) {
        logger.info("Initiating mortgage create for envelope id: {}", envId);
        try {
            String result = envelopeRepository.mortgageCreate(envId, mortgageType, mortgageRef, qty,
                    original, trueCopy, copySign, copy);
            return result;
        } catch (Exception e) {
            logger.error("Error creating mortgage for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String mortgageEdit(String envId, String mortgageId, String mortgageType, String mortgageRef, String qty,
            String original, String trueCopy, String copySign, String copy, String status) {
        logger.info("Initiating mortgage edit for envelope id: {}", envId);
        try {
            String result = envelopeRepository.mortgageEdit(envId, mortgageId, mortgageType, mortgageRef, qty,
                    original, trueCopy, copySign, copy, status);
            return result;
        } catch (Exception e) {
            logger.error("Error editing mortgage for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String collateralCreate(String envId, String collateralNo, String collateralType, String original,
            String qty, String amountValuation, String issuedDate, String collateralStatus) {
        return collateralCreate(envId, collateralNo, collateralType, original, qty, amountValuation, null, issuedDate,
                collateralStatus);
    }

    public String collateralCreate(String envId, String collateralNo, String collateralType, String original,
            String qty, String amountValuation, String amountValuationKhr, String issuedDate, String collateralStatus) {
        logger.info("Initiating collateral create for envelope id: {}", envId);
        try {
            String result = envelopeRepository.collateralCreate(envId, collateralNo, collateralType, original,
                    qty, amountValuation, amountValuationKhr, issuedDate, collateralStatus);
            return result;
        } catch (Exception e) {
            logger.error("Error creating collateral for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String collateralEdit(String envId, String collateralId, String collateralNo, String collateralType,
            String original, String qty, String amountValuation, String amountValuationKhr, String issuedDate,
            String collateralStatus, String status) {
        logger.info("Initiating collateral edit for envelope id: {}", envId);
        try {
            String result = envelopeRepository.collateralEdit(envId, collateralId, collateralNo, collateralType,
                    original, qty, amountValuation, amountValuationKhr, issuedDate, collateralStatus, status);
            return result;
        } catch (Exception e) {
            logger.error("Error editing collateral for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String envelopUserLog(String envId, String userId, String userName, String actionType, String comment,
            String branchId, String unitCode) {
        logger.info("Initiating user log for envelope id: {}, user id: {}, branchId: {}, unitCode: {}", envId, userId,
                branchId, unitCode);
        try {
            String result = envelopeRepository.envelopUserLog(envId, userId, userName, actionType, comment, branchId,
                    unitCode);
            return result;
        } catch (Exception e) {
            logger.error("Error creating user log for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String envelopeApprove(String envId, String phase, String boxId, String receiptSheet) {
        logger.info("Initiating envelope approve for envelope id: {}", envId);
        try {
            String result = envelopeRepository.envelopeApprove(envId, phase, boxId, receiptSheet);
            return result;
        } catch (Exception e) {
            logger.error("Error approving envelope for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String envelopeReject(String envId, String phase) {
        logger.info("Initiating envelope reject for envelope id: {}", envId);
        try {
            String result = envelopeRepository.envelopeReject(envId, phase);
            return result;
        } catch (Exception e) {
            logger.error("Error rejecting envelope for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String updateCollateralNo(String envId, String collateralId, String collateralNo) {
        logger.info("Initiating update collateral No for envelope id: {}", envId);
        try {
            String result = envelopeRepository.updateCollateralNo(envId, collateralId, collateralNo);
            return result;
        } catch (Exception e) {
            logger.error("Error updating collateral No for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String collateralValidation(String collateralNo) {
        logger.info("Initiating collateral validation for collateral number: {}", collateralNo);
        try {
            String result = envelopeRepository.collateralValidation(collateralNo);
            return result;
        } catch (Exception e) {
            logger.error("Error validating collateral for collateral number {}: {}", collateralNo, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String collateralExist(String envId) {
        logger.info("Initiating collateral exist for envelope id: {}", envId);
        try {
            String result = envelopeRepository.collateralExist(envId);
            return result;
        } catch (Exception e) {
            logger.error("Error collateral exist for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String envelopeCheckBox(String envId, String boxId) {
        logger.info("Initiating envelope check box for envelope id: {}, box id: {}", envId, boxId);
        try {
            String result = envelopeRepository.envelopeCheckBox(envId, boxId);
            return result;
        } catch (Exception e) {
            logger.error("Error envelope check box for envelope id {}, box id {}: {}", envId, boxId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public Envelope getEnvelopeById(String envId) {
        logger.info("Initiating get envelope by id for envelope id: {}", envId);
        try {
            return envelopeRepository.getEnvelopeById(envId);
        } catch (Exception e) {
            logger.error("Error getting envelope by id for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Envelope> getEnvelopeByEnvNo(String envNo) {
        logger.info("Initiating get envelope by envNo for envNo: {}", envNo);
        try {
            return envelopeRepository.getEnvelopeByEnvNo(envNo);
        } catch (Exception e) {
            logger.error("Error getting envelope by envNo for envNo {}: {}", envNo, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Mortgage> getMortgagesByEnvId(String envId) {
        logger.info("Initiating get mortgages by id for envelope id: {}", envId);
        try {
            return envelopeRepository.getMortgagesByEnvId(envId);
        } catch (Exception e) {
            logger.error("Error getting mortgages by id for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Collateral> getCollateralsByEnvId(String envId) {
        logger.info("Initiating get collaterals by id for envelope id: {}", envId);
        try {
            return envelopeRepository.getCollateralsByEnvId(envId);
        } catch (Exception e) {
            logger.error("Error getting collaterals by id for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<UserHistory> getUserHistoriesByEnvId(String envId) {
        logger.info("Initiating get user histories by id for envelope id: {}", envId);
        try {
            return envelopeRepository.getUserHistoriesByEnvId(envId);
        } catch (Exception e) {
            logger.error("Error getting user histories by id for envelope id {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<TemplateSelect> getMortgageType(String search) {
        logger.info("Initiating get mortgage type for search: {}", search);
        try {
            return envelopeRepository.getMortgageType(search);
        } catch (Exception e) {
            logger.error("Error getting mortgage type for search {}: {}", search, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getEnvelopPageList(int page, int size, String search, String status,
            String roleName,
            String type, String branchId, String unitCode, String userId) {
        logger.info("Initiating get envelop page list for search: {}", search);
        try {
            return envelopeRepository.getEnvelopPageList(page, size, search, status, roleName, type,
                    branchId, unitCode, userId);
        } catch (Exception e) {
            logger.error("Error getting envelop page list for search {}: {}", search, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int countEnvelopPageList(String search, String status, String roleName, String type, String branchId,
            String unitCode, String userId) {
        logger.info("Initiating count envelop page list for search: {}", search);
        try {
            return envelopeRepository.countEnvelopPageList(search, status, roleName, type, branchId, unitCode, userId);
        } catch (Exception e) {
            logger.error("Error counting envelop page list for search {}: {}", search, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getEnvelopeListMyRequests(int page, int size, String search, String roleName,
            String type,
            String status, String branchId,
            String unitCode, String userId) {
        logger.info("Initiating get envelope list my requests for search: {}", search);
        try {
            return envelopeRepository.getEnvelopeListMyRequests(page, size, search, roleName, type,
                    status, branchId, unitCode, userId);
        } catch (Exception e) {
            logger.error("Error getting envelope list my requests for search {}: {}", search, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int countEnvelopeListMyRequests(String search, String roleName, String type,
            String status, String branchId,
            String unitCode, String userId) {
        logger.info("Initiating count envelope list my requests for search: {}", search);
        try {
            return envelopeRepository.countEnvelopeListMyRequests(search, roleName, type, status, branchId,
                    unitCode, userId);
        } catch (Exception e) {
            logger.error("Error counting envelope list my requests for search {}: {}", search, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getApprovalEnvelope(int page, int size, String search, String type,
            String roleName,
            String branchId,
            String unitCode, String userId) {
        logger.info("Initiating get approval envelope for: {}", userId);
        try {
            return envelopeRepository.getApprovalEnvelope(page, size, search, type, roleName, branchId,
                    unitCode, userId);
        } catch (Exception e) {
            logger.error("Error getting approval envelope for {}: {}", userId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int countApprovalEnvelope(String search, String type, String roleName, String branchId, String unitCode,
            String userId) {
        logger.info("Initiating count approval envelope for: {}", userId);
        try {
            return envelopeRepository.countApprovalEnvelope(search, type, roleName, branchId, unitCode,
                    userId);
        } catch (Exception e) {
            logger.error("Error count approval envelope for {}: {}", userId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Envelope> getEnvelopeByBoxId(int page, int size, String boxId) {
        logger.info("Initiating get list of envelope for page: {}, size: {}", page, size);
        try {
            List<Envelope> result = envelopeRepository.getEnvelopeByBoxId(page, size, boxId);
            return result;
        } catch (Exception e) {
            logger.error("Error getting list of envelope for page: {}, size: {}: {}", page, size, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int getEnvelopeByBoxIdCount(String boxId) {
        logger.info("Initiating get list of envelope count for boxId: {}", boxId);
        try {
            int result = envelopeRepository.getEnvelopeByBoxIdCount(boxId);
            return result;
        } catch (Exception e) {
            logger.error("Error getting list of envelope count for boxId {}: {}", boxId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, String>> getUnitSelect(String search) {
        try {
            return envelopeRepository.getUnitSelect(search);
        } catch (Exception e) {
            logger.error("Error getting list of unit for search {}: {}", search, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, String>> getEnvelopeByCif(String cif) {
        try {
            return envelopeRepository.getEnvelopeByCif(cif);
        } catch (Exception e) {
            logger.error("Error getting list of envelope for cif {}: {}", cif, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, String>> getEnvelopeByCifForRelease(String cif) {
        try {
            return envelopeRepository.getEnvelopeByCifForRelease(cif);
        } catch (Exception e) {
            logger.error("Error getting list of envelope for cif {}: {}", cif, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }
}
