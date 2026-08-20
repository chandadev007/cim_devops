package com.main.repository;

import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import tools.jackson.databind.ObjectMapper;

@Repository
public class BoxRepository {

    @Value("${spring.datasource.applicationdb.schema}")
    private String dbSchema;

    @Value("${spring.datasource.applicationdb.catalog-name}")
    private String catalogName;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JdbcTemplate jdbcTemplate;

    private SimpleJdbcCall boxCreateCall;
    private SimpleJdbcCall boxUserLogCall;

    public BoxRepository(
            @Qualifier("applicationJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    private void init() {
        this.boxCreateCall = boxCreateCall("BOX_CREATE");
        this.boxUserLogCall = boxUserLogCall("BOX_USER_LOG");
    }

    private SimpleJdbcCall boxCreateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT", Types.VARCHAR),
                        new SqlParameter("IN_VAULT", Types.VARCHAR),
                        new SqlParameter("IN_CAPACITY", Types.VARCHAR),
                        new SqlParameter("IN_NOTED", Types.NVARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR),
                        new SqlOutParameter("OUT_ID", Types.VARCHAR));
    }

    private SimpleJdbcCall boxUserLogCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlParameter("IN_USER_ID", Types.VARCHAR),
                        new SqlParameter("IN_USER_NAME", Types.VARCHAR),
                        new SqlParameter("IN_ACTION_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_COMMENT", Types.NVARCHAR),
                        new SqlParameter("IN_DESCRIPTION", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public String boxCreate(String branchId, String unit, String vault, String capacity, String noted) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT", unit)
                .addValue("IN_VAULT", vault)
                .addValue("IN_CAPACITY", capacity)
                .addValue("IN_NOTED", noted);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = boxCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            responseMap.put("out_id", out.get("OUT_ID"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\", \"out_id\": null}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String boxUserLog(String boxId, String userId, String userName, String actionType, String comment,
            String description) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BOX_ID", boxId)
                .addValue("IN_USER_ID", userId)
                .addValue("IN_USER_NAME", userName)
                .addValue("IN_ACTION_TYPE", actionType)
                .addValue("IN_COMMENT", comment)
                .addValue("IN_DESCRIPTION", description);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = boxUserLogCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }
}
