package com.main.repository;

import java.sql.Types;
import java.util.HashMap;
import java.util.List;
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
import com.main.model.StockCycle;
import com.main.model.UserHistory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.main.utils.Utilities;
import jakarta.annotation.PostConstruct;
import tools.jackson.databind.ObjectMapper;

@Repository
public class StockCycleRepository {

    private static final Logger log = LoggerFactory.getLogger(StockCycleRepository.class);

    @Value("${spring.datasource.applicationdb.schema}")
    private String dbSchema;

    @Value("${spring.datasource.applicationdb.catalog-name}")
    private String catalogName;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JdbcTemplate jdbcTemplate;

    private SimpleJdbcCall cycleCreateCall;
    private SimpleJdbcCall cycleEditCall;
    private SimpleJdbcCall cycleApproveCall;
    private SimpleJdbcCall cycleRejectCall;
    private SimpleJdbcCall cycleMembersCreateCall;
    private SimpleJdbcCall cycleMembersEditCall;
    private SimpleJdbcCall cycleBoxesCreateCall;
    private SimpleJdbcCall cycleBoxesEditCall;
    private SimpleJdbcCall cycleUserLogCall;
    private SimpleJdbcCall cycleSubmitCall;
    private SimpleJdbcCall cycleEnvStatusCall;
    private SimpleJdbcCall cycleEnvUndoCall;
    private SimpleJdbcCall cycleEnvUserLogCall;
    private SimpleJdbcCall cycleItemValidateCall;
    private SimpleJdbcCall cycleBoxValidateCall;
    private SimpleJdbcCall cycleEnvEditValidateCall;

