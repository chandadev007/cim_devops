package com.main.model;

public class Mortgage {
    public String mortgageId;
    public String mortgageType;
    public String mortgageRef;
    public String qty;
    public String original;
    public String trueCopy;
    public String copySign;
    public String copy;
    public String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMortgageId() {
        return mortgageId;
    }

    public void setMortgageId(String mortgageId) {
        this.mortgageId = mortgageId;
    }

    public String getMortgageType() {
        return mortgageType;
    }

    public void setMortgageType(String mortgageType) {
        this.mortgageType = mortgageType;
    }

    public String getMortgageRef() {
        return mortgageRef;
    }

    public void setMortgageRef(String mortgageRef) {
        this.mortgageRef = mortgageRef;
    }

    public String getQty() {
        return qty;
    }

    public void setQty(String qty) {
        this.qty = qty;
    }

    public String getOriginal() {
        return original;
    }

    public void setOriginal(String original) {
        this.original = original;
    }

    public String getTrueCopy() {
        return trueCopy;
    }

    public void setTrueCopy(String trueCopy) {
        this.trueCopy = trueCopy;
    }

    public String getCopySign() {
        return copySign;
    }

    public void setCopySign(String copySign) {
        this.copySign = copySign;
    }

    public String getCopy() {
        return copy;
    }

    public void setCopy(String copy) {
        this.copy = copy;
    }

}
