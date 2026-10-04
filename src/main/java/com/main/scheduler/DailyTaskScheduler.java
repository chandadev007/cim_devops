package com.main.scheduler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.main.service.ReconciliationService;
import com.main.service.T24Service;

@Component
public class DailyTaskScheduler {

    private static final Logger logger = LoggerFactory.getLogger(DailyTaskScheduler.class);
    private final ReconciliationService reconciliationService;
    private final T24Service t24Service;

    public DailyTaskScheduler(ReconciliationService reconciliationService, T24Service t24Service) {
        this.reconciliationService = reconciliationService;
        this.t24Service = t24Service;
    }

    @Scheduled(cron = "${cim.scheduler.daily-task.cron}", zone = "${cim.scheduler.daily-task.zone}")
    public void runDaily() {
        logger.info("Daily scheduled task started");
        try {
            List<Map<String, Object>> cimList = reconciliationService.getCollateralListFromCIM();
            List<Map<String, Object>> t24List = t24Service.getCollateralListFromT24();

            // Index both lists by collateralId
            List<String> allowedKeys = List.of("collateralId", "collStatus", "customerCif", "amountValuation");
            Map<String, Map<String, Object>> cimMap = cimList.stream()
                    .map(m -> {
                        Map<String, Object> filtered = new LinkedHashMap<>();
                        for (String key : allowedKeys) {
                            filtered.put(key, m.get(key));
                        }
                        return filtered;
                    })
                    .collect(Collectors.toMap(
                            m -> String.valueOf(m.get("collateralId")),
                            m -> m,
                            (a, b) -> a));

            Map<String, Map<String, Object>> t24Map = t24List.stream()
                    .map(m -> {
                        Map<String, Object> filtered = new LinkedHashMap<>();
                        for (String key : allowedKeys) {
                            filtered.put(key, m.get(key));
                        }
                        return filtered;
                    })
                    .collect(Collectors.toMap(
                            m -> String.valueOf(m.get("collateralId")),
                            m -> m,
                            (a, b) -> a));

            List<Map<String, Object>> matched = new ArrayList<>();
            List<Map<String, Object>> mismatched = new ArrayList<>();
            List<Map<String, Object>> missingInCim = new ArrayList<>();
            List<Map<String, Object>> missingInT24 = new ArrayList<>();

            // Compare T24 items against CIM
            for (Map.Entry<String, Map<String, Object>> entry : t24Map.entrySet()) {
                String collateralId = entry.getKey();
                Map<String, Object> t24Item = entry.getValue();

                if (cimMap.containsKey(collateralId)) {
                    Map<String, Object> cimItem = cimMap.get(collateralId);
                    if (Objects.equals(cimItem, t24Item)) {
                        Map<String, Object> resultMatch = new HashMap<>();
                        String envId = cimList.stream()
                                .filter(m -> collateralId.equals(m.get("collateralId")))
                                .findFirst()
                                .map(m -> (String) m.get("envId"))
                                .orElse(null);
                        String cimCustomerName = cimList.stream()
                                .filter(m -> collateralId.equals(m.get("collateralId")))
                                .findFirst()
                                .map(m -> (String) m.get("customerName"))
                                .orElse(null);
                        String t24CustomerName = t24List.stream()
                                .filter(m -> collateralId.equals(m.get("collateralId")))
                                .findFirst()
                                .map(m -> (String) m.get("customerName"))
                                .orElse(null);

                        resultMatch.put("envId", envId);
                        resultMatch.put("statusMatch", "0");
                        resultMatch.put("collateralIdMatch", collateralId);
                        resultMatch.put("cifMatch", cimItem.get("customerCif"));
                        resultMatch.put("exposureValueMatch", cimItem.get("amountValuation"));
                        // CIM collateral
                        resultMatch.put("cimStatus", cimItem.get("collStatus"));
                        resultMatch.put("cimCollateralId", cimItem.get("collateralId"));
                        resultMatch.put("cimCustomerCif", cimItem.get("customerCif"));
                        resultMatch.put("cimCustomerName", cimCustomerName);
                        resultMatch.put("cimExposureValue", cimItem.get("amountValuation"));
                        // T24 collateral
                        resultMatch.put("t24Status", t24Item.get("collStatus"));
                        resultMatch.put("t24CollateralId", t24Item.get("collateralId"));
                        resultMatch.put("t24CustomerCif", t24Item.get("customerCif"));
                        resultMatch.put("t24CustomerName", t24CustomerName);
                        resultMatch.put("t24ExposureValue", t24Item.get("amountValuation"));
                        matched.add(resultMatch);

                    } else {
                        Map<String, Object> result = new HashMap<>();
                        String envId = cimList.stream()
                                .filter(m -> collateralId.equals(m.get("collateralId")))
                                .findFirst()
                                .map(m -> (String) m.get("envId"))
                                .orElse(null);
                        String cimCustomerName = cimList.stream()
                                .filter(m -> collateralId.equals(m.get("collateralId")))
                                .findFirst()
                                .map(m -> (String) m.get("customerName"))
                                .orElse(null);
                        String t24CustomerName = t24List.stream()
                                .filter(m -> collateralId.equals(m.get("collateralId")))
                                .findFirst()
                                .map(m -> (String) m.get("customerName"))
                                .orElse(null);

                        result.put("envId", envId);
                        result.put("statusMatch", "1");
                        result.put("collateralIdMatch", "");
                        result.put("cifMatch", "");
                        result.put("exposureValueMatch", "0");
                        // CIM collateral
                        result.put("cimStatus", cimItem.get("collStatus"));
                        result.put("cimCollateralId", cimItem.get("collateralId"));
                        result.put("cimCustomerCif", cimItem.get("customerCif"));
                        result.put("cimCustomerName", cimCustomerName);
                        result.put("cimExposureValue", cimItem.get("amountValuation"));
                        // T24 collateral
                        result.put("t24Status", t24Item.get("collStatus"));
                        result.put("t24CollateralId", t24Item.get("collateralId"));
                        result.put("t24CustomerCif", t24Item.get("customerCif"));
                        result.put("t24CustomerName", t24CustomerName);
                        result.put("t24ExposureValue", t24Item.get("amountValuation"));
                        mismatched.add(result);
                    }
                } else {
                    // Exists in T24 but not in CIM
                    Map<String, Object> result = new HashMap<>();
                    String t24CustomerName = t24List.stream()
                            .filter(m -> collateralId.equals(m.get("collateralId")))
                            .findFirst()
                            .map(m -> (String) m.get("customerName"))
                            .orElse(null);

                    result.put("envId", "");
                    result.put("statusMatch", "2");
                    result.put("collateralIdMatch", "");
                    result.put("cifMatch", "");
                    result.put("exposureValueMatch", "0");
                    // CIM collateral
                    result.put("cimStatus", null);
                    result.put("cimCollateralId", null);
                    result.put("cimCustomerCif", null);
                    result.put("cimCustomerName", "");
                    result.put("cimExposureValue", null);
                    // T24 collateral
                    result.put("t24Status", t24Item.get("collStatus"));
                    result.put("t24CollateralId", t24Item.get("collateralId"));
                    result.put("t24CustomerCif", t24Item.get("customerCif"));
                    result.put("t24CustomerName", t24CustomerName);
                    result.put("t24ExposureValue", t24Item.get("amountValuation"));
                    missingInCim.add(result);
                }
            }
            // Find items in CIM but not in T24
            for (Map.Entry<String, Map<String, Object>> entry : cimMap.entrySet()) {
                if (!t24Map.containsKey(entry.getKey())) {
                    Map<String, Object> cimItem = entry.getValue();
                    Map<String, Object> result = new HashMap<>();

                    String collateralId = entry.getKey();
                    String cimCustomerName = cimList.stream()
                            .filter(m -> collateralId.equals(m.get("collateralId")))
                            .findFirst()
                            .map(m -> (String) m.get("customerName"))
                            .orElse(null);

                    String envId = cimList.stream()
                            .filter(m -> collateralId.equals(m.get("collateralId")))
                            .findFirst()
                            .map(m -> (String) m.get("envId"))
                            .orElse(null);

                    result.put("envId", envId);
                    result.put("statusMatch", "3");
                    result.put("collateralIdMatch", "");
                    result.put("cifMatch", "");
                    result.put("exposureValueMatch", "");
                    // CIM collateral
                    result.put("cimStatus", cimItem.get("collStatus"));
                    result.put("cimCollateralId", cimItem.get("collateralId"));
                    result.put("cimCustomerCif", cimItem.get("customerCif"));
                    result.put("cimCustomerName", cimCustomerName);
                    result.put("cimExposureValue", cimItem.get("amountValuation"));
                    // T24 collateral
                    result.put("t24Status", "");
                    result.put("t24CollateralId", "");
                    result.put("t24CustomerCif", "");
                    result.put("t24CustomerName", "");
                    result.put("t24ExposureValue", "0");
                    missingInT24.add(result);
                }
            }

            initToDB(matched);
            initToDB(mismatched);
            initToDB(missingInCim);
            initToDB(missingInT24);

            logger.info("Daily scheduled task completed successfully");
        } catch (Exception e) {
            logger.error("Error executing daily scheduled task: {}", e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private <T> void initToDB(T data) {
        if (data != null) {
            for (Map<String, Object> item : (List<Map<String, Object>>) data) {

                String envId = safeString(item, "envId");
                String statusMatch = safeString(item, "statusMatch");
                String collateralIdMatch = safeString(item, "collateralIdMatch");
                String cifMatch = safeString(item, "cifMatch");
                String exposureValueMatch = safeString(item, "exposureValueMatch");
                String cimStatus = safeString(item, "cimStatus");
                String t24Status = safeString(item, "t24Status");
                String cimCollateralId = safeString(item, "cimCollateralId");
                String t24CollateralId = safeString(item, "t24CollateralId");
                String cimCifNumber = safeString(item, "cimCustomerCif");
                String t24CifNumber = safeString(item, "t24CustomerCif");
                String cimExposureValue = safeString(item, "cimExposureValue");
                String t24ExposureValue = safeString(item, "t24ExposureValue");
                String cimNameCustomer = safeString(item, "cimCustomerName");
                String t24NameCustomer = safeString(item, "t24CustomerName");

                try {
                    reconciliationService.reconcileImport(envId, statusMatch, collateralIdMatch, cifMatch,
                            exposureValueMatch, cimStatus, t24Status,
                            cimCollateralId, t24CollateralId,
                            cimCifNumber, t24CifNumber,
                            cimExposureValue, t24ExposureValue,
                            cimNameCustomer, t24NameCustomer);
                } catch (Exception e) {
                    logger.error("Error executing reconcile import for envId {}: {}", envId, e.getMessage());
                }
            }
        }
    }

    private String safeString(Map<String, Object> item, String key) {
        Object value = item.get(key);
        return value != null ? value.toString() : null;
    }
}