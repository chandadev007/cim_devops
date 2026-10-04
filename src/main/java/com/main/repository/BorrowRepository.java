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

import jakarta.annotation.PostConstruct;
import tools.jackson.databind.ObjectMapper;

@Repository
public class BorrowRepository {

    @Value("${spring.datasource.applicationdb.schema}")
    private String dbSchema;

    @Value("${spring.datasource.applicationdb.catalog-name}")
    private String catalogName;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JdbcTemplate jdbcTemplate;

    private SimpleJdbcCall borrowCreateCall;
    private SimpleJdbcCall borrowItemCall;
    private SimpleJdbcCall borrowUserLogCall;
    private SimpleJdbcCall borrowApproveCall;
    private SimpleJdbcCall borrowRejectCall;
    private SimpleJdbcCall borrowEditCall;
    private SimpleJdbcCall borrowItemEditCall;
    private SimpleJdbcCall borrowReturnCall;
    private SimpleJdbcCall borrowEnvValidateCall;

    public BorrowRepository(
            @Qualifier("applicationJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    private void init() {
        this.borrowCreateCall = borrowCreateCall("BORROW_CREATE");
        this.borrowItemCall = borrowItemCall("BORROW_ITEM");
        this.borrowUserLogCall = borrowUserLogCall("BORROW_USER_LOG");
        this.borrowApproveCall = borrowApproveCall("BORROW_APPROVE");
        this.borrowRejectCall = borrowRejectCall("BORROW_REJECT");
        this.borrowEditCall = borrowEditCall("BORROW_EDIT");
        this.borrowItemEditCall = borrowItemEditCall("BORROW_ITEM_EDIT");
        this.borrowReturnCall = borrowReturnCall("BORROW_RETURN");
        this.borrowEnvValidateCall = borrowEnvValidateCall("BORROW_ENV_VALIDATE");
    }

    private SimpleJdbcCall borrowCreateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT", Types.VARCHAR),
                        new SqlParameter("IN_DEPARTMENT", Types.VARCHAR),
                        new SqlParameter("IN_BORROW_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_BORROW_NAME", Types.VARCHAR),
                        new SqlParameter("IN_BORROWER_CIF", Types.VARCHAR),
                        new SqlParameter("IN_PURPOSE", Types.NVARCHAR),
                        new SqlParameter("IN_EX_RETURN_DATE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR),
                        new SqlOutParameter("OUT_ID", Types.VARCHAR));
    }

