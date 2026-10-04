package com.main.model;

import java.util.List;
import java.util.Map;

public class StockCycle {
    private String cycleId;
    private String cycleNo;
    private String branchId;
    private String branchName;
    private String startDate;
    private String endDate;
    private String status;
    private String description;

    private String grossCapacity;
    private String grossStoredEnv;
    private String grossFound;
    private String grossNotFound;
    private String grossOut;
    private String progress;

    private List<UserHistory> userHistories;
    private List<Map<String, Object>> boxes;
    private List<Map<String, Object>> members;

    public String getProgress() {
        if (isBlank(grossCapacity) || grossCapacity.equals("0")) {
            return null;
        }

        int capacity = Integer.parseInt(grossCapacity);
        int found = Integer.parseInt(isBlank(grossFound) ? "0" : grossFound);
        int notFound = Integer.parseInt(isBlank(grossNotFound) ? "0" : grossNotFound);
        int out = Integer.parseInt(isBlank(grossOut) ? "0" : grossOut);
        double progressPercent = (found + notFound + out) / capacity;

        progress = String.valueOf(progressPercent * 100);
        return progress;
    }

    private boolean isBlank(String s) {
        return s == null || s.isEmpty();
    }

    public String getCycleId() {
        return cycleId;
    }

    public void setCycleId(String cycleId) {
        this.cycleId = cycleId;
    }

    public String getCycleNo() {
        return cycleNo;
    }

    public void setCycleNo(String cycleNo) {
        this.cycleNo = cycleNo;
    }

    public String getBranchId() {
        return branchId;
    }

    public void setBranchId(String branchId) {
        this.branchId = branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getGrossCapacity() {
        return grossCapacity;
    }

    public void setGrossCapacity(String grossCapacity) {
        this.grossCapacity = grossCapacity;
    }

    public String getGrossStoredEnv() {
        return grossStoredEnv;
    }

    public void setGrossStoredEnv(String grossStoredEnv) {
        this.grossStoredEnv = grossStoredEnv;
    }

    public String getGrossFound() {
        return grossFound;
    }

    public void setGrossFound(String grossFound) {
        this.grossFound = grossFound;
    }

    public String getGrossNotFound() {
        return grossNotFound;
    }

    public void setGrossNotFound(String grossNotFound) {
        this.grossNotFound = grossNotFound;
    }

    public String getGrossOut() {
        return grossOut;
    }

    public void setGrossOut(String grossOut) {
        this.grossOut = grossOut;
    }

    public void setProgress(String progress) {
        this.progress = progress;
    }

    public List<UserHistory> getUserHistories() {
        return userHistories;
    }

    public void setUserHistories(List<UserHistory> userHistories) {
        this.userHistories = userHistories;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Map<String, Object>> getBoxes() {
        return boxes;
    }

    public void setBoxes(List<Map<String, Object>> boxes) {
        this.boxes = boxes;
    }

    public List<Map<String, Object>> getMembers() {
        return members;
    }

    public void setMembers(List<Map<String, Object>> members) {
        this.members = members;
    }

}
