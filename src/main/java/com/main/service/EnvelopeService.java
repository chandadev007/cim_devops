package com.main.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.main.model.Collateral;
import com.main.model.Envelope;
import com.main.model.Mortgage;
import com.main.model.TemplateSelect;
import com.main.model.UserHistory;
import com.main.repository.EnvelopeRepository;

@Service
public class EnvelopeService {

    private final EnvelopeRepository envelopeRepository;

    public EnvelopeService(EnvelopeRepository envelopeRepository) {
        this.envelopeRepository = envelopeRepository;
    }

    public String evelopeCreate(String branchId, String unit, String custCif, String custName,
            String receiveDate, String registerDate, String address) {
        try {
            String result = envelopeRepository.evelopeCreate(branchId, unit, custCif, custName, receiveDate,
                    registerDate, address);

            return result;
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String envelopeEdit(String envId, String branchId, String unit, String custCif, String custName,
            String receiveDate, String registerDate, String address) {
        try {
            String result = envelopeRepository.envelopeEdit(envId, branchId, unit, custCif, custName, receiveDate,
                    registerDate, address);

            return result;
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String mortgageCreate(String envId, String mortgageType, String mortgageRef, String qty,
            String original, String trueCopy, String copySign, String copy) {
        try {
            String result = envelopeRepository.mortgageCreate(envId, mortgageType, mortgageRef, qty,
                    original, trueCopy, copySign, copy);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String mortgageEdit(String envId, String mortgageId, String mortgageType, String mortgageRef, String qty,
            String original, String trueCopy, String copySign, String copy, String status) {
        try {
            String result = envelopeRepository.mortgageEdit(envId, mortgageId, mortgageType, mortgageRef, qty,
                    original, trueCopy, copySign, copy, status);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String collateralCreate(String envId, String collateralNo, String collateralType, String original,
            String qty, String amountValuation, String issuedDate) {
        try {
            String result = envelopeRepository.collateralCreate(envId, collateralNo, collateralType, original,
                    qty, amountValuation, issuedDate);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String collateralEdit(String envId, String collateralId, String collateralNo, String collateralType,
            String original, String qty, String amountValuation, String issuedDate, String status) {
        try {
            String result = envelopeRepository.collateralEdit(envId, collateralId, collateralNo, collateralType,
                    original, qty, amountValuation, issuedDate, status);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String envelopUserLog(String envId, String userId, String userName, String actionType, String comment) {
        try {
            String result = envelopeRepository.envelopUserLog(envId, userId, userName, actionType, comment);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String envelopeApprove(String envId, String phase, String boxId) {
        try {
            String result = envelopeRepository.envelopeApprove(envId, phase, boxId);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public String envelopeReject(String envId, String phase) {
        try {
            String result = envelopeRepository.envelopeReject(envId, phase);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public Envelope getEnvelopeById(String envId) {
        try {
            return envelopeRepository.getEnvelopeById(envId);
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Mortgage> getMortgagesByEnvId(String envId) {
        try {
            return envelopeRepository.getMortgagesByEnvId(envId);
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Collateral> getCollateralsByEnvId(String envId) {
        try {
            return envelopeRepository.getCollateralsByEnvId(envId);
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<UserHistory> getUserHistoriesByEnvId(String envId) {
        try {
            return envelopeRepository.getUserHistoriesByEnvId(envId);
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<TemplateSelect> getMortgageType(String search) {
        try {
            return envelopeRepository.getMortgageType(search);
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public List<Envelope> getEnvelopPageList(int page, int size, String search, String roleName, String status,
            String branchId, String unitCode, String userId) {
        try {
            return envelopeRepository.getEnvelopPageList(page, size, search, roleName, status,
                    branchId, unitCode, userId);
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    public int countEnvelopPageList(String search, String roleName, String status, String branchId,
            String unitCode, String userId) {
        try {
            return envelopeRepository.countEnvelopPageList(search, roleName, status, branchId, unitCode, userId);
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

}
