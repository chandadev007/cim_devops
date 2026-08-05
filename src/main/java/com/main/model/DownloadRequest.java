package com.main.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DownloadRequest {

    @JsonProperty("ApplicationId")
    private String applicationId;

    @JsonProperty("Type")
    private String type;

    @JsonProperty("FilePath")
    private String filePath;

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}