    public StockCycleRepository(
            @Qualifier("applicationJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    private void init() {
        this.cycleCreateCall = cycleCreateCall("CYCLE_CREATE");
        this.cycleEditCall = cycleEditCall("CYCLE_EDIT");
        this.cycleApproveCall = cycleApproveCall("CYCLE_APPROVE");
        this.cycleRejectCall = cycleRejectCall("CYCLE_REJECT");
        this.cycleMembersCreateCall = cycleMembersCreateCall("CYCLE_MEMBERS_CREATE");
        this.cycleMembersEditCall = cycleMembersEditCall("CYCLE_MEMBERS_EDIT");
        this.cycleBoxesCreateCall = cycleBoxesCreateCall("CYCLE_BOXES_CREATE");
        this.cycleBoxesEditCall = cycleBoxesEditCall("CYCLE_BOXES_EDIT");
        this.cycleUserLogCall = cycleUserLogCall("CYCLE_USER_LOG");
        this.cycleSubmitCall = cycleSubmitCall("CYCLE_SUBMIT");
        this.cycleEnvStatusCall = cycleEnvStatusCall("CYCLE_ENV_STATUS");
        this.cycleEnvUndoCall = cycleEnvUndoCall("CYCLE_ENV_UNDO");
        this.cycleEnvUserLogCall = cycleEnvUserLogCall("CYCLE_ENV_USER_LOG");
        this.cycleItemValidateCall = cycleItemValidateCall("CYCLE_ITEM_VALIDATE");
        this.cycleBoxValidateCall = cycleBoxValidateCall("CYCLE_BOX_VALIDATE");
        this.cycleEnvEditValidateCall = cycleEnvEditValidateCall("CYCLE_ENV_EDIT_VALIDATE");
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

    private SimpleJdbcCall cycleEditCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_CYCLE_ID", Types.VARCHAR),
                        new SqlParameter("IN_START_DATE", Types.VARCHAR),
                        new SqlParameter("IN_END_DATE", Types.VARCHAR),
                        new SqlParameter("IN_DESCRIPTION", Types.NVARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall cycleApproveCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_CYCLE_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall cycleRejectCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_CYCLE_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall cycleSubmitCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_CYCLE_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall cycleEnvStatusCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_CYCLE_ID", Types.VARCHAR),
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_STATUS", Types.VARCHAR),
                        new SqlParameter("IN_COMMENT", Types.NVARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall cycleEnvUndoCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_CYCLE_ID", Types.VARCHAR),
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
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

    private SimpleJdbcCall cycleMembersEditCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_CYCLE_ID", Types.VARCHAR),
                        new SqlParameter("IN_CYCLE_MEMBER_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT", Types.VARCHAR),
                        new SqlParameter("IN_MEMBER_ID", Types.VARCHAR),
                        new SqlParameter("IN_MEMBER_NAME", Types.VARCHAR),
                        new SqlParameter("IN_STATUS", Types.VARCHAR),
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

    private SimpleJdbcCall cycleBoxesEditCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_CYCLE_ID", Types.VARCHAR),
                        new SqlParameter("IN_CYCLE_BOX_ID", Types.VARCHAR),
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlParameter("IN_STATUS", Types.VARCHAR),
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
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT_CODE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall cycleEnvUserLogCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ID", Types.VARCHAR),
                        new SqlParameter("IN_USER_ID", Types.VARCHAR),
                        new SqlParameter("IN_USER_NAME", Types.VARCHAR),
                        new SqlParameter("IN_ACTION_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_COMMENT", Types.NVARCHAR),
                        new SqlParameter("IN_DESCRIPTION", Types.VARCHAR),
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT_CODE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall cycleItemValidateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR),
                        new SqlOutParameter("P_OUT_MESSAGE", Types.VARCHAR));
    }

    private SimpleJdbcCall cycleBoxValidateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall cycleEnvEditValidateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_CYCLE_ID", Types.VARCHAR),
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlParameter("IN_STATUS", Types.VARCHAR),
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
            log.error("Error executing cycleCreateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureExceptionWithOutId(e);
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
            log.error("Error executing cycleMembersCreateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String cycleMembersEdit(String cycleId, String cycleMemberId, String unit, String memberId,
            String memberName, String status) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId)
                .addValue("IN_CYCLE_MEMBER_ID", cycleMemberId)
                .addValue("IN_UNIT", unit)
                .addValue("IN_MEMBER_ID", memberId)
                .addValue("IN_MEMBER_NAME", memberName)
                .addValue("IN_STATUS", status);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleMembersEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleMembersEditCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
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
            log.error("Error executing cycleBoxesCreateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String cycleBoxesEdit(String cycleId, String cycleBoxId, String boxId, String status) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId)
                .addValue("IN_CYCLE_BOX_ID", cycleBoxId)
                .addValue("IN_BOX_ID", boxId)
                .addValue("IN_STATUS", status);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleBoxesEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleBoxesEditCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String cycleApprove(String cycleId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleApproveCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleApproveCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String cycleReject(String cycleId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleRejectCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleRejectCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String cycleSubmit(String cycleId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleSubmitCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleSubmitCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String cycleEnvStatus(String cycleId, String boxId, String envId, String status, String comment) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId)
                .addValue("IN_BOX_ID", boxId)
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_STATUS", status)
                .addValue("IN_COMMENT", comment);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleEnvStatusCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleEnvStatusCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String cycleEnvUndo(String cycleId, String boxId, String envId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId)
                .addValue("IN_BOX_ID", boxId)
                .addValue("IN_ENV_ID", envId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleEnvUndoCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleEnvUndoCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String cycleUserLog(String cycleId, String userId, String userName, String actionType, String comment,
            String description, String branchId, String unitCode) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId)
                .addValue("IN_USER_ID", userId)
                .addValue("IN_USER_NAME", userName)
                .addValue("IN_ACTION_TYPE", actionType)
                .addValue("IN_COMMENT", comment)
                .addValue("IN_DESCRIPTION", description)
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT_CODE", unitCode);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleUserLogCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleUserLogCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String cycleEnvUserLog(String id, String userId, String userName, String actionType, String comment,
            String description, String branchId, String unitCode) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ID", id)
                .addValue("IN_USER_ID", userId)
                .addValue("IN_USER_NAME", userName)
                .addValue("IN_ACTION_TYPE", actionType)
                .addValue("IN_COMMENT", comment)
                .addValue("IN_DESCRIPTION", description)
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT_CODE", unitCode);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleEnvUserLogCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleEnvUserLogCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String cycleItemValidate(String boxId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BOX_ID", boxId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleItemValidateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            responseMap.put("p_out_message", out.get("P_OUT_MESSAGE"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleItemValidateCall: {}", e.getMessage(), e);
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("p_result", "exception: " + (e.getMessage() != null ? e.getMessage() : "Database error"));
            fallback.put("p_out_message", null);
            try {
                return objectMapper.writeValueAsString(fallback);
            } catch (Exception ex) {
                return "{\"p_result\":\"exception: Database error\",\"p_out_message\":null}";
            }
        }
    }

    public String cycleBoxValidate(String boxId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BOX_ID", boxId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleBoxValidateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleBoxValidateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String cycleEnvEditValidate(String cycleId, String boxId, String status) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId)
                .addValue("IN_BOX_ID", boxId)
                .addValue("IN_STATUS", status);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleEnvEditValidateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleEnvEditValidateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String cycleEdit(String cycleId, String startDate, String endDate, String description) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_CYCLE_ID", cycleId)
                .addValue("IN_START_DATE", startDate)
                .addValue("IN_END_DATE", endDate)
                .addValue("IN_DESCRIPTION", description);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = cycleEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing cycleEditCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public List<StockCycle> getCyclePage(int page, int size, String search, String status, String startDate,
            String endDate, String roleName, String branchId) {

        int offset = (page - 1) * size;
        String sql = "SELECT T.CYCLE_ID, T.CYCLE_NO, T.BRANCH_ID, \r\n" + //
                "       (SELECT BRANCH_NAME FROM CIM_BRANCH WHERE BRANCH_ID = T.BRANCH_ID) AS BRANCH_NAME, \r\n" + //
                "       TO_CHAR(T.START_DATE, 'YYYY-MM-DD') AS START_DATE, \r\n" + //
                "       TO_CHAR(T.END_DATE, 'YYYY-MM-DD') AS END_DATE, \r\n" + //
                "       T.STATUS \r\n" + //
                "FROM CIM_CYCLE T \r\n" + //
                "WHERE ((TRIM(?) IS NULL) OR (UPPER(T.CYCLE_NO) LIKE ('%' || UPPER(?) || '%'))) \r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (T.STATUS = ?))\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (TO_CHAR(T.START_DATE, 'YYYY-MM-DD') <= ?))\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (TO_CHAR(T.END_DATE, 'YYYY-MM-DD') >= ?))\r\n" + //
                "      AND (? IN ('Admin', 'RMD_Inputter', 'RMD_Authorizer') OR (? IN ('CSD_Inputter', 'CSD_Authorizer') AND T.BRANCH_ID = ?))\r\n"
                + //
                "ORDER BY T.CYCLE_ID DESC \r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            StockCycle stockCycle = new StockCycle();

            stockCycle.setCycleId(rs.getString("CYCLE_ID"));
            stockCycle.setCycleNo(rs.getString("CYCLE_NO"));
            stockCycle.setBranchId(rs.getString("BRANCH_ID"));
            stockCycle.setBranchName(rs.getString("BRANCH_NAME"));
            stockCycle.setStartDate(rs.getString("START_DATE"));
            stockCycle.setEndDate(rs.getString("END_DATE"));
            stockCycle.setStatus(rs.getString("STATUS"));

            return stockCycle;
        }, search, search, status, status, startDate, startDate, endDate, endDate, roleName, roleName, branchId, offset,
                size);
    }

    public int countCyclePage(String search, String status, String startDate, String endDate, String roleName,
            String branchId) {

        String sql = "SELECT COUNT(*) AS COUNT \r\n" + //
                "FROM CIM_CYCLE T \r\n" + //
                "WHERE ((TRIM(?) IS NULL) OR (UPPER(T.CYCLE_NO) LIKE ('%' || UPPER(?) || '%'))) \r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (T.STATUS = ?))\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (TO_CHAR(T.START_DATE, 'YYYY-MM-DD') <= ?))\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (TO_CHAR(T.END_DATE, 'YYYY-MM-DD') >= ?))\r\n" + //
                "      AND (? IN ('Admin', 'RMD_Inputter', 'RMD_Authorizer') OR (? IN ('CSD_Inputter', 'CSD_Authorizer') AND T.BRANCH_ID = ?))";

        return jdbcTemplate.queryForObject(sql, Integer.class, search, search, status, status, startDate, startDate,
                endDate, endDate, roleName, roleName,
                branchId);
    }

    public StockCycle getCycleById(String cycleId) {
        String sql = "SELECT T.CYCLE_ID, T.CYCLE_NO, T.BRANCH_ID, \r\n" + //
                "       (SELECT BRANCH_NAME FROM CIM_BRANCH WHERE BRANCH_ID = T.BRANCH_ID) AS BRANCH_NAME,\r\n" + //
                "       TO_CHAR(T.START_DATE, 'YYYY-MM-DD') AS START_DATE, \r\n" + //
                "       TO_CHAR(T.END_DATE, 'YYYY-MM-DD') AS END_DATE, \r\n" + //
                "       T.DESCRIPTION, T.STATUS, \r\n" + //
                "       (SELECT SUM(CAPACITY) FROM CIM_CYCLE_BOXES WHERE CYCLE_ID = T.CYCLE_ID) AS TOTAL_CAPACITY, \r\n"
                + //
                "       (SELECT SUM(FOUND) FROM CIM_CYCLE_BOXES WHERE CYCLE_ID = T.CYCLE_ID) AS TOTAL_FOUND, \r\n" + //
                "       (SELECT SUM(NOT_FOUND) FROM CIM_CYCLE_BOXES WHERE CYCLE_ID = T.CYCLE_ID) AS TOTAL_NOT_FOUND, \r\n"
                + //
                "       (SELECT SUM(OUT) FROM CIM_CYCLE_BOXES WHERE CYCLE_ID = T.CYCLE_ID) AS TOTAL_OUT\r\n" + //
                "FROM CIM_CYCLE T \r\n" + //
                "WHERE CYCLE_ID = ?";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            StockCycle stockCycle = new StockCycle();

            stockCycle.setCycleId(rs.getString("CYCLE_ID"));
            stockCycle.setCycleNo(rs.getString("CYCLE_NO"));
            stockCycle.setBranchId(rs.getString("BRANCH_ID"));
            stockCycle.setBranchName(rs.getString("BRANCH_NAME"));
            stockCycle.setStartDate(rs.getString("START_DATE"));
            stockCycle.setEndDate(rs.getString("END_DATE"));
            stockCycle.setStatus(rs.getString("STATUS"));
            stockCycle.setDescription(rs.getString("DESCRIPTION"));

            stockCycle.setGrossCapacity(rs.getString("TOTAL_CAPACITY"));
            stockCycle.setGrossStoredEnv(rs.getString("TOTAL_CAPACITY"));
            stockCycle.setGrossFound(rs.getString("TOTAL_FOUND"));
            stockCycle.setGrossNotFound(rs.getString("TOTAL_NOT_FOUND"));
            stockCycle.setGrossOut(rs.getString("TOTAL_OUT"));

            return stockCycle;
        }, cycleId);
    }

