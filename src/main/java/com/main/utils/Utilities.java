package com.main.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.main.model.Pagination;
import com.main.model.TemplateResponse;
import com.main.model.TemplateResponseWithPagination;
import com.main.model.UserRole;

import tools.jackson.databind.ObjectMapper;

@Component
public class Utilities {

    private final ObjectMapper mapper = new ObjectMapper();

    public String buildErrorJson(String detail) {
        // Using a Map for error JSON is safer than String concatenation to handle
        // special characters
        try {
            Map<String, String> error = new HashMap<>();
            error.put("error", "1");
            error.put("errorDetail", detail != null ? detail : "Unknown error occurred");
            return mapper.writeValueAsString(error);
        } catch (Exception e) {
            String safeDetail = detail != null ? detail.replace("\"", "\\\"") : "Unknown error occurred";
            return "{\"error\":\"1\", \"errorDetail\":\"" + safeDetail + "\"}";
        }
    }

    public static String formatProcedureException(Exception e) {
        String msg = (e != null && e.getMessage() != null) ? e.getMessage() : "Database operation failed";
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("p_result", "exception: " + msg);
            return new ObjectMapper().writeValueAsString(map);
        } catch (Exception ex) {
            return "{\"p_result\":\"exception: Database error\"}";
        }
    }

    public static String formatProcedureExceptionWithKey(Exception e, String key) {
        String msg = (e != null && e.getMessage() != null) ? e.getMessage() : "Database operation failed";
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("p_result", "exception: " + msg);
            map.put(key, null);
            return new ObjectMapper().writeValueAsString(map);
        } catch (Exception ex) {
            return "{\"p_result\":\"exception: Database error\",\"" + key + "\":null}";
        }
    }

    public static String formatProcedureExceptionWithOutId(Exception e) {
        return formatProcedureExceptionWithKey(e, "out_id");
    }

    public static String formatProcedureExceptionWithEnvId(Exception e) {
        return formatProcedureExceptionWithKey(e, "out_env_id");
    }

    public String tokenSpliting(String authorizationHeader) {
        try {
            String jwt = "";
            String[] temp = authorizationHeader.split(" ");
            if (authorizationHeader.contains("Bearer")) {
                for (int i = 0; i < temp.length; i++) {
                    if (temp[i].equals("Bearer")) {
                        jwt = temp[i + 1].split("\r\n")[0].trim();
                        break;
                    }
                }
            } else {
                jwt = "";
            }
            return jwt;
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isBlank(String s) {
        return s == null || s.isEmpty();
    }

    public boolean isSuccess(String result) {
        return result != null && "success".equalsIgnoreCase(result);
    }

    public ResponseEntity<?> ok(Object body) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
    }

    public ResponseEntity<?> success() {
        return ok(Map.of("error", "0", "errorDetail", "Process executed successfully"));
    }

    public ResponseEntity<?> failure(String detail) {
        return ok(Map.of("error", "1", "errorDetail", detail == null ? "" : detail));
    }

    public ResponseEntity<?> internalError() {
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(buildErrorJson("Error Internal Server"));
    }

    public boolean isFailure(ResponseEntity<?> response) {
        Object body = response.getBody();
        return !(body instanceof Map) || !"0".equals(((Map<?, ?>) body).get("error"));
    }

    public <T> TemplateResponse<T> buildResponse(T data, String message) {
        TemplateResponse<T> response = new TemplateResponse<>();
        response.setError("0");
        response.setErrorDetail(message);
        response.setData(data);
        return response;
    }

    public <T> TemplateResponseWithPagination<T> buildPagedResponse(T data, int count, int page, int size,
            String message) {
        int totalPages = size > 0 ? count / size : 0;
        if (size > 0 && count % size > 0) {
            totalPages++;
        }

        Pagination pagination = new Pagination();
        pagination.setTotalPages(totalPages);
        pagination.setPageIndex(page);
        pagination.setPageSize(size);
        pagination.setFirstPage(1);
        pagination.setLastPage(totalPages);
        pagination.setTotalElements(count);

        TemplateResponseWithPagination<T> response = new TemplateResponseWithPagination<>();
        response.setError("0");
        response.setErrorDetail(message);
        response.setData(data);
        response.setPageable(pagination);
        return response;
    }

    public boolean hasAnyRole(List<UserRole> userRoles, String... allowedRoles) {
        if (userRoles == null || userRoles.isEmpty()) {
            return false;
        }
        Set<String> allowed = Set.of(allowedRoles);
        return userRoles.stream()
                .map(role -> role.getRoleCode())
                .filter(Objects::nonNull)
                .anyMatch(roleCode -> allowed.stream()
                        .anyMatch(a -> roleCode.equalsIgnoreCase(a)));
    }

    public String getFirstRole(List<UserRole> userRoles, String... allowedRoles) {
        if (userRoles == null || userRoles.isEmpty()) {
            return "";
        }
        Set<String> allowed = Set.of(allowedRoles);
        return userRoles.stream()
                .filter(Objects::nonNull)
                .map(role -> role.getRoleCode())
                .filter(Objects::nonNull)
                .findFirst()
                .filter(roleCode -> allowed.stream().anyMatch(a -> roleCode.equalsIgnoreCase(a)))
                .orElse("");
    }

    public ResponseEntity<?> forbidden() {
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON)
                .body(buildErrorJson("You don't have permission to perform this action"));
    }

    public ResponseEntity<?> badRequest(String message) {
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_JSON)
                .body(buildErrorJson(message));
    }

    public static void populateEnvelopeDetails(Map<String, Object> envelope, com.main.model.Envelope envelopeDetail) {
        if (envelope == null || envelopeDetail == null) {
            return;
        }
        envelope.put("customerCif", envelopeDetail.getCustomerCif());
        envelope.put("customerName", envelopeDetail.getCustomerName());
        envelope.put("receiveDate", envelopeDetail.getReceiveDate());
        envelope.put("registerDate", envelopeDetail.getRegisterDate());
        envelope.put("boxId", envelopeDetail.getBoxId());
        envelope.put("boxNo", envelopeDetail.getBoxNo());
        envelope.put("status", envelopeDetail.getStatus());
        envelope.put("receiptSheet", envelopeDetail.getReceiptSheet());
        envelope.put("address", envelopeDetail.getAddress());
    }

}