    private SimpleJdbcCall borrowItemCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BORROW_ID", Types.VARCHAR),
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_DOC_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_DOC_ID", Types.VARCHAR),
                        new SqlParameter("IN_QTY", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall borrowUserLogCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BORROW_ID", Types.VARCHAR),
                        new SqlParameter("IN_USER_ID", Types.VARCHAR),
                        new SqlParameter("IN_USER_NAME", Types.VARCHAR),
                        new SqlParameter("IN_ACTION_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_COMMENT", Types.NVARCHAR),
                        new SqlParameter("IN_DESCRIPTION", Types.VARCHAR),
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT_CODE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall borrowApproveCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BORROW_ID", Types.VARCHAR),
                        new SqlParameter("IN_PHASE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall borrowRejectCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BORROW_ID", Types.VARCHAR),
                        new SqlParameter("IN_PHASE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall borrowEditCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BORROW_ID", Types.VARCHAR),
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT", Types.VARCHAR),
                        new SqlParameter("IN_DEPARTMENT", Types.VARCHAR),
                        new SqlParameter("IN_BORROW_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_BORROW_NAME", Types.VARCHAR),
                        new SqlParameter("IN_BORROWER_CIF", Types.VARCHAR),
                        new SqlParameter("IN_PURPOSE", Types.NVARCHAR),
                        new SqlParameter("IN_EX_RETURN_DATE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall borrowItemEditCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BORROW_ITEM_ID", Types.VARCHAR),
                        new SqlParameter("IN_BORROW_ID", Types.VARCHAR),
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_DOC_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_DOC_ID", Types.VARCHAR),
                        new SqlParameter("IN_QTY", Types.VARCHAR),
                        new SqlParameter("IN_STATUS", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall borrowReturnCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BORROW_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall borrowEnvValidateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_MAIN_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public String borrowCreate(String branchId, String unit, String department, String borrowType, String borrowName,
            String borrowerCif, String purpose, String exReturnDate) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT", unit)
                .addValue("IN_DEPARTMENT", department)
                .addValue("IN_BORROW_TYPE", borrowType)
                .addValue("IN_BORROW_NAME", borrowName)
                .addValue("IN_BORROWER_CIF", borrowerCif)
                .addValue("IN_PURPOSE", purpose)
                .addValue("IN_EX_RETURN_DATE", exReturnDate);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = borrowCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            responseMap.put("out_id", out.get("OUT_ID"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\", \"out_id\": null}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String borrowItem(String borrowId, String envId, String docType, String docId, String qty) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BORROW_ID", borrowId)
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_DOC_TYPE", docType)
                .addValue("IN_DOC_ID", docId)
                .addValue("IN_QTY", qty);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = borrowItemCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String borrowUserLog(String borrowId, String userId, String userName, String actionType, String comment,
            String description, String branchId, String unitCode) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BORROW_ID", borrowId)
                .addValue("IN_USER_ID", userId)
                .addValue("IN_USER_NAME", userName)
                .addValue("IN_ACTION_TYPE", actionType)
                .addValue("IN_COMMENT", comment)
                .addValue("IN_DESCRIPTION", description)
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT_CODE", unitCode);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = borrowUserLogCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String borrowApprove(String borrowId, String phase) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BORROW_ID", borrowId)
                .addValue("IN_PHASE", phase);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = borrowApproveCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String borrowReject(String borrowId, String phase) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BORROW_ID", borrowId)
                .addValue("IN_PHASE", phase);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = borrowRejectCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String borrowEdit(String borrowId, String branchId, String unit, String department, String borrowType,
            String borrowName, String borrowerCif, String purpose, String exReturnDate) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BORROW_ID", borrowId)
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT", unit)
                .addValue("IN_DEPARTMENT", department)
                .addValue("IN_BORROW_TYPE", borrowType)
                .addValue("IN_BORROW_NAME", borrowName)
                .addValue("IN_BORROWER_CIF", borrowerCif)
                .addValue("IN_PURPOSE", purpose)
                .addValue("IN_EX_RETURN_DATE", exReturnDate);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = borrowEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String borrowItemEdit(String borrowItemId, String borrowId, String envId, String docType, String docId,
            String qty, String status) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BORROW_ITEM_ID", borrowItemId)
                .addValue("IN_BORROW_ID", borrowId)
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_DOC_TYPE", docType)
                .addValue("IN_DOC_ID", docId)
                .addValue("IN_QTY", qty)
                .addValue("IN_STATUS", status);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = borrowItemEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String borrowReturn(String borrowId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BORROW_ID", borrowId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = borrowReturnCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String borrowEnvValidate(String envId, String mainId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_MAIN_ID", mainId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = borrowEnvValidateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String borrowEnvValidate(String envId) {
        return borrowEnvValidate(envId, null);
    }

    public Map<String, Object> getBorrowById(String borrowId) {
        String sql = "SELECT T.BORROW_ID, T.BRANCH_ID, \r\n" + //
                "       (SELECT BRANCH_NAME FROM CIM_BRANCH WHERE BRANCH_ID = T.BRANCH_ID) AS BRANCH_NAME, \r\n" + //
                "       T.BORROW_TYPE, T.DEPARTMENT, T.BORROWER_NAME, T.BORROWER_CIF, T.PURPOSE, \r\n" + //
                "       TO_CHAR(T.EX_RETURN_DATE, 'YYYY-MM-DD') AS EX_RETURN_DATE, \r\n" + //
                "       T.STATUS, T.RETURNED \r\n" + //
                "FROM CIM_BORROW T \r\n" + //
                "WHERE T.BORROW_ID = ? ";
        try {
            Map<String, Object> map = new HashMap<>();
            jdbcTemplate.query(sql, (rs, rowNum) -> {

                map.put("borrowId", rs.getString("BORROW_ID"));
                map.put("branchId", rs.getString("BRANCH_ID"));
                map.put("branchName", rs.getString("BRANCH_NAME"));
                map.put("borrowType", rs.getString("BORROW_TYPE"));
                map.put("department", rs.getString("DEPARTMENT"));
                map.put("borrowerName", rs.getString("BORROWER_NAME"));
                map.put("borrowerCif", rs.getString("BORROWER_CIF"));
                map.put("purpose", rs.getString("PURPOSE"));
                map.put("exReturnDate", rs.getString("EX_RETURN_DATE"));
                map.put("status", rs.getString("STATUS"));
                map.put("returned", rs.getString("RETURNED"));

                return null;
            }, borrowId);
            return map;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Map<String, Object>> getEnvelopeByBorrowId(String borrowId) {
        String sql = "SELECT T.ENV_ID \r\n" + //
                "FROM CIM_BORROW_ITEM T \r\n" + //
                "WHERE T.BORROW_ID = ?\r\n" + //
                "GROUP BY T.ENV_ID";

        try {
            return jdbcTemplate.query(sql, (rs, rowNum) -> {
                Map<String, Object> map = new HashMap<>();
                map.put("envId", rs.getString("ENV_ID"));
                return map;
            }, borrowId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Map<String, Object>> getCollateralDocByBorrowId(String borrowId, String envId) {
        String sql = "SELECT A.BORROW_ITEM_ID, B.COLLERTAL_NO, B.COLLERTAL_TYPE, B.ORIGINAL, \r\n" + //
                "       B.QTY AS COLLATERAL_QTY, B.AMOUNT_VALUATION, B.AMOUNT_VALUATION_KHR, \r\n" + //
                "       TO_CHAR(B.ISSUED_DATE, 'YYYY-MM-DD') AS ISSUED_DATE, \r\n" + //
                "       B.T24_COLLATERAL_ID, B.COLLATERAL_STATUS, \r\n" + //
                "       A.QTY \r\n" + //
                "FROM CIM_BORROW_ITEM A, CIM_COLLATERAL B \r\n" + //
                "WHERE A.DOC_ID = B.COLLATERAL_ID \r\n" + //
                "      AND A.DOC_TYPE = 2 \r\n" + //
                "      AND A.BORROW_ID = ? \r\n" + //
                "      AND A.ENV_ID = ?";

        try {
            return jdbcTemplate.query(sql, (rs, rowNum) -> {
                Map<String, Object> map = new HashMap<>();

                map.put("borrowItemId", rs.getString("BORROW_ITEM_ID"));
                map.put("collNo", rs.getString("COLLERTAL_NO"));
                map.put("collType", rs.getString("COLLERTAL_TYPE"));
                map.put("original", rs.getString("ORIGINAL"));
                map.put("collateralQty", rs.getString("COLLATERAL_QTY"));
                map.put("amountValuation", rs.getString("AMOUNT_VALUATION"));
                map.put("amountValuationKhr", rs.getString("AMOUNT_VALUATION_KHR"));
                map.put("issuedDate", rs.getString("ISSUED_DATE"));
                map.put("t24CollateralId", rs.getString("T24_COLLATERAL_ID"));
                map.put("collStatus", rs.getString("COLLATERAL_STATUS"));
                map.put("qty", rs.getString("QTY"));

                return map;
            }, borrowId, envId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Map<String, Object>> getMortgageDocByBorrowId(String borrowId, String envId) {
        String sql = "SELECT A.BORROW_ITEM_ID, B.MORTGAGE_TYPE_ID, \r\n" + //
                "       (SELECT MORTGAGE_TYPE_NAME FROM CIM_MORTGAGE_TYPE WHERE MORTGAGE_TYPE_ID = B.MORTGAGE_TYPE_ID) AS MORTGAGE_TYPE_NAME, \r\n"
                + //
                "       B.QTY AS MORTGAGE_QTY, B.MORTGAGE_REF, B.ORIGINAL, B.TRUE_COPY, B.COPY_SIGN, B.COPY, \r\n" + //
                "       B.MORTGAGE_STATUS, \r\n" + //
                "       A.QTY \r\n" + //
                "FROM CIM_BORROW_ITEM A, CIM_MORTGAGE B \r\n" + //
                "WHERE A.DOC_ID = B.MORTGAGE_ID \r\n" + //
                "      AND A.DOC_TYPE = 1 \r\n" + //
                "      AND A.BORROW_ID = ? \r\n" + //
                "      AND A.ENV_ID = ?";

        try {
            return jdbcTemplate.query(sql, (rs, rowNum) -> {
                Map<String, Object> map = new HashMap<>();

                map.put("borrowItemId", rs.getString("BORROW_ITEM_ID"));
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
            }, borrowId, envId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<UserHistory> getUserHistoriesByBorrowId(String borrowId) {
        String sql = "SELECT T.USER_ID, T.USER_NAME, TO_CHAR(T.DATE_TIME, 'YYYY-MM-DD HH24:MI:SS')\r\n" + //
                "AS DATE_TIME,\r\n" + //
                "T.DESCRIPTION, T.COMMENTED\r\n" + //
                "FROM CIM_USER_LOG T\r\n" + //
                "WHERE T.TABLE_NAME = 'CIM_BORROW'\r\n" + //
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
        }, borrowId);
    }

}
