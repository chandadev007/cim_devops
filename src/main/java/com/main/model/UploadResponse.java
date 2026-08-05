package com.main.model;

import java.util.List;

public class UploadResponse {

    private String errorCode;
    private String errorDetail;
    private List<UploadData> data;

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorDetail() {
        return errorDetail;
    }

    public void setErrorDetail(String errorDetail) {
        this.errorDetail = errorDetail;
    }

    public List<UploadData> getData() {
        return data;
    }

    public void setData(List<UploadData> data) {
        this.data = data;
    }
}
