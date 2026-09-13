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
    private SimpleJdbcCall cycleEditCall;
    private SimpleJdbcCall cycleApproveCall;
    private SimpleJdbcCall cycleRejectCall;
    private SimpleJdbcCall cycleMembersCreateCall;
    private SimpleJdbcCall cycleMembersEditCall;
    private SimpleJdbcCall cycleBoxesCreateCall;
    private SimpleJdbcCall cycleBoxesEditCall;
    private SimpleJdbcCall cycleUserLogCall;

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
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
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
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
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
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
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
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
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
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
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
                "      AND (? IN ('Admin', 'RMD_Inputter', 'RMD_Authorizer') OR (? IN ('CDS_Inputter', 'CSD_Authorizer') AND T.BRANCH_ID = ?))\r\n"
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
                "      AND (? IN ('Admin', 'RMD_Inputter', 'RMD_Authorizer') OR (? IN ('CDS_Inputter', 'CSD_Authorizer') AND T.BRANCH_ID = ?))";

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
                "       (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = T.BOX_ID) AS BOX_NO, \r\n" + //
                "       T.CAPACITY, T.FOUND, T.OUT, T.NOT_FOUND, \r\n" + //
                "       T.STATUS \r\n" + //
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
            box.put("found", rs.getString("FOUND"));
            box.put("out", rs.getString("OUT"));
            box.put("notFound", rs.getString("NOT_FOUND"));
            box.put("boxStatus", rs.getString("STATUS"));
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

}
