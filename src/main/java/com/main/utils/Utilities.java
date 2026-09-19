package com.main.utils;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;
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
            error.put("errorDetail", detail);
            return mapper.writeValueAsString(error);
        } catch (Exception e) {
            return "{\"error\":\"1\", \"errorDetail\":\"" + detail + "\"}";
        }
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
}