    public List<UserHistory> getUserHistoriesByCycleId(String cycleId) {
        String sql = "SELECT T.USER_ID, T.USER_NAME, TO_CHAR(T.DATE_TIME, 'YYYY-MM-DD HH24:MI:SS')\r\n" + //
                "AS DATE_TIME,\r\n" + //
                "T.DESCRIPTION, T.COMMENTED\r\n" + //
                "FROM CIM_USER_LOG T\r\n" + //
                "WHERE T.TABLE_NAME = 'CIM_CYCLE'\r\n" + //
                "AND T.TABLE_ID = ?\r\n" + //
                "ORDER BY T.DATE_TIME DESC";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            UserHistory userHistory = new UserHistory();
            userHistory.setUserId(rs.getString("USER_ID"));
            userHistory.setUserName(rs.getString("USER_NAME"));
            userHistory.setDateTime(rs.getString("DATE_TIME"));
            userHistory.setDescription(rs.getString("DESCRIPTION"));
            userHistory.setCommented(rs.getString("COMMENTED"));

            return userHistory;
        }, cycleId);
    }

    public List<Map<String, Object>> getCycleBoxByCycleId(int page, int size, String cycleId) {
        int offset = (page - 1) * size;
        String sql = "SELECT T.CYCLE_BOX_ID, T.BOX_ID, \r\n" + //
                "       T.BOX_NO, \r\n" + //
                "       T.CAPACITY, T.FOUND, T.OUT, T.NOT_FOUND, \r\n" + //
                "       T.STATUS, T.QR_CODE \r\n" + //
                "FROM CIM_CYCLE_BOXES T \r\n" + //
                "WHERE CYCLE_ID = ?\r\n" + //
                "ORDER BY T.CYCLE_BOX_ID DESC \r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> box = new HashMap<>();

            box.put("cycleBoxId", rs.getString("CYCLE_BOX_ID"));
            box.put("boxId", rs.getString("BOX_ID"));
            box.put("boxNo", rs.getString("BOX_NO"));
            box.put("capacity", rs.getString("CAPACITY"));
            box.put("storedEnv", rs.getString("CAPACITY"));
            box.put("found", rs.getString("FOUND"));
            box.put("out", rs.getString("OUT"));
            box.put("notFound", rs.getString("NOT_FOUND"));
            box.put("boxStatus", rs.getString("STATUS"));
            box.put("qrContent", rs.getString("QR_CODE"));
            box.put("status", null);

            return box;
        }, cycleId, offset, size);
    }

    public int countCycleBoxByCycleId(String cycleId) {
        String sql = "SELECT COUNT(*) AS COUNT_VALUE \r\n" + //
                "FROM CIM_CYCLE_BOXES T\r\n" + //
                "WHERE T.CYCLE_ID = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, cycleId);
    }

    public List<Map<String, Object>> getCycleMemberByCycleId(String cycleId) {
        String sql = "SELECT T.CYCLE_MEMBER_ID, T.UNIT, T.MEMBER_ID, T.MEMBER_NAME  \r\n" + //
                "FROM CIM_CYCLE_MEMBERS T\r\n" + //
                "WHERE T.CYCLE_ID = ?";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> member = new HashMap<>();

            member.put("cycleMemberId", rs.getString("CYCLE_MEMBER_ID"));
            member.put("memberId", rs.getString("MEMBER_ID"));
            member.put("memberName", rs.getString("MEMBER_NAME"));
            member.put("unit", rs.getString("UNIT"));
            member.put("status", null);

            return member;
        }, cycleId);
    }

    public List<Map<String, Object>> getVaultSelect(String search, String branchCode, String roleName) {
        String sql = "SELECT T.VAULT_CODE, T.VAULT_NAME \r\n" + //
                "FROM CIM_VAULT T \r\n" + //
                "WHERE T.STATUS = 0 \r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (UPPER(T.VAULT_NAME) LIKE '%' || UPPER(?) || '%'))\r\n" + //
                "      AND ((? = 'Admin') OR (? <> 'Admin' AND T.BRANCH_CODE = ?)) ";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> vault = new HashMap<>();

            vault.put("value", rs.getString("VAULT_CODE"));
            vault.put("text", rs.getString("VAULT_NAME"));

            return vault;
        }, search, search, roleName, roleName, branchCode);
    }

    public List<Map<String, Object>> getCycleForMBPage(int page, int size, String search, String fromDate,
            String toDate, String roleName, String userId) {
        int offset = (page - 1) * size;
        String sql = "WITH USER_LOG AS (SELECT TABLE_ID, \r\n" + //
                "                         MAX(USER_NAME) KEEP (DENSE_RANK LAST ORDER BY DATE_TIME) AS USER_NAME,\r\n" + //
                "                         TO_CHAR(MAX(DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "                         MAX(DATE_TIME) AS DATE_TIME\r\n" + //
                "                  FROM CIM_USER_LOG\r\n" + //
                "                  WHERE TABLE_NAME = 'CIM_CYCLE' GROUP BY TABLE_ID)\r\n" + //
                "SELECT * FROM (\r\n" + //
                "  SELECT A.CYCLE_ID, MAX(A.CYCLE_NO) AS CYCLE_NO,\r\n" + //
                "         MAX(A.STATUS) AS STATUS,\r\n" + //
                "         LISTAGG(C.BOX_NO, ', ') WITHIN GROUP (ORDER BY C.BOX_ID, C.BOX_NO) AS BOXES,\r\n" + //
                "         COUNT(*) AS TOTAL_BOX,\r\n" + //
                "         SUM(CASE WHEN C.STATUS = 2 THEN 1 ELSE 0 END) AS FOUND_BOX,\r\n" + //
                "         MAX(B.USER_NAME) KEEP (DENSE_RANK LAST ORDER BY B.DATE_TIME) AS USER_NAME,\r\n" + //
                "         TO_CHAR(MAX(B.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "         MAX(B.DATE_TIME) AS DATE_TIME\r\n" + //
                "  FROM CIM_CYCLE A LEFT JOIN USER_LOG B ON A.CYCLE_ID = B.TABLE_ID\r\n" + //
                "                   LEFT JOIN CIM_CYCLE_BOXES C ON A.CYCLE_ID = C.CYCLE_ID\r\n" + //
                "  GROUP BY A.CYCLE_ID\r\n" + //
                ")\r\n" + //
                "WHERE 1 = 1\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (TO_CHAR(DATE_TIME, 'YYYY-MM-DD') >= ?))    --FROM_DATE\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (TO_CHAR(DATE_TIME, 'YYYY-MM-DD') <= ?))    --TO_DATE\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (LOWER(CYCLE_NO) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                              OR (LOWER(BOXES) LIKE '%' || LOWER(?) || '%')) \r\n" + //
                "      AND ((? = 'Admin') OR (? = 'Scanner' AND CYCLE_ID IN (SELECT CYCLE_ID FROM CIM_CYCLE_MEMBERS WHERE MEMBER_ID = ?)))\r\n"
                + //
                "ORDER BY DATE_TIME DESC\r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> cycle = new HashMap<>();

            cycle.put("cycleId", rs.getString("CYCLE_ID"));
            cycle.put("cycleNo", rs.getString("CYCLE_NO"));
            cycle.put("status", rs.getString("STATUS"));
            cycle.put("boxNo", rs.getString("BOXES"));
            cycle.put("totalBox", rs.getString("TOTAL_BOX"));
            cycle.put("foundBox", rs.getString("FOUND_BOX"));
            cycle.put("userName", rs.getString("USER_NAME"));
            cycle.put("submittedDate", rs.getString("SUBMITTED_DATE"));

            return cycle;
        }, fromDate, fromDate, toDate, toDate, search, search, search, roleName, roleName, userId, offset, size);
    }

    public int countCycleForMBPage(String search, String fromDate, String toDate, String roleName, String userId) {
        String sql = "SELECT COUNT(*) AS COUNT_VALUE FROM (\r\n" + //
                "  SELECT A.CYCLE_ID, MAX(A.CYCLE_NO) AS CYCLE_NO, \r\n" + //
                "         MAX(A.STATUS) AS STATUS, \r\n" + //
                "         LISTAGG(C.BOX_NO, ', ') WITHIN GROUP (ORDER BY C.BOX_ID, C.BOX_NO) AS BOXES, \r\n" + //
                "         COUNT(C.CYCLE_BOX_ID) AS TOTAL_BOX, \r\n" + //
                "         COUNT(CASE WHEN C.STATUS = 2 THEN 1 ELSE 0 END) AS FOUND_BOX, \r\n" + //
                "         MAX(B.USER_NAME) KEEP (DENSE_RANK LAST ORDER BY B.DATE_TIME) AS USER_NAME, \r\n" + //
                "         TO_CHAR(MAX(B.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "         MAX(B.DATE_TIME) AS DATE_TIME\r\n" + //
                "  FROM CIM_CYCLE A LEFT JOIN CIM_USER_LOG B ON A.CYCLE_ID = B.TABLE_ID \r\n" + //
                "                   JOIN CIM_CYCLE_BOXES C ON A.CYCLE_ID = C.CYCLE_ID\r\n" + //
                "  WHERE B.TABLE_NAME = 'CIM_CYCLE' \r\n" + //
                "  GROUP BY A.CYCLE_ID \r\n" + //
                ")\r\n" + //
                "WHERE 1 = 1\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (TO_CHAR(DATE_TIME, 'YYYY-MM-DD') >= ?))    --FROM_DATE\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (TO_CHAR(DATE_TIME, 'YYYY-MM-DD') <= ?))    --TO_DATE\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (LOWER(CYCLE_NO) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                              OR (LOWER(BOXES) LIKE '%' || LOWER(?) || '%')) \r\n" + //
                "      AND ((? = 'Admin') OR (? = 'Scanner' AND CYCLE_ID IN (SELECT CYCLE_ID FROM CIM_CYCLE_MEMBERS WHERE MEMBER_ID = ?)))";

        return jdbcTemplate.queryForObject(sql, Integer.class, fromDate, fromDate, toDate, toDate, search, search,
                search, roleName, roleName, userId);
    }

    public Map<String, Object> getMBDashboard(String search, String fromDate, String toDate, String roleName,
            String userId) {
        String sql = "SELECT COUNT(*) AS TOTAL_CYCLE, \r\n" + //
                "       SUM(CASE WHEN STATUS = 1 THEN 1 ELSE 0 END) AS TOTAL_ACTIVE, \r\n" + //
                "       SUM(CASE WHEN STATUS = 2 THEN 1 ELSE 0 END) AS TOTAL_COMPLETE, \r\n" + //
                "       SUM(CASE WHEN STATUS = 3 THEN 1 ELSE 0 END) AS TOTAL_APPROVE, \r\n" + //
                "       SUM(CASE WHEN STATUS = 4 THEN 1 ELSE 0 END) AS TOTAL_REJECT\r\n" + //
                "FROM (\r\n" + //
                "  SELECT A.CYCLE_ID, MAX(A.CYCLE_NO) AS CYCLE_NO, \r\n" + //
                "         MAX(A.STATUS) AS STATUS, \r\n" + //
                "         LISTAGG(C.BOX_NO, ', ') WITHIN GROUP (ORDER BY C.BOX_ID, C.BOX_NO) AS BOXES, \r\n" + //
                "         COUNT(C.CYCLE_BOX_ID) AS TOTAL_BOX, \r\n" + //
                "         COUNT(CASE WHEN C.STATUS = 2 THEN 1 ELSE 0 END) AS FOUND_BOX, \r\n" + //
                "         MAX(B.USER_NAME) KEEP (DENSE_RANK LAST ORDER BY B.DATE_TIME) AS USER_NAME, \r\n" + //
                "         TO_CHAR(MAX(B.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "         MAX(B.DATE_TIME) AS DATE_TIME\r\n" + //
                "  FROM CIM_CYCLE A LEFT JOIN CIM_USER_LOG B ON A.CYCLE_ID = B.TABLE_ID \r\n" + //
                "                   JOIN CIM_CYCLE_BOXES C ON A.CYCLE_ID = C.CYCLE_ID\r\n" + //
                "  WHERE B.TABLE_NAME = 'CIM_CYCLE' \r\n" + //
                "  GROUP BY A.CYCLE_ID \r\n" + //
                ")\r\n" + //
                "WHERE 1 = 1\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (TO_CHAR(DATE_TIME, 'YYYY-MM-DD') >= ?))    --FROM_DATE\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (TO_CHAR(DATE_TIME, 'YYYY-MM-DD') <= ?))    --TO_DATE\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (LOWER(CYCLE_NO) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                              OR (LOWER(BOXES) LIKE '%' || LOWER(?) || '%')) \r\n" + //
                "      AND ((? = 'Admin') OR (? = 'Scanner' AND CYCLE_ID IN (SELECT CYCLE_ID FROM CIM_CYCLE_MEMBERS WHERE MEMBER_ID = ?)))";

        Map<String, Object> map = new HashMap<>();
        jdbcTemplate.query(sql, (rs, rowNum) -> {

            map.put("totalCount", rs.getInt("TOTAL_CYCLE"));
            map.put("activeCount", rs.getInt("TOTAL_ACTIVE"));
            map.put("completeCount", rs.getInt("TOTAL_COMPLETE"));
            map.put("approvedCount", rs.getInt("TOTAL_APPROVE"));
            map.put("rejectedCount", rs.getInt("TOTAL_REJECT"));

            return null;
        }, fromDate, fromDate, toDate, toDate, search, search, search, roleName, roleName, userId);
        return map;
    }

    public List<Map<String, Object>> getListEnvelopByBoxCycle(int page, int size, String cycleId, String boxId) {
        int offset = (page - 1) * size;
        String sql = "WITH \r\n" + //
                "  USER_ACTION AS\r\n" + //
                "    (SELECT A.ID,\r\n" + //
                "            MAX(B.USER_NAME) KEEP (DENSE_RANK LAST ORDER BY B.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(B.DATE_TIME) AS DATE_TIME, \r\n" + //
                "            MAX(B.ACTION_TYPE) KEEP (DENSE_RANK LAST ORDER BY B.ACTION_TYPE) AS ACTION_TYPE\r\n" + //
                "     FROM CIM_CYCLE_ENVELOPE A LEFT JOIN CIM_USER_LOG B ON A.ID = B.TABLE_ID\r\n" + //
                "     WHERE B.TABLE_NAME = 'CIM_CYCLE_ENVELOPE'\r\n" + //
                "     GROUP BY A.ID)\r\n" + //
                "SELECT T.ENV_ID, T.ENV_NO,\r\n" + //
                "       T.CUSTOMER_CIF, T.CUSTOMER_NAME,\r\n" + //
                "       T.STATUS, T.SCAN_STATUS,\r\n" + //
                "       TO_CHAR(T.RECEIVE_DATE, 'YYYY-MM-DD') AS RECEIVE_DATE,\r\n" + //
                "       TO_CHAR(T.REGISTER_DATE, 'YYYY-MM-DD') AS REGISTER_DATE,\r\n" + //
                "       T.RECEIPT_SHEET,\r\n" + //
                "       (SELECT USER_NAME FROM USER_ACTION WHERE ID = T.ID AND ACTION_TYPE = 'SCAN') AS ACTION_BY,\r\n"
                + //
                "       (SELECT TO_CHAR(DATE_TIME, 'YYYY-MM-DD') FROM USER_ACTION WHERE ID = T.ID AND ACTION_TYPE = 'SCAN') AS ACTION_DATE\r\n"
                + //
                "FROM CIM_CYCLE_ENVELOPE T\r\n" + //
                "WHERE T.CYCLE_ID = ? AND BOX_ID = ?\r\n" + //
                "ORDER BY T.ENV_ID ASC\r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> map = new HashMap<>();

            map.put("envId", rs.getString("ENV_ID"));
            map.put("envNo", rs.getString("ENV_NO"));
            map.put("customerCif", rs.getString("CUSTOMER_CIF"));
            map.put("customerName", rs.getString("CUSTOMER_NAME"));
            map.put("status", rs.getString("STATUS"));
            map.put("scanStatus", rs.getString("SCAN_STATUS"));
            map.put("receiveDate", rs.getString("RECEIVE_DATE"));
            map.put("registerDate", rs.getString("REGISTER_DATE"));
            map.put("receiptSheet", rs.getString("RECEIPT_SHEET"));
            map.put("actionBy", rs.getString("ACTION_BY"));
            map.put("actionDate", rs.getString("ACTION_DATE"));

            return map;
        }, cycleId, boxId, offset, size);
    }

    public int countListEnvelopByBoxCycle(String cycleId, String boxId) {
        String sql = "SELECT COUNT(*) AS TOTAL_COUNT \r\n" + //
                "FROM (\r\n" + //
                "  SELECT T.ENV_ID, T.ENV_NO, \r\n" + //
                "         T.CUSTOMER_CIF, T.CUSTOMER_NAME, \r\n" + //
                "         T.STATUS, T.SCAN_STATUS, \r\n" + //
                "         TO_CHAR(T.RECEIVE_DATE, 'YYYY-MM-DD') AS RECEIVE_DATE, \r\n" + //
                "         TO_CHAR(T.REGISTER_DATE, 'YYYY-MM-DD') AS REGISTER_DATE, \r\n" + //
                "         T.RECEIPT_SHEET \r\n" + //
                "  FROM CIM_CYCLE_ENVELOPE T \r\n" + //
                "  WHERE T.CYCLE_ID = ? AND BOX_ID = ? \r\n" + //
                ")\r\n" + //
                "";
        return jdbcTemplate.queryForObject(sql, Integer.class, cycleId, boxId);
    }

    public List<Map<String, Object>> getListEnevelopeByBoxId(int page, int size, String cycleId, String boxId,
            String search) {
        int offset = (page - 1) * size;
        String sql = "SELECT T.CYCLE_ID, T.BOX_ID, T.ENV_ID,\r\n" + //
                "       T.ENV_NO, T.CUSTOMER_CIF, T.CUSTOMER_NAME, T.SCAN_STATUS, T.COMMENTED\r\n" + //
                "FROM CIM_CYCLE_ENVELOPE T, CIM_CYCLE_BOXES V\r\n" + //
                "WHERE T.BOX_ID = V.BOX_ID AND T.CYCLE_ID = V.CYCLE_ID\r\n" + //
                "      AND T.CYCLE_ID = ? AND T.BOX_ID = ? \r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (LOWER(T.ENV_NO) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(T.CUSTOMER_CIF) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(T.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%'))\r\n" + //
                "ORDER BY T.ID DESC\r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> map = new HashMap<>();

            map.put("envId", rs.getString("ENV_ID"));
            map.put("ENV_NO", rs.getString("ENV_NO"));
            map.put("customerCif", rs.getString("CUSTOMER_CIF"));
            map.put("customerName", rs.getString("CUSTOMER_NAME"));
            map.put("scanStatus", rs.getString("SCAN_STATUS"));
            map.put("comment", rs.getString("COMMENTED"));

            return map;
        }, cycleId, boxId, search, search, search, search, offset, size);
    }

    public int countListEnevelopeByBoxId(String cycleId, String boxId, String search) {
        String sql = "SELECT COUNT(*) AS TOTAL_VALUE\r\n" + //
                "FROM CIM_CYCLE_ENVELOPE T, CIM_CYCLE_BOXES V \r\n" + //
                "WHERE T.BOX_ID = V.BOX_ID AND T.CYCLE_ID = V.CYCLE_ID\r\n" + //
                "      AND T.CYCLE_ID = ? AND T.BOX_ID = ? \r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (LOWER(T.ENV_NO) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(T.CUSTOMER_CIF) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(T.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%'))";

        return jdbcTemplate.queryForObject(sql, Integer.class, cycleId, boxId, search, search, search, search);
    }

    public Map<String, Object> getBoxByCycle(String cycleId, String boxId) {
        String sql = "SELECT T.BOX_ID, T.BOX_NO, \r\n" + //
                "       T.VAULT, T.STATUS, \r\n" + //
                "       T.FOUND, T.NOT_FOUND, T.MISSING\r\n" + //
                "FROM CIM_CYCLE_BOXES T \r\n" + //
                "WHERE T.CYCLE_ID = ? AND T.BOX_ID = ? ";

        Map<String, Object> map = new HashMap<>();
        jdbcTemplate.query(sql, (rs, rowNum) -> {

            map.put("boxId", rs.getString("BOX_ID"));
            map.put("boxNo", rs.getString("BOX_NO"));
            map.put("vault", rs.getString("VAULT"));
            map.put("status", rs.getString("STATUS"));
            map.put("found", rs.getString("FOUND"));
            map.put("notFound", rs.getString("NOT_FOUND"));
            map.put("missing", rs.getString("MISSING"));

            return null;
        }, cycleId, boxId);
        return map;
    }

    public Map<String, Object> getEnvelopeDetail(String cycleId, String boxId, String envId) {
        String sql = "SELECT T.CYCLE_ID, T.BOX_ID, T.ENV_ID, \r\n" + //
                "       T.ENV_ID, T.ENV_NO, \r\n" + //
                "       T.CUSTOMER_CIF, T.CUSTOMER_NAME, \r\n" + //
                "       T.STATUS, \r\n" + //
                "       T.SCAN_STATUS, T.COMMENTED, \r\n" + //
                "       (SELECT SUM(AMOUNT_VALUATION) FROM CIM_CYCLE_COLLATERAL WHERE ENV_ID = T.ENV_ID) AS ESTIMATE_VALUE\r\n"
                + //
                "FROM CIM_CYCLE_ENVELOPE T  \r\n" + //
                "WHERE CYCLE_ID = ? AND BOX_ID = ? AND ENV_ID = ?";

        Map<String, Object> map = new HashMap<>();
        jdbcTemplate.query(sql, (rs, rowNum) -> {

            map.put("cycleId", rs.getString("CYCLE_ID"));
            map.put("boxId", rs.getString("BOX_ID"));
            map.put("envId", rs.getString("ENV_ID"));
            map.put("envNo", rs.getString("ENV_NO"));
            map.put("customerCif", rs.getString("CUSTOMER_CIF"));
            map.put("customerName", rs.getString("CUSTOMER_NAME"));
            map.put("status", rs.getString("STATUS"));
            map.put("scanStatus", rs.getString("SCAN_STATUS"));
            map.put("estimateValue", rs.getBigDecimal("ESTIMATE_VALUE"));
            map.put("comment", rs.getString("COMMENTED"));

            return null;
        }, cycleId, boxId, envId);
        return map;
    }

    public Map<String, Object> getEnvByCycleBoxEnvId(String cycleId, String boxId, String envId) {
        String sql = "SELECT T.ID, T.ENV_NO \r\n" + //
                "FROM CIM_CYCLE_ENVELOPE T\r\n" + //
                "WHERE T.CYCLE_ID = ? AND T.BOX_ID = ? AND T.ENV_ID = ? \r\n" + //
                "FETCH FIRST 1 ROW ONLY";

        Map<String, Object> map = new HashMap<>();
        jdbcTemplate.query(sql, (rs, rowNum) -> {

            map.put("id", rs.getString("ID"));
            map.put("envNo", rs.getString("ENV_NO"));

            return null;
        }, cycleId, boxId, envId);
        return map;
    }

    public String getEnvelopeQR(String cycleId, String boxId, String envId) {
        String sql = "SELECT QR_CODE FROM CIM_CYCLE_ENVELOPE "
                + "WHERE CYCLE_ID = ? AND BOX_ID = ? AND ENV_ID = ? "
                + "FETCH FIRST 1 ROW ONLY";

        List<String> results = jdbcTemplate.queryForList(sql, String.class, cycleId, boxId, envId);
        if (results.isEmpty()) {
            return "";
        }
        return results.get(0);
    }
}