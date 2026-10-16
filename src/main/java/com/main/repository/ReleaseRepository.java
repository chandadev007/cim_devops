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

import com.main.model.UserHistory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.main.utils.Utilities;

import jakarta.annotation.PostConstruct;
import tools.jackson.databind.ObjectMapper;

@Repository
public class ReleaseRepository {

    private static final Logger log = LoggerFactory.getLogger(ReleaseRepository.class);

    @Value("${spring.datasource.applicationdb.schema}")
    private String dbSchema;

    @Value("${spring.datasource.applicationdb.catalog-name}")
    private String catalogName;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JdbcTemplate jdbcTemplate;

    private SimpleJdbcCall releaseCreateCall;
    private SimpleJdbcCall releaseEditCall;
    private SimpleJdbcCall releaseApproveCall;
    private SimpleJdbcCall releaseRejectCall;
    private SimpleJdbcCall releaseUserLogCall;
    private SimpleJdbcCall releaseItemCall;
    private SimpleJdbcCall releaseItemEditCall;

    public ReleaseRepository(
            @Qualifier("applicationJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    private void init() {
        this.releaseCreateCall = releaseCreateCall("RELEASE_CREATE");
        this.releaseEditCall = releaseEditCall("RELEASE_EDIT");
        this.releaseApproveCall = releaseApproveCall("RELEASE_APPROVE");
        this.releaseRejectCall = releaseRejectCall("RELEASE_REJECT");
        this.releaseUserLogCall = releaseUserLogCall("RELEASE_USER_LOG");
        this.releaseItemCall = releaseItemCall("RELEASE_ITEM");
        this.releaseItemEditCall = releaseItemEditCall("RELEASE_ITEM_EDIT");
    }

    private SimpleJdbcCall releaseCreateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT", Types.VARCHAR),
                        new SqlParameter("IN_REASON", Types.NVARCHAR),
                        new SqlParameter("IN_RELEASE_DATE", Types.VARCHAR),
                        new SqlParameter("IN_CUSTOMER_CIF", Types.VARCHAR),
                        new SqlParameter("IN_RELEASE_TYPE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR),
                        new SqlOutParameter("OUT_ID", Types.VARCHAR));
    }

