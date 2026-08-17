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

import com.main.model.Collateral;
import com.main.model.Envelope;
import com.main.model.Mortgage;
import com.main.model.TemplateSelect;
import com.main.model.UserHistory;

import jakarta.annotation.PostConstruct;
import tools.jackson.databind.ObjectMapper;

@Repository
public class EnvelopeRepository {

    @Value("${spring.datasource.applicationdb.schema}")
    private String dbSchema;

    @Value("${spring.datasource.applicationdb.catalog-name}")
    private String catalogName;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JdbcTemplate jdbcTemplate;

    private SimpleJdbcCall envelopeCreateCall;
    private SimpleJdbcCall envelopeEditCall;
    private SimpleJdbcCall mortgageCreateCall;
    private SimpleJdbcCall mortgageEditCall;
    private SimpleJdbcCall collateralCreateCall;
    private SimpleJdbcCall collateralEditCall;
    private SimpleJdbcCall envelopUserLogCall;
    private SimpleJdbcCall envelopeApproveCall;
    private SimpleJdbcCall envelopeRejectCall;

    public EnvelopeRepository(
            @Qualifier("applicationJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    private void init() {
        this.envelopeCreateCall = createCall("ENVELOPE_CREATE");
        this.envelopeEditCall = editCall("ENVELOPE_EDIT");
        this.mortgageCreateCall = mortgageCreateCall("MORTGAGE_CREATE");
        this.mortgageEditCall = mortgageEditCall("MORTGAGE_EDIT");
        this.collateralCreateCall = collateralCreateCall("COLLATERAL_CREATE");
        this.collateralEditCall = collateralEditCall("COLLATERAL_EDIT");
        this.envelopUserLogCall = envelopUserLogCall("ENVELOP_USER_LOG");
        this.envelopeApproveCall = envelopeApproveCall("ENVELOPE_APPROVE");
        this.envelopeRejectCall = envelopeRejectCall("ENVELOPE_REJECT");
    }

    private SimpleJdbcCall createCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT", Types.VARCHAR),
                        new SqlParameter("IN_CUST_CIF", Types.VARCHAR),
                        new SqlParameter("IN_CUST_NAME", Types.VARCHAR),
                        new SqlParameter("IN_RECEIVE_DATE", Types.VARCHAR),
                        new SqlParameter("IN_REGISTER_DATE", Types.VARCHAR),
                        new SqlParameter("IN_ADDRESS", Types.NVARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR),
                        new SqlOutParameter("OUT_ENV_ID", Types.VARCHAR));
    }

    private SimpleJdbcCall editCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT", Types.VARCHAR),
                        new SqlParameter("IN_CUST_CIF", Types.VARCHAR),
                        new SqlParameter("IN_CUST_NAME", Types.VARCHAR),
                        new SqlParameter("IN_RECEIVE_DATE", Types.VARCHAR),
                        new SqlParameter("IN_REGISTER_DATE", Types.VARCHAR),
                        new SqlParameter("IN_ADDRESS", Types.NVARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall mortgageCreateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_MORTGAGE_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_MORTGAGE_REF", Types.NVARCHAR),
                        new SqlParameter("IN_QTY", Types.VARCHAR),
                        new SqlParameter("IN_ORIGINAL", Types.VARCHAR),
                        new SqlParameter("IN_TRUE_COPY", Types.VARCHAR),
                        new SqlParameter("IN_COPY_SIGN", Types.VARCHAR),
                        new SqlParameter("IN_COPY", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall mortgageEditCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_MORTGAGE_ID", Types.VARCHAR),
                        new SqlParameter("IN_MORTGAGE_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_MORTGAGE_REF", Types.NVARCHAR),
                        new SqlParameter("IN_QTY", Types.VARCHAR),
                        new SqlParameter("IN_ORIGINAL", Types.VARCHAR),
                        new SqlParameter("IN_TRUE_COPY", Types.VARCHAR),
                        new SqlParameter("IN_COPY_SIGN", Types.VARCHAR),
                        new SqlParameter("IN_COPY", Types.VARCHAR),
                        new SqlParameter("IN_STATUS", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall collateralCreateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_NO", Types.NVARCHAR),
                        new SqlParameter("IN_COLLATERAL_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_ORIGINAL", Types.VARCHAR),
                        new SqlParameter("IN_QTY", Types.VARCHAR),
                        new SqlParameter("IN_AMOUNT_VALUATION", Types.VARCHAR),
                        new SqlParameter("IN_ISSUED_DATE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall collateralEditCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_NO", Types.NVARCHAR),
                        new SqlParameter("IN_COLLATERAL_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_ORIGINAL", Types.VARCHAR),
                        new SqlParameter("IN_QTY", Types.VARCHAR),
                        new SqlParameter("IN_AMOUNT_VALUATION", Types.VARCHAR),
                        new SqlParameter("IN_ISSUED_DATE", Types.VARCHAR),
                        new SqlParameter("IN_STATUS", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall envelopUserLogCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_USER_ID", Types.VARCHAR),
                        new SqlParameter("IN_USER_NAME", Types.VARCHAR),
                        new SqlParameter("IN_ACTION_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_COMMENT", Types.NVARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall envelopeApproveCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_PHASE", Types.VARCHAR),
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall envelopeRejectCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_PHASE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public String evelopeCreate(String branchId, String unit, String custCif, String custName,
            String receiveDate, String registerDate, String address) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT", unit)
                .addValue("IN_CUST_CIF", custCif)
                .addValue("IN_CUST_NAME", custName)
                .addValue("IN_RECEIVE_DATE", receiveDate)
                .addValue("IN_REGISTER_DATE", registerDate)
                .addValue("IN_ADDRESS", address);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = envelopeCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            responseMap.put("out_env_id", out.get("OUT_ENV_ID"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\", \"out_entries_id\": null}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String envelopeEdit(String envId, String branchId, String unit, String custCif, String custName,
            String receiveDate, String registerDate, String address) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT", unit)
                .addValue("IN_CUST_CIF", custCif)
                .addValue("IN_CUST_NAME", custName)
                .addValue("IN_RECEIVE_DATE", receiveDate)
                .addValue("IN_REGISTER_DATE", registerDate)
                .addValue("IN_ADDRESS", address);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = envelopeEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String mortgageCreate(String envId, String mortgageType, String mortgageRef, String qty,
            String original, String trueCopy, String copySign, String copy) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_MORTGAGE_TYPE", mortgageType)
                .addValue("IN_MORTGAGE_REF", mortgageRef)
                .addValue("IN_QTY", qty)
                .addValue("IN_ORIGINAL", original)
                .addValue("IN_TRUE_COPY", trueCopy)
                .addValue("IN_COPY_SIGN", copySign)
                .addValue("IN_COPY", copy);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = mortgageCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String mortgageEdit(String envId, String mortgageId, String mortgageType, String mortgageRef, String qty,
            String original, String trueCopy, String copySign, String copy, String status) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_MORTGAGE_ID", mortgageId)
                .addValue("IN_MORTGAGE_TYPE", mortgageType)
                .addValue("IN_MORTGAGE_REF", mortgageRef)
                .addValue("IN_QTY", qty)
                .addValue("IN_ORIGINAL", original)
                .addValue("IN_TRUE_COPY", trueCopy)
                .addValue("IN_COPY_SIGN", copySign)
                .addValue("IN_COPY", copy)
                .addValue("IN_STATUS", status);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = mortgageEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String collateralCreate(String envId, String collateralNo, String collateralType, String original,
            String qty, String amountValuation, String issuedDate) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_COLLATERAL_NO", collateralNo)
                .addValue("IN_COLLATERAL_TYPE", collateralType)
                .addValue("IN_ORIGINAL", original)
                .addValue("IN_QTY", qty)
                .addValue("IN_AMOUNT_VALUATION", amountValuation)
                .addValue("IN_ISSUED_DATE", issuedDate);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = collateralCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String collateralEdit(String envId, String collateralId, String collateralNo, String collateralType,
            String original, String qty, String amountValuation, String issuedDate, String status) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_COLLATERAL_ID", collateralId)
                .addValue("IN_COLLATERAL_NO", collateralNo)
                .addValue("IN_COLLATERAL_TYPE", collateralType)
                .addValue("IN_ORIGINAL", original)
                .addValue("IN_QTY", qty)
                .addValue("IN_AMOUNT_VALUATION", amountValuation)
                .addValue("IN_ISSUED_DATE", issuedDate)
                .addValue("IN_STATUS", status);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = collateralEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String envelopUserLog(String envId, String userId, String userName, String actionType, String comment) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_USER_ID", userId)
                .addValue("IN_USER_NAME", userName)
                .addValue("IN_ACTION_TYPE", actionType)
                .addValue("IN_COMMENT", comment);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = envelopUserLogCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String envelopeApprove(String envId, String phase, String boxId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_PHASE", phase)
                .addValue("IN_BOX_ID", boxId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = envelopeApproveCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public String envelopeReject(String envId, String phase) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_PHASE", phase);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = envelopeRejectCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            return String.format("{\"p_result\": \"exception: %s\"}",
                    e.getMessage().replace("\"", "\\\""));
        }
    }

    public Envelope getEnvelopeById(String envId) {
        String sql = "SELECT T.ENV_ID, T.ENV_NO, T.BRANCH_ID, T.UNIT_ACRONYM, \r\n" + //
                "       T.CUSTOMER_CIF, T.CUSTOMER_NAME, T.ADDRESS, \r\n" + //
                "       TO_CHAR(T.RECEIVE_DATE, 'YYYY-MM-DD') AS RECEIVE_DATE, \r\n" + //
                "       TO_CHAR(T.REGISTER_DATE, 'YYYY-MM-DD') AS REGISTER_DATE,\r\n" + //
                "       T.BOX_ID, T.RECEIPT_SHEET,\r\n" + //
                "       T.STATUS\r\n" + //
                "FROM CIM_ENVELOPE T \r\n" + //
                "WHERE T.ENV_ID = ?";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            Envelope envelope = new Envelope();

            envelope.setId(rs.getString("ENV_ID"));
            envelope.setEnvNo(rs.getString("ENV_NO"));
            envelope.setBranchId(rs.getString("BRANCH_ID"));
            envelope.setUnitCode(rs.getString("UNIT_ACRONYM"));
            envelope.setCustomerCif(rs.getString("CUSTOMER_CIF"));
            envelope.setCustomerName(rs.getString("CUSTOMER_NAME"));
            envelope.setReceiveDate(rs.getString("RECEIVE_DATE"));
            envelope.setRegisterDate(rs.getString("REGISTER_DATE"));
            envelope.setBoxId(rs.getString("BOX_ID"));
            envelope.setStatus(rs.getString("STATUS"));
            envelope.setReceiptSheet(rs.getString("RECEIPT_SHEET"));
            envelope.setAddress(rs.getString("ADDRESS"));

            return envelope;
        }, envId);
    }

    public List<Mortgage> getMortgagesByEnvId(String envId) {
        String sql = "SELECT T.MORTGAGE_ID, T.MORTGAGE_TYPE_ID, T.MORTGAGE_REF, \r\n" + //
                "       T.QTY, T.ORIGINAL, T.TRUE_COPY, T.COPY_SIGN, T.COPY\r\n" + //
                "FROM CIM_MORTGAGE T\r\n" + //
                "WHERE T.ENV_ID = ?";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Mortgage mortgage = new Mortgage();

            mortgage.setMortgageId(rs.getString("MORTGAGE_ID"));
            mortgage.setMortgageType(rs.getString("MORTGAGE_TYPE_ID"));
            mortgage.setMortgageRef(rs.getString("MORTGAGE_REF"));
            mortgage.setQty(rs.getString("QTY"));
            mortgage.setOriginal(rs.getString("ORIGINAL"));
            mortgage.setTrueCopy(rs.getString("TRUE_COPY"));
            mortgage.setCopySign(rs.getString("COPY_SIGN"));
            mortgage.setCopy(rs.getString("COPY"));

            return mortgage;
        }, envId);
    }

    public List<Collateral> getCollateralsByEnvId(String envId) {
        String sql = "SELECT T.COLLATERAL_ID, T.COLLERTAL_NO, T.COLLERTAL_TYPE, \r\n" + //
                "       T.ORIGINAL, T.QTY, T.AMOUNT_VALUATION, \r\n" + //
                "       TO_CHAR(T.ISSUED_DATE, 'YYYY-MM-DD') AS ISSUED_DATE\r\n" + //
                "FROM CIM_COLLATERAL T\r\n" + //
                "WHERE T.ENV_ID = ?";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Collateral collateral = new Collateral();

            collateral.setCollateralId(rs.getString("COLLATERAL_ID"));
            collateral.setCollateralNo(rs.getString("COLLERTAL_NO"));
            collateral.setCollateralType(rs.getString("COLLERTAL_TYPE"));
            collateral.setOriginal(rs.getString("ORIGINAL"));
            collateral.setQty(rs.getString("QTY"));
            collateral.setAmountValuation(rs.getString("AMOUNT_VALUATION"));
            collateral.setIssuedDate(rs.getString("ISSUED_DATE"));

            return collateral;
        }, envId);
    }

    public List<UserHistory> getUserHistoriesByEnvId(String envId) {
        String sql = "SELECT T.USER_ID, T.USER_NAME, TO_CHAR(T.DATE_TIME, 'YYYY-MM-DD HH24:MI:SS')\r\n" + //
                "AS DATE_TIME,\r\n" + //
                "T.DESCRIPTION, T.COMMENTED\r\n" + //
                "FROM CIM_USER_LOG T\r\n" + //
                "WHERE T.TABLE_NAME = 'CIM_ENVELOPE'\r\n" + //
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
        }, envId);
    }

    public List<TemplateSelect> getMortgageType(String search) {
        String sql = "SELECT T.MORTGAGE_TYPE_ID, T.MORTGAGE_TYPE_NAME \r\n" + //
                "FROM CIM_MORTGAGE_TYPE T \r\n" + //
                "WHERE 1 = 1\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (LOWER(T.MORTGAGE_TYPE_NAME) LIKE '%' || LOWER(?) || '%'))";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            TemplateSelect select = new TemplateSelect();

            select.setText(rs.getString("MORTGAGE_TYPE_NAME"));
            select.setValue(rs.getString("MORTGAGE_TYPE_ID"));

            return select;
        }, search, search);
    }

    public List<Envelope> getEnvelopPageList(int page, int size, String search, String roleName, String status,
            String branchId,
            String unitCode, String userId) {

        int offSet = (page - 1) * size;
        String sql = "SELECT T.ENV_ID, MAX(T.ENV_NO) AS ENV_NO, MAX(T.RECEIPT_SHEET) AS RECEIPT_SHEET, \r\n" + //
                "       MAX(T.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(T.CUSTOMER_NAME) AS CUSTOMER_NAME, \r\n" + //
                "       MAX(T.BOX_ID) AS BOX_ID, \r\n" + //
                "       MAX(T.STATUS) AS STATUS\r\n" + //
                "FROM CIM_ENVELOPE T LEFT JOIN CIM_USER_LOG V ON T.ENV_ID = V.TABLE_ID\r\n" + //
                "WHERE V.TABLE_NAME = 'CIM_ENVELOPE' \r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (LOWER(T.ENV_NO) LIKE '%' || LOWER(?) || '%'))                      --ENV_NO\r\n"
                + //
                "      AND ((TRIM(?) IS NULL) OR (LOWER(T.RECEIPT_SHEET) LIKE '%' || LOWER(?) || '%'))               --RECEIPT_NO\r\n"
                + //
                "      AND ((TRIM(?) IS NULL) OR (T.CUSTOMER_CIF LIKE '%' || ? || '%'))                              --CUSTOMER_CIF \r\n"
                + //
                "      AND ((TRIM(?) IS NULL) OR (LOWER(T.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%'))               --CUSTOMER_NAME \r\n"
                + //
                "      AND ((TRIM(?) IS NULL) OR (LOWER(?) = LOWER('REGISTER') AND T.STATUS = 1)                     --STATUS\r\n"
                + //
                "                              OR (LOWER(?) = LOWER('PROCESSING') AND T.STATUS IN (2, 4, 6, 8))\r\n" + //
                "                              OR (LOWER(?) = LOWER('REJECTED') AND T.STATUS IN (3, 5, 7, 9, 11))  \r\n"
                + //
                "                              OR (LOWER(?) = LOWER('APPROVED') AND T.STATUS = 10))       \r\n" + //
                "      AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND T.UNIT_ACRONYM = ? AND (V.USER_ID = ? AND V.STATUS = 1))  --ROLE \r\n"
                + //
                "                          OR (? = 'ICD_Authorizer' AND T.UNIT_ACRONYM = ? AND T.STATUS > 1)\r\n" + //
                "                          OR (? = 'CMD_Inputter' AND ((V.USER_ID = ? AND V.STATUS IN (4, 5)) AND T.STATUS > 3))\r\n"
                + //
                "                          OR (? = 'CMD_Authorizer' AND T.STATUS > 5)\r\n" + //
                "                          OR (? = 'CSD_Inputter' AND T.BRANCH_ID = ? AND ((V.USER_ID = ? AND V.STATUS IN (8, 9)) AND T.STATUS > 7))\r\n"
                + //
                "                          OR (? = 'CSD_Authorizer' AND T.BRANCH_ID = ?))\r\n" + //
                "GROUP BY T.ENV_ID \r\n" + //
                "ORDER BY T.ENV_ID DESC \r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Envelope envelope = new Envelope();

            envelope.setId(rs.getString("ENV_ID"));
            envelope.setEnvNo(rs.getString("ENV_NO"));
            envelope.setReceiptSheet(rs.getString("RECEIPT_SHEET"));
            envelope.setCustomerCif(rs.getString("CUSTOMER_CIF"));
            envelope.setCustomerName(rs.getString("CUSTOMER_NAME"));
            envelope.setBoxId(rs.getString("BOX_ID"));
            envelope.setStatus(rs.getString("STATUS"));

            return envelope;
        }, search, search, search, search, search, search, search, search, status, status, status, status,
                status, roleName, roleName, unitCode, userId, roleName, unitCode, roleName, userId, roleName, roleName,
                branchId, userId, roleName, branchId, offSet, size);
    }

    public int countEnvelopPageList(String search, String roleName, String status, String branchId,
            String unitCode, String userId) {
        String sql = "SELECT COUNT(*) AS COUNT_VALUE FROM(\r\n" + //
                "  SELECT T.ENV_ID \r\n" + //
                "  FROM CIM_ENVELOPE T LEFT JOIN CIM_USER_LOG V ON T.ENV_ID = V.TABLE_ID\r\n" + //
                "  WHERE V.TABLE_NAME = 'CIM_ENVELOPE'\r\n" + //
                "        AND ((TRIM(?) IS NULL) OR (LOWER(T.ENV_NO) LIKE '%' || LOWER(?) || '%'))                      --ENV_NO\r\n"
                + //
                "        AND ((TRIM(?) IS NULL) OR (LOWER(T.RECEIPT_SHEET) LIKE '%' || LOWER(?) || '%'))               --RECEIPT_NO\r\n"
                + //
                "        AND ((TRIM(?) IS NULL) OR (T.CUSTOMER_CIF LIKE '%' || ? || '%'))                              --CUSTOMER_CIF\r\n"
                + //
                "        AND ((TRIM(?) IS NULL) OR (LOWER(T.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%'))               --CUSTOMER_NAME\r\n"
                + //
                "        AND ((TRIM(?) IS NULL) OR (LOWER(?) = LOWER('REGISTER') AND T.STATUS = 1)                     --STATUS\r\n"
                + //
                "                                OR (LOWER(?) = LOWER('PROCESSING') AND T.STATUS IN (2, 4, 6, 8))\r\n" + //
                "                                OR (LOWER(?) = LOWER('REJECTED') AND T.STATUS IN (3, 5, 7, 9, 11))\r\n"
                + //
                "                                OR (LOWER(?) = LOWER('APPROVED') AND T.STATUS = 10))\r\n" + //
                "        AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND T.UNIT_ACRONYM = ? AND (V.USER_ID = ? AND V.STATUS = 1))  --ROLE\r\n"
                + //
                "                            OR (? = 'ICD_Authorizer' AND T.UNIT_ACRONYM = ? AND T.STATUS > 1)\r\n" + //
                "                            OR (? = 'CMD_Inputter' AND ((V.USER_ID = ? AND V.STATUS IN (4, 5)) AND T.STATUS > 3))\r\n"
                + //
                "                            OR (? = 'CMD_Authorizer' AND T.STATUS > 5)\r\n" + //
                "                            OR (? = 'CSD_Inputter' AND T.BRANCH_ID = ? AND ((V.USER_ID = ? AND V.STATUS IN (8, 9)) AND T.STATUS > 7))\r\n"
                + //
                "                            OR (? = 'CSD_Authorizer' AND T.BRANCH_ID = ?))\r\n" + //
                "  GROUP BY T.ENV_ID \r\n" + //
                ") ";

        return jdbcTemplate.queryForObject(sql, Integer.class,
                search, search, search, search, search, search, search, search, status, status, status, status,
                status, roleName, roleName, unitCode, userId, roleName, unitCode, roleName, userId, roleName, roleName,
                branchId, userId, roleName, branchId);
    }

}