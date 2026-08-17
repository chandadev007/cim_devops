package com.main.model;

public class Collateral {
    public String collateralId;
    public String collateralNo;
    public String collateralType;
    public String original;
    public String qty;
    public String amountValuation;
    public String issuedDate;
    public String status;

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

}
