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

import com.main.model.Box;
import com.main.model.UserHistory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.main.utils.Utilities;

import jakarta.annotation.PostConstruct;
import tools.jackson.databind.ObjectMapper;

@Repository
public class BoxRepository {

    private static final Logger log = LoggerFactory.getLogger(BoxRepository.class);

    @Value("${spring.datasource.applicationdb.schema}")
    private String dbSchema;

    @Value("${spring.datasource.applicationdb.catalog-name}")
    private String catalogName;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JdbcTemplate jdbcTemplate;

    private SimpleJdbcCall boxCreateCall;
    private SimpleJdbcCall boxUpdateCall;
    private SimpleJdbcCall boxUserLogCall;

    public BoxRepository(
            @Qualifier("applicationJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    private void init() {
        this.boxCreateCall = boxCreateCall("BOX_CREATE");
        this.boxUpdateCall = boxUpdateCall("BOX_UPDATE");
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
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT_CODE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall boxUpdateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlParameter("IN_VAULT", Types.VARCHAR),
                        new SqlParameter("IN_CAPACITY", Types.VARCHAR),
                        new SqlParameter("IN_NOTED", Types.NVARCHAR),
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
            log.error("Error executing boxCreateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureExceptionWithOutId(e);
        }
    }

    public String boxUserLog(String boxId, String userId, String userName, String actionType, String comment,
            String description, String branchId, String unitCode) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BOX_ID", boxId)
                .addValue("IN_USER_ID", userId)
                .addValue("IN_USER_NAME", userName)
                .addValue("IN_ACTION_TYPE", actionType)
                .addValue("IN_COMMENT", comment)
                .addValue("IN_DESCRIPTION", description)
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT_CODE", unitCode);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = boxUserLogCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing boxUserLogCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String boxUserLog(String boxId, String userId, String userName, String actionType, String comment,
            String description) {
        return boxUserLog(boxId, userId, userName, actionType, comment, description, null, null);
    }