    private SimpleJdbcCall releaseEditCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_RELEASE_ID", Types.VARCHAR),
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT", Types.VARCHAR),
                        new SqlParameter("IN_REASON", Types.NVARCHAR),
                        new SqlParameter("IN_RELEASE_DATE", Types.VARCHAR),
                        new SqlParameter("IN_CUSTOMER_CIF", Types.VARCHAR),
                        new SqlParameter("IN_RELEASE_TYPE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall releaseApproveCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_RELEASE_ID", Types.VARCHAR),
                        new SqlParameter("IN_PHASE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall releaseRejectCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_RELEASE_ID", Types.VARCHAR),
                        new SqlParameter("IN_PHASE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall releaseUserLogCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_RELEASE_ID", Types.VARCHAR),
                        new SqlParameter("IN_USER_ID", Types.VARCHAR),
                        new SqlParameter("IN_USER_NAME", Types.VARCHAR),
                        new SqlParameter("IN_ACTION_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_COMMENT", Types.NVARCHAR),
                        new SqlParameter("IN_DESCRIPTION", Types.VARCHAR),
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT_CODE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall releaseItemCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_RELEASE_ID", Types.VARCHAR),
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_DOC_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_DOC_ID", Types.VARCHAR),
                        new SqlParameter("IN_QTY", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall releaseItemEditCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_RELEASE_ITEM_ID", Types.VARCHAR),
                        new SqlParameter("IN_RELEASE_ID", Types.VARCHAR),
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_DOC_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_DOC_ID", Types.VARCHAR),
                        new SqlParameter("IN_QTY", Types.VARCHAR),
                        new SqlParameter("IN_STATUS", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public String releaseCreate(String branchId, String unit, String reason, String releaseDate, String customerCif,
            String releaseType) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT", unit)
                .addValue("IN_REASON", reason)
                .addValue("IN_RELEASE_DATE", releaseDate)
                .addValue("IN_CUSTOMER_CIF", customerCif)
                .addValue("IN_RELEASE_TYPE", releaseType);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = releaseCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            responseMap.put("out_id", out.get("OUT_ID"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing releaseCreateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureExceptionWithOutId(e);
        }
    }

    public String releaseEdit(String releaseId, String branchId, String unit, String reason, String releaseDate,
            String customerCif, String releaseType) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_RELEASE_ID", releaseId)
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT", unit)
                .addValue("IN_REASON", reason)
                .addValue("IN_RELEASE_DATE", releaseDate)
                .addValue("IN_CUSTOMER_CIF", customerCif)
                .addValue("IN_RELEASE_TYPE", releaseType);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = releaseEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing releaseEditCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String releaseApprove(String releaseId, String phase) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_RELEASE_ID", releaseId)
                .addValue("IN_PHASE", phase);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = releaseApproveCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing releaseApproveCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String releaseReject(String releaseId, String phase) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_RELEASE_ID", releaseId)
                .addValue("IN_PHASE", phase);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = releaseRejectCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing releaseRejectCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String releaseUserLog(String releaseId, String userId, String userName, String actionType, String comment,
            String description, String branchId, String unitCode) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_RELEASE_ID", releaseId)
                .addValue("IN_USER_ID", userId)
                .addValue("IN_USER_NAME", userName)
                .addValue("IN_ACTION_TYPE", actionType)
                .addValue("IN_COMMENT", comment)
                .addValue("IN_DESCRIPTION", description)
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT_CODE", unitCode);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = releaseUserLogCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing releaseUserLogCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String releaseUserLog(String releaseId, String userId, String userName, String actionType, String comment,
            String description) {
        return releaseUserLog(releaseId, userId, userName, actionType, comment, description, null, null);
    }

    public String releaseItem(String releaseId, String envId, String docType, String docId, String qty) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_RELEASE_ID", releaseId)
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_DOC_TYPE", docType)
                .addValue("IN_DOC_ID", docId)
                .addValue("IN_QTY", qty);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = releaseItemCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing releaseItemCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String releaseItem(String releaseId, String envId, String docType, String docId) {
        return releaseItem(releaseId, envId, docType, docId, "");
    }

    public String releaseItemEdit(String releaseItemId, String releaseId, String envId, String docType, String docId,
            String qty, String status) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_RELEASE_ITEM_ID", releaseItemId)
                .addValue("IN_RELEASE_ID", releaseId)
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_DOC_TYPE", docType)
                .addValue("IN_DOC_ID", docId)
                .addValue("IN_QTY", qty)
                .addValue("IN_STATUS", status);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = releaseItemEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing releaseItemEditCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String releaseItemEdit(String releaseItemId, String releaseId, String envId, String docType, String docId,
            String status) {
        return releaseItemEdit(releaseItemId, releaseId, envId, docType, docId, "", status);
    }

    public List<UserHistory> getUserHistoriesByReleaseId(String releaseId) {
        String sql = "SELECT T.USER_ID, T.USER_NAME, TO_CHAR(T.DATE_TIME, 'YYYY-MM-DD HH24:MI:SS')\r\n" + //
                "AS DATE_TIME,\r\n" + //
                "T.DESCRIPTION, T.COMMENTED\r\n" + //
                "FROM CIM_USER_LOG T\r\n" + //
                "WHERE T.TABLE_NAME = 'CIM_RELEASE' \r\n" + //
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
        }, releaseId);
    }

    public Map<String, Object> getReleaseDetailsById(String releaseId) {
        String sql = "SELECT T.RELEASE_ID, T.BRANCH_ID, \r\n" + //
                "       (SELECT BRANCH_NAME FROM CIM_BRANCH WHERE BRANCH_ID = T.BRANCH_ID) AS BRANCH_NAME, \r\n" + //
                "       T.UNIT_CODE, \r\n" + //
                "       (SELECT UNIT_NAME FROM CIM_UNIT WHERE UNIT_ACRONYM = T.UNIT_CODE) AS UNIT_NAME, \r\n" + //
                "       T.RELEASE_TYPE, T.REASON, \r\n" + //
                "       TO_CHAR(T.RELEASE_DATE, 'YYYY-MM-DD') AS RELEASE_DATE, \r\n" + //
                "       T.CUSTOMER_CIF, T.STATUS\r\n" + //
                "FROM CIM_RELEASE T \r\n" + //
                "WHERE T.RELEASE_ID = ?";

        Map<String, Object> map = new HashMap<>();
        jdbcTemplate.query(sql, (rs, rowNum) -> {

            map.put("releaseId", rs.getString("RELEASE_ID"));
            map.put("branchId", rs.getString("BRANCH_ID"));
            map.put("branchName", rs.getString("BRANCH_NAME"));
            map.put("unitCode", rs.getString("UNIT_CODE"));
            map.put("unitName", rs.getString("UNIT_NAME"));
            map.put("releaseType", rs.getString("RELEASE_TYPE"));
            map.put("reason", rs.getString("REASON"));
            map.put("releaseDate", rs.getString("RELEASE_DATE"));
            map.put("customerCif", rs.getString("CUSTOMER_CIF"));
            map.put("status", rs.getString("STATUS"));

            return null;
        }, releaseId);
        return map;
    }

    public List<Map<String, Object>> getEnvelopesByReleaseId(String releaseId) {
        String sql = "SELECT T.ENV_ID \r\n" + //
                "FROM CIM_RELEASE_ITEM T \r\n" + //
                "WHERE T.RELEASE_ID = ? \r\n" + //
                "GROUP BY T.ENV_ID";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> map = new HashMap<>();
            map.put("envId", rs.getString("ENV_ID"));
            return map;
        }, releaseId);
    }

    public List<Map<String, Object>> getMortgageDocsByReleaseId(String releaseId, String envId) {
        String sql = "SELECT A.RELEASE_ITEM_ID, B.MORTGAGE_TYPE_ID, \r\n" + //
                "       (SELECT MORTGAGE_TYPE_NAME FROM CIM_MORTGAGE_TYPE WHERE MORTGAGE_TYPE_ID = B.MORTGAGE_TYPE_ID) AS MORTGAGE_TYPE_NAME,\r\n"
                + //
                "       B.QTY AS MORTGAGE_QTY, B.MORTGAGE_REF, B.ORIGINAL, B.TRUE_COPY, B.COPY_SIGN, B.COPY,\r\n" + //
                "       B.MORTGAGE_STATUS, A.QTY\r\n" + //
                "FROM CIM_RELEASE_ITEM A, CIM_MORTGAGE B\r\n" + //
                "WHERE A.DOC_ID = B.MORTGAGE_ID\r\n" + //
                "      AND A.DOC_TYPE = 1\r\n" + //
                "      AND A.RELEASE_ID = ?\r\n" + //
                "      AND A.ENV_ID = ? ";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> map = new HashMap<>();

            map.put("releaseItemId", rs.getString("RELEASE_ITEM_ID"));
            map.put("mortgageTypeId", rs.getString("MORTGAGE_TYPE_ID"));
            map.put("mortgageTypeName", rs.getString("MORTGAGE_TYPE_NAME"));
            map.put("mortgageQty", rs.getString("MORTGAGE_QTY"));
            map.put("mortgageRef", rs.getString("MORTGAGE_REF"));
            map.put("original", rs.getString("ORIGINAL"));
            map.put("trueCopy", rs.getString("TRUE_COPY"));
            map.put("copySign", rs.getString("COPY_SIGN"));
            map.put("copy", rs.getString("COPY"));
            map.put("mortStatus", rs.getString("MORTGAGE_STATUS"));
            map.put("qty", rs.getString("QTY"));

            return map;
        }, releaseId, envId);
    }

    public List<Map<String, Object>> getCollateralDocsByReleaseId(String releaseId, String envId) {
        String sql = "SELECT A.RELEASE_ITEM_ID, B.COLLERTAL_NO, B.COLLERTAL_TYPE, B.ORIGINAL,\r\n" + //
                "       B.QTY AS COLLATERAL_QTY, B.AMOUNT_VALUATION, B.AMOUNT_VALUATION_KHR, \r\n" + //
                "       TO_CHAR(B.ISSUED_DATE, 'YYYY-MM-DD') AS ISSUED_DATE,\r\n" + //
                "       B.T24_COLLATERAL_ID, B.COLLATERAL_STATUS, A.QTY\r\n" + //
                "FROM CIM_RELEASE_ITEM A, CIM_COLLATERAL B\r\n" + //
                "WHERE A.DOC_ID = B.COLLATERAL_ID\r\n" + //
                "      AND A.DOC_TYPE = 2\r\n" + //
                "      AND A.RELEASE_ID = ?\r\n" + //
                "      AND A.ENV_ID = ? ";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> map = new HashMap<>();

            map.put("releaseItemId", rs.getString("RELEASE_ITEM_ID"));
            map.put("collateralNo", rs.getString("COLLERTAL_NO"));
            map.put("collateralType", rs.getString("COLLERTAL_TYPE"));
            map.put("original", rs.getString("ORIGINAL"));
            map.put("collateralQty", rs.getString("COLLATERAL_QTY"));
            map.put("amountValuation", rs.getString("AMOUNT_VALUATION"));
            map.put("amountValuationKhr", rs.getString("AMOUNT_VALUATION_KHR"));
            map.put("issuedDate", rs.getString("ISSUED_DATE"));
            map.put("t24CollateralId", rs.getString("T24_COLLATERAL_ID"));
            map.put("collStatus", rs.getString("COLLATERAL_STATUS"));
            map.put("qty", rs.getString("QTY"));

            return map;
        }, releaseId, envId);
    }

}
