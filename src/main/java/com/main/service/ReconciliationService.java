package com.main.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import com.main.repository.ReconciliationRepository;

@Service
public class ReconciliationService {

    private static final Logger logger = LoggerFactory.getLogger(ReconciliationService.class);
    private final ReconciliationRepository reconciliationRepository;

    public ReconciliationService(ReconciliationRepository reconciliationRepository) {
        this.reconciliationRepository = reconciliationRepository;
    }

    public String reconcileImport(String envId, String statusMatch, String collateralIdMatch, String cifMatch,
            String exposureValueMatch, String cimStatus, String t24Status,
            String cimCollateralId, String t24CollateralId,
            String cimCifNumber, String t24CifNumber,
            String cimExposureValue, String t24ExposureValue,
            String cimNameCustomer, String t24NameCustomer) {
        logger.info("Initiating reconcile import for envId: {}, cimCollateralId: {}, t24CollateralId: {}",
                envId, cimCollateralId, t24CollateralId);
        try {
            String result = reconciliationRepository.reconcileImport(envId, statusMatch, collateralIdMatch, cifMatch,
                    exposureValueMatch, cimStatus, t24Status,
                    cimCollateralId, t24CollateralId,
                    cimCifNumber, t24CifNumber,
                    cimExposureValue, t24ExposureValue,
                    cimNameCustomer, t24NameCustomer);
            return result;
        } catch (Exception e) {
            logger.error("Error executing reconcile import for envId {}: {}", envId, e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getCollateralListFromCIM() {
        try {
            List<Map<String, Object>> result = reconciliationRepository.getCollateralListFromCIM();
            return result;
        } catch (Exception e) {
            logger.error("Error executing get collateral list from cim {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> listPageReconciliation(int pgae, int size, String search, String status,
            String reconcileDate) {
        try {
            List<Map<String, Object>> result = reconciliationRepository.listPageReconciliation(pgae, size, search,
                    status, reconcileDate);
            return result;
        } catch (Exception e) {
            logger.error("Error executing list page reconciliation {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int countReconciliation(String search, String status, String reconcileDate) {
        try {
            int result = reconciliationRepository.countReconciliation(search, status, reconcileDate);
            return result;
        } catch (Exception e) {
            logger.error("Error executing count reconciliation {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public Map<String, Object> reconcileDashboard(String search, String status, String reconcileDate) {
        try {
            List<Map<String, Object>> result = reconciliationRepository.reconcileDashboard(search, status,
                    reconcileDate);
            if (result.isEmpty()) {
                return null;
            } else {
                return result.get(0);
            }
        } catch (Exception e) {
            logger.error("Error executing reconcile dashboard {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getReconcileDetailByCif(String customerCif, String reconcileDate) {
        try {
            List<Map<String, Object>> result = reconciliationRepository.getReconcileDetailByCif(customerCif,
                    reconcileDate);
            return result;
        } catch (Exception e) {
            logger.error("Error executing get reconcile detail by cif {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> borrowAlertPage(int page, int size, String userId, String branch, String unitCode,
            String roleName) {
        try {
            List<Map<String, Object>> result = reconciliationRepository.borrowAlertPage(page, size, userId, branch,
                    unitCode, roleName);
            return result;
        } catch (Exception e) {
            logger.error("Error executing borrow alert page {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int countBorrowAlert(String userId, String branch, String unitCode, String roleName) {
        try {
            int result = reconciliationRepository.countBorrowAlert(userId, branch, unitCode, roleName);
            return result;
        } catch (Exception e) {
            logger.error("Error executing count borrow alert {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getDashbaordLastAction(String branchId, String unitCode, String roleName) {
        try {
            List<Map<String, Object>> result = reconciliationRepository.getDashbaordLastAction(branchId, unitCode,
                    roleName);
            return result;
        } catch (Exception e) {
            logger.error("Error executing get dashbaord last action {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public Map<String, Object> getDashboardCount(String branchId, String unitCode, String userId, String roleName) {
        try {
            Map<String, Object> result = reconciliationRepository.getDashboardCount(branchId, unitCode,
                    userId, roleName);
            return result;
        } catch (Exception e) {
            logger.error("Error executing get dashboard count {}: {}", e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

}
