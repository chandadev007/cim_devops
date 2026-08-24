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
public class StockCycleRepository {

    @Value("${spring.datasource.applicationdb.schema}")
    private String dbSchema;

    @Value("${spring.datasource.applicationdb.catalog-name}")
    private String catalogName;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JdbcTemplate jdbcTemplate;

    private SimpleJdbcCall cycleCreateCall;
    private SimpleJdbcCall cycleMembersCreateCall;
    private SimpleJdbcCall cycleBoxesCreateCall;
    private SimpleJdbcCall cycleUserLogCall;

    public StockCycleRepository(
            @Qualifier("applicationJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    private void init() {
        this.cycleCreateCall = cycleCreateCall("CYCLE_CREATE");
        this.cycleMembersCreateCall = cycleMembersCreateCall("CYCLE_MEMBERS_CREATE");
        this.cycleBoxesCreateCall = cycleBoxesCreateCall("CYCLE_BOXES_CREATE");
        this.cycleUserLogCall = cycleUserLogCall("CYCLE_USER_LOG");
    }

    private SimpleJdbcCall cycleCreateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT", Types.VARCHAR),
                        new SqlParameter("IN_START_DATE", Types.VARCHAR),
                        new SqlParameter("IN_END_DATE", Types.VARCHAR),
                        new SqlParameter("IN_DESCRIPTION", Types.NVARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR),
                        new SqlOutParameter("OUT_ID", Types.VARCHAR));
    }

    private SimpleJdbcCall cycleMembersCreateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_CYCLE_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT", Types.VARCHAR),
                        new SqlParameter("IN_MEMBER_ID", Types.VARCHAR),
                        new SqlParameter("IN_MEMBER_NAME", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall cycleBoxesCreateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_CYCLE_ID", Types.VARCHAR),
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall cycleUserLogCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_CYCLE_ID", Types.VARCHAR),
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

    public String cycleCreate(String branchId, String unit, String startDate, String endDate, String description) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT", unit)
                .addValue("IN_START_DATE", startDate)
                .addValue("IN_END_DATE", endDate)
                .addValue("IN_DESCRIPTION", description);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            responseMap.put("out_id", out.get("OUT_ID"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\", \"out_id\": null}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String cycleMembersCreate(String cycleId, String unit, String memberId, String memberName) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId)
                .addValue("IN_UNIT", unit)
                .addValue("IN_MEMBER_ID", memberId)
                .addValue("IN_MEMBER_NAME", memberName);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleMembersCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String cycleBoxesCreate(String cycleId, String boxId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId)
                .addValue("IN_BOX_ID", boxId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleBoxesCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String cycleUserLog(String cycleId, String userId, String userName, String actionType, String comment,
            String description) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId)
                .addValue("IN_USER_ID", userId)
                .addValue("IN_USER_NAME", userName)
                .addValue("IN_ACTION_TYPE", actionType)
                .addValue("IN_COMMENT", comment)
                .addValue("IN_DESCRIPTION", description);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleUserLogCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }
}
