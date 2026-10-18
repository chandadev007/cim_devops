package com.main.controller;

import java.io.File;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    // private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    // private final JdbcTemplate applicationJdbcTemplate;
    // private final JdbcTemplate collateralJdbcTemplate;

    @Value("${spring.application.name:cim}")
    private String applicationName;

    public HealthController(
            @Qualifier("applicationJdbcTemplate") JdbcTemplate applicationJdbcTemplate,
            @Qualifier("collateralJdbcTemplate") JdbcTemplate collateralJdbcTemplate) {
        // this.applicationJdbcTemplate = applicationJdbcTemplate;
        // this.collateralJdbcTemplate = collateralJdbcTemplate;
    }

    @GetMapping({"/health", "/cim/health"})
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new LinkedHashMap<>();
        Map<String, Object> components = new LinkedHashMap<>();
        boolean overallHealthy = true;

        // Check Application Database
        // Map<String, Object> appDbStatus = new LinkedHashMap<>();
        // boolean appDbOk = checkDatabase(applicationJdbcTemplate, "applicationDb");
        // appDbStatus.put("status", appDbOk ? "UP" : "DOWN");
        // components.put("applicationDb", appDbStatus);
        // if (!appDbOk) {
        //     overallHealthy = false;
        // }

        // Check Collateral Database
        // Map<String, Object> collateralDbStatus = new LinkedHashMap<>();
        // boolean collateralDbOk = checkDatabase(collateralJdbcTemplate, "collateralDb");
        // collateralDbStatus.put("status", collateralDbOk ? "UP" : "DOWN");
        // components.put("collateralDb", collateralDbStatus);
        // if (!collateralDbOk) {
        //     overallHealthy = false;
        // }

        // Check Disk Space
        Map<String, Object> diskStatus = new LinkedHashMap<>();
        try {
            File root = new File(".");
            long freeBytes = root.getFreeSpace();
            long totalBytes = root.getTotalSpace();
            long usableBytes = root.getUsableSpace();

            boolean diskOk = usableBytes > 10 * 1024 * 1024;
            diskStatus.put("status", diskOk ? "UP" : "DOWN");
            diskStatus.put("free", (freeBytes / (1024 * 1024)) + " MB");
            diskStatus.put("total", (totalBytes / (1024 * 1024)) + " MB");
            if (!diskOk) {
                overallHealthy = false;
            }
        } catch (Exception e) {
            diskStatus.put("status", "UNKNOWN");
            overallHealthy = false;
        }
        components.put("diskSpace", diskStatus);

        response.put("status", overallHealthy ? "UP" : "DOWN");
        response.put("service", applicationName);
        response.put("timestamp", Instant.now().toString());
        response.put("components", components);
        response.put("Message", "CIM health check up, fixed duplications, fixed security issues and fixed reliability (Rename repository).");

        HttpStatus httpStatus = overallHealthy ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(httpStatus).body(response);
    }

    // private boolean checkDatabase(JdbcTemplate jdbcTemplate, String dbName) {
    //     if (jdbcTemplate == null) {
    //         return false;
    //     }
    //     try {
    //         Integer result = jdbcTemplate.queryForObject("SELECT 1 FROM DUAL", Integer.class);
    //         return result != null && result == 1;
    //     } catch (Exception e) {
    //         log.error("Health check failed for database name = {}: {}", dbName, e.getMessage());
    //         return false;
    //     }
    // }
}
