package com.main.model;

public class Collateral {
    private String collateralId;
    private String collateralNo;
    private String collateralType;
    private String original;
    private String qty;
    private String amountValuation;
    private String amountValuationKhr;
    private String issuedDate;
    private String collStatus;
    private String status;
    private String t24CollateralId;

    public String getAmountValuationKhr() {
        return amountValuationKhr;
    }

    public void setAmountValuationKhr(String amountValuationKhr) {
        this.amountValuationKhr = amountValuationKhr;
    }

    public String getT24CollateralId() {
        return t24CollateralId;
    }

    public void setT24CollateralId(String t24CollateralId) {
        this.t24CollateralId = t24CollateralId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCollateralId() {
        return collateralId;
    }

    public void setCollateralId(String collateralId) {
        this.collateralId = collateralId;
    }

    public String getCollateralNo() {
        return collateralNo;
    }

    public void setCollateralNo(String collateralNo) {
        this.collateralNo = collateralNo;
    }

    public String getCollateralType() {
        return collateralType;
    }

    public void setCollateralType(String collateralType) {
        this.collateralType = collateralType;
    }

    public String getOriginal() {
        return original;
    }

    public void setOriginal(String original) {
        this.original = original;
    }

    public String getQty() {
        return qty;
    }

    public void setQty(String qty) {
        this.qty = qty;
    }

    public String getAmountValuation() {
        return amountValuation;
    }

    public void setAmountValuation(String amountValuation) {
        this.amountValuation = amountValuation;
    }

    public String getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(String issuedDate) {
        this.issuedDate = issuedDate;
    }

    public String getCollStatus() {
        return collStatus;
    }

    public void setCollStatus(String collStatus) {
        this.collStatus = collStatus;
    }

}
