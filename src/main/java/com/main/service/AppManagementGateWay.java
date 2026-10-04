package com.main.service;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

import com.main.client.AppManagementClient;
import com.main.model.UserData;
import com.main.model.UserInChargeUnit;
import com.main.model.UserInchargeApp;
import com.main.model.UserInfo;
import com.main.model.UserInformation;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class AppManagementGateWay {

    private final ObjectMapper mapper = new ObjectMapper();
    private final AppManagementClient appManagementClient;
    private final Utilities utilities;

    public AppManagementGateWay(AppManagementClient appManagementClient, Utilities utilities) {
        this.appManagementClient = appManagementClient;
        this.utilities = utilities;
    }

    public String tokenValidation(String userId, String token) {
        if (token == null || token.isEmpty() || userId == null || userId.isEmpty()) {
            return utilities.buildErrorJson("Token and User ID are required");
        }

        try {
            // 1. Validate Token
            JsonNode tokenResponse = mapper.readTree(appManagementClient
                    .doProcess(
                            mapper.writeValueAsString(Map.of("messageId", "02", "userId", userId, "jwtToken", token))));
            if (!"0".equalsIgnoreCase(tokenResponse.path("errorCode").asString(""))) {
                return utilities.buildErrorJson(tokenResponse.path("errorDetail").asString("Invalid user credential"));
            }

            // 2. Get User Info
            JsonNode userInfoNode = mapper.readTree(appManagementClient
                    .doProcess(mapper.writeValueAsString(Map.of("messageId", "04", "userId", userId))));
            if (!"0".equalsIgnoreCase(userInfoNode.path("errorCode").asString(""))) {
                return utilities
                        .buildErrorJson(userInfoNode.path("errorDetail").asString("User information retrieval failed"));
            }

            UserInformation responseObj = new UserInformation();
            responseObj.setError("0");
            responseObj.setTokenStatus("0");
            responseObj.setErrorDetail("User information retrieved successfully");

            UserData userData = new UserData();

            // Use path() and treeToValue safely
            if (userInfoNode.has("userInfo")) {
                userData.setUserInfo(mapper.treeToValue(userInfoNode.path("userInfo"), UserInfo.class));
            }

            // Optimized Collection Mapping
            userData.setListUnitInCharge(mapper.convertValue(userInfoNode.path("listUnitInCharge"),
                    mapper.getTypeFactory().constructCollectionType(List.class, UserInChargeUnit.class)));

            userData.setApplications(mapper.convertValue(userInfoNode.path("applications"),
                    mapper.getTypeFactory().constructCollectionType(List.class, UserInchargeApp.class)));

            responseObj.setData(userData);
            return mapper.writeValueAsString(responseObj);

        } catch (feign.RetryableException e) {
            return utilities.buildErrorJson("App management gateway unavailable/timeout: " + e.getMessage());
        } catch (feign.FeignException.InternalServerError e) {
            return utilities.buildErrorJson("App management gateway internal server error: " + e.getMessage());
        } catch (Exception e) {
            return utilities.buildErrorJson("App management gateway error: " + e.getMessage());
        }
    }

    public String getUserInfoByUserId(String userId) {
        if (userId == null || userId.isEmpty()) {
            return utilities.buildErrorJson("User ID is missing");
        }

        try {
            JsonNode userInfoNode = mapper.readTree(appManagementClient
                    .doProcess(mapper.writeValueAsString(Map.of("messageId", "04", "userId", userId))));
            if (!"0".equalsIgnoreCase(userInfoNode.path("errorCode").asString(""))) {
                return utilities
                        .buildErrorJson(userInfoNode.path("errorDetail").asString("User information retrieval failed"));
            }

            UserInformation responseObj = new UserInformation();
            responseObj.setError("0");
            responseObj.setTokenStatus("0");
            responseObj.setErrorDetail("User information retrieved successfully");

            UserData userData = new UserData();

            // Use path() and treeToValue safely
            if (userInfoNode.has("userInfo")) {
                userData.setUserInfo(mapper.treeToValue(userInfoNode.path("userInfo"), UserInfo.class));
            }

            // Optimized Collection Mapping
            userData.setListUnitInCharge(mapper.convertValue(userInfoNode.path("listUnitInCharge"),
                    mapper.getTypeFactory().constructCollectionType(List.class, UserInChargeUnit.class)));

            userData.setApplications(mapper.convertValue(userInfoNode.path("applications"),
                    mapper.getTypeFactory().constructCollectionType(List.class, UserInchargeApp.class)));

            responseObj.setData(userData);
            return mapper.writeValueAsString(responseObj);

        } catch (feign.RetryableException e) {
            return utilities.buildErrorJson("App management gateway unavailable/timeout: " + e.getMessage());
        } catch (feign.FeignException.InternalServerError e) {
            return utilities.buildErrorJson("App management gateway internal server error: " + e.getMessage());
        } catch (Exception e) {
            return utilities.buildErrorJson("App management gateway error: " + e.getMessage());
        }
    }

    public String getListStaffByUnit(String unitCode) {
        if (unitCode == null || unitCode.isEmpty()) {
            return utilities.buildErrorJson("Unit is missing");
        }

        try {
            JsonNode resoNode = mapper.readTree(appManagementClient
                    .doProcess(mapper.writeValueAsString(Map.of("messageId", "05", "unitCode", unitCode))));

            return mapper.writeValueAsString(resoNode);
        } catch (feign.RetryableException e) {
            return utilities.buildErrorJson("App management gateway unavailable/timeout: " + e.getMessage());
        } catch (feign.FeignException.InternalServerError e) {
            return utilities.buildErrorJson("App management gateway internal server error: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return utilities.buildErrorJson("App management gateway error: " + e.getMessage());
        }
    }

}