    public String boxUpdate(String boxId, String vault, String capacity, String noted) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BOX_ID", boxId)
                .addValue("IN_VAULT", vault)
                .addValue("IN_CAPACITY", capacity)
                .addValue("IN_NOTED", noted);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = boxUpdateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing boxUpdateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public Box getBoxById(String boxId) {
        String sql = "SELECT T.BOX_ID, T.BOX_NO, T.BRANCH_ID, T.VAULT, T.NOTED, \r\n" + //
                "       T.STATUS, T.QR_CODE, \r\n" + //
                "       T.CAPACITY, \r\n" + //
                "       (SELECT BRANCH_NAME FROM CIM_BRANCH WHERE BRANCH_ID = T.BRANCH_ID) AS BRANCH_NAME, \r\n" + //
                "       (SELECT COUNT(*) FROM CIM_ENVELOPE WHERE BOX_ID = T.BOX_ID AND STATUS IN (10, 12)) AS STORED_ENVELOPE \r\n"
                + //
                "FROM CIM_BOX T \r\n" + //
                "WHERE T.BOX_ID = ?";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            Box box = new Box();

            box.setBoxId(rs.getString("BOX_ID"));
            box.setBoxNo(rs.getString("BOX_NO"));
            box.setBranchId(rs.getString("BRANCH_ID"));
            box.setBranchName(rs.getString("BRANCH_NAME"));
            box.setVault(rs.getString("VAULT"));
            box.setNoted(rs.getString("NOTED"));
            box.setStatus(rs.getString("STATUS"));
            box.setQrContent(rs.getString("QR_CODE"));
            box.setCapacity(rs.getString("CAPACITY"));
            box.setStored(rs.getString("STORED_ENVELOPE"));

            return box;
        }, boxId);
    }

    public List<Box> getListBoxPage(int page, int size, String search, String status, String roleName,
            String branchId) {
        int offSet = (page - 1) * size;
        String sql = "SELECT T.BOX_ID, T.BOX_NO, T.BRANCH_ID, T.VAULT, T.NOTED,\r\n" + //
                "       T.STATUS, T.QR_CODE,\r\n" + //
                "       T.CAPACITY, \r\n" + //
                "       (SELECT BRANCH_NAME FROM CIM_BRANCH WHERE BRANCH_ID = T.BRANCH_ID) AS BRANCH_NAME, \r\n" + //
                "       (SELECT COUNT(*) FROM CIM_ENVELOPE WHERE BOX_ID = T.BOX_ID AND STATUS IN (10, 12)) AS STORED_ENVELOPE \r\n"
                + //
                "FROM CIM_BOX T\r\n" + //
                "WHERE 1 = 1\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR ((UPPER(T.BOX_NO) LIKE '%' || UPPER(?) || '%') \r\n" + //
                "                             OR (UPPER(T.VAULT) LIKE '%' || UPPER(?) || '%')))        \r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (T.STATUS = ?))\r\n" + //
                "      AND ((? = 'Admin') OR (? IN ('CSD_Inputter', 'CSD_Authorizer') AND T.BRANCH_ID = ?))\r\n" + //
                "ORDER BY T.BOX_ID DESC\r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Box box = new Box();

            box.setBoxId(rs.getString("BOX_ID"));
            box.setBoxNo(rs.getString("BOX_NO"));
            box.setBranchId(rs.getString("BRANCH_ID"));
            box.setBranchName(rs.getString("BRANCH_NAME"));
            box.setVault(rs.getString("VAULT"));
            box.setNoted(rs.getString("NOTED"));
            box.setStatus(rs.getString("STATUS"));
            box.setQrContent(rs.getString("QR_CODE"));
            box.setCapacity(rs.getString("CAPACITY"));
            box.setStored(rs.getString("STORED_ENVELOPE"));

            return box;
        }, search, search, search, status, status, roleName, roleName, branchId, offSet, size);
    }

    public int getListBoxPageCount(String search, String status, String roleName,
            String branchId) {
        String sql = "SELECT COUNT(*) AS COUNT_VALUE \r\n" + //
                "FROM CIM_BOX T \r\n" + //
                "WHERE 1 = 1 \r\n" + //
                "      AND ((TRIM(?) IS NULL) OR ((UPPER(T.BOX_NO) LIKE '%' || UPPER(?) || '%') \r\n" + //
                "                             OR (UPPER(T.VAULT) LIKE '%' || UPPER(?) || '%')))  \r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (T.STATUS = ?)) \r\n" + //
                "      AND ((? = 'Admin') OR (? IN ('CSD_Inputter', 'CSD_Authorizer') AND T.BRANCH_ID = ?))";

        return jdbcTemplate.queryForObject(sql, Integer.class, search, search, search, status, status, roleName,
                roleName, branchId);
    }

    public List<UserHistory> getUserHistoriesByBoxId(String boxId) {
        String sql = "SELECT T.USER_ID, T.USER_NAME, TO_CHAR(T.DATE_TIME, 'YYYY-MM-DD HH24:MI:SS')\r\n" + //
                "       AS DATE_TIME,\r\n" + //
                "       T.DESCRIPTION, T.COMMENTED \r\n" + //
                "FROM CIM_USER_LOG T \r\n" + //
                "WHERE T.TABLE_NAME = 'CIM_BOX'\r\n" + //
                "      AND T.TABLE_ID = ?\r\n" + //
                "ORDER BY T.DATE_TIME DESC ";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            UserHistory userHistory = new UserHistory();

            userHistory.setUserId(rs.getString("USER_ID"));
            userHistory.setUserName(rs.getString("USER_NAME"));
            userHistory.setDateTime(rs.getString("DATE_TIME"));
            userHistory.setDescription(rs.getString("DESCRIPTION"));
            userHistory.setCommented(rs.getString("COMMENTED"));

            return userHistory;
        }, boxId);
    }

    public List<Map<String, String>> getActiveBox(String search, String branchId, String roleName) {
        String sql = "SELECT T.BOX_ID, T.BOX_NO\r\n" + //
                "FROM CIM_BOX T\r\n" + //
                "WHERE T.STATUS = 1 \r\n" + //
                "      AND ((? = 'Admin') OR (T.BRANCH_ID = ?))\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (UPPER(T.BOX_NO) LIKE '%' || UPPER(?) || '%')) \r\n" + //
                "ORDER BY T.BOX_NO ASC";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, String> map = new HashMap<>();

            map.put("value", rs.getString("BOX_ID"));
            map.put("text", rs.getString("BOX_NO"));

            return map;
        }, roleName, branchId, search, search);
    }

    public List<Map<String, String>> getAllBoxes(String search) {
        String sql = "SELECT T.BOX_ID, T.BOX_NO\r\n" + //
                "FROM CIM_BOX T\r\n" + //
                "WHERE 1 = 1 \r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (UPPER(T.BOX_NO) LIKE '%' || UPPER(?) || '%'))";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, String> map = new HashMap<>();

            map.put("value", rs.getString("BOX_ID"));
            map.put("text", rs.getString("BOX_NO"));

            return map;
        }, search, search);
    }

}
