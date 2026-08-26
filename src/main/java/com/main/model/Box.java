package com.main.model;

import java.util.List;

public class Box {
    private String boxId;
    private String boxNo;
    private String branchId;
    private String branchName;
    private String vault;
    private String noted;
    private String qrContent;
    private String capacity;
    private String stored;
    private String free;
    private String freePercent;
    private String status;

    private List<Envelope> envelopes;
    private List<UserHistory> userHistories;

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getFreePercent() {
        if (isBlank(capacity) || capacity.equals("0")) {
            return null;
        }

        double capa = Double.parseDouble(this.capacity);
        double stor = Double.parseDouble(this.stored);
        double free = capa - stor;
        this.freePercent = String.valueOf((free / capa) * 100);
        return freePercent;
    }

    private boolean isBlank(String s) {
        return s == null || s.isEmpty();
    }

    public void setFreePercent(String freePercent) {
        this.freePercent = freePercent;
    }

    public String getBoxId() {
        return boxId;
    }

    public void setBoxId(String boxId) {
        this.boxId = boxId;
    }

    public String getBoxNo() {
        return boxNo;
    }

    public void setBoxNo(String boxNo) {
        this.boxNo = boxNo;
    }

    public String getBranchId() {
        return branchId;
    }

    public void setBranchId(String branchId) {
        this.branchId = branchId;
    }

    public String getVault() {
        return vault;
    }

    public void setVault(String vault) {
        this.vault = vault;
    }

    public String getNoted() {
        return noted;
    }

    public void setNoted(String noted) {
        this.noted = noted;
    }

    public String getQrContent() {
        return qrContent;
    }

    public void setQrContent(String qrContent) {
        this.qrContent = qrContent;
    }

    public String getCapacity() {
        return capacity;
    }

    public void setCapacity(String capacity) {
        this.capacity = capacity;
    }

    public String getStored() {
        return stored;
    }

    public void setStored(String stored) {
        this.stored = stored;
    }

    public String getFree() {
        int capa = Integer.parseInt(capacity);
        int stor = Integer.parseInt(stored);
        this.free = String.valueOf(capa - stor);
        return free;
    }

    public void setFree(String free) {
        this.free = free;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<Envelope> getEnvelopes() {
        return envelopes;
    }

    public void setEnvelopes(List<Envelope> envelopes) {
        this.envelopes = envelopes;
    }

    public List<UserHistory> getUserHistories() {
        return userHistories;
    }

    public void setUserHistories(List<UserHistory> userHistories) {
        this.userHistories = userHistories;
    }

}
