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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.main.utils.Utilities;
import jakarta.annotation.PostConstruct;
import tools.jackson.databind.ObjectMapper;

@Repository
public class EnvelopeRepository {

    private static final Logger log = LoggerFactory.getLogger(EnvelopeRepository.class);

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
    private SimpleJdbcCall updateCollateralNoCall;
    private SimpleJdbcCall collateralValidationCall;
    private SimpleJdbcCall collateralExistCall;
    private SimpleJdbcCall envelopeCheckBoxCall;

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
        this.updateCollateralNoCall = updateCollateralNoCall("UPDATE_COLLATERAL_NO");
        this.collateralValidationCall = collateralValidationCall("COLLATERAL_VALIDATION");
        this.collateralExistCall = collateralExistCall("COLLATERAL_EXIST");
        this.envelopeCheckBoxCall = envelopeCheckBoxCall("ENVELOPE_CHECK_BOX");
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
                        new SqlParameter("IN_AMOUNT_VALUATION_KHR", Types.VARCHAR),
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
                        new SqlParameter("IN_AMOUNT_VALUATION_KHR", Types.VARCHAR),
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
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT_CODE", Types.VARCHAR),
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
                        new SqlParameter("IN_RECEIPT_SHEET", Types.VARCHAR),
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

    private SimpleJdbcCall updateCollateralNoCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_NO", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall collateralValidationCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_COLLATERAL_NO", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall collateralExistCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR),
                        new SqlOutParameter("P_OUTPUT", Types.VARCHAR));
    }

    private SimpleJdbcCall envelopeCheckBoxCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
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
            log.error("Error executing envelopeCreateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureExceptionWithEnvId(e);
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
            log.error("Error executing envelopeEditCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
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
            log.error("Error executing mortgageCreateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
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
            log.error("Error executing mortgageEditCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String collateralCreate(String envId, String collateralNo, String collateralType, String original,
            String qty, String amountValuation, String amountValuationKhr, String issuedDate) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_COLLATERAL_NO", collateralNo)
                .addValue("IN_COLLATERAL_TYPE", collateralType)
                .addValue("IN_ORIGINAL", original)
                .addValue("IN_QTY", qty)
                .addValue("IN_AMOUNT_VALUATION", amountValuation)
                .addValue("IN_AMOUNT_VALUATION_KHR", amountValuationKhr)
                .addValue("IN_ISSUED_DATE", issuedDate);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = collateralCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing collateralCreateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String collateralCreate(String envId, String collateralNo, String collateralType, String original,
            String qty, String amountValuation, String amountValuationKhr, String issuedDate, String collateralStatus) {
        return collateralCreate(envId, collateralNo, collateralType, original, qty, amountValuation, amountValuationKhr,
                issuedDate);
    }

    public String collateralEdit(String envId, String collateralId, String collateralNo, String collateralType,
            String original, String qty, String amountValuation, String amountValuationKhr, String issuedDate,
            String status) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_COLLATERAL_ID", collateralId)
                .addValue("IN_COLLATERAL_NO", collateralNo)
                .addValue("IN_COLLATERAL_TYPE", collateralType)
                .addValue("IN_ORIGINAL", original)
                .addValue("IN_QTY", qty)
                .addValue("IN_AMOUNT_VALUATION", amountValuation)
                .addValue("IN_AMOUNT_VALUATION_KHR", amountValuationKhr)
                .addValue("IN_ISSUED_DATE", issuedDate)
                .addValue("IN_STATUS", status);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = collateralEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing collateralEditCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String envelopUserLog(String envId, String userId, String userName, String actionType, String comment,
            String branchId, String unitCode) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_USER_ID", userId)
                .addValue("IN_USER_NAME", userName)
                .addValue("IN_ACTION_TYPE", actionType)
                .addValue("IN_COMMENT", comment)
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT_CODE", unitCode);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = envelopUserLogCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing envelopUserLogCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String envelopeApprove(String envId, String phase, String boxId, String receiptSheet) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_PHASE", phase)
                .addValue("IN_BOX_ID", boxId)
                .addValue("IN_RECEIPT_SHEET", receiptSheet);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = envelopeApproveCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing envelopeApproveCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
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
            log.error("Error executing envelopeRejectCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String updateCollateralNo(String envId, String collateralId, String collateralNo) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_COLLATERAL_ID", collateralId)
                .addValue("IN_COLLATERAL_NO", collateralNo);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = updateCollateralNoCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing updateCollateralNoCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String collateralValidation(String collateralNo) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_COLLATERAL_NO", collateralNo);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = collateralValidationCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing collateralValidationCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String collateralExist(String envId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = collateralExistCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            responseMap.put("p_output", out.get("P_OUTPUT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing collateralExistCall: {}", e.getMessage(), e);
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("p_result", "exception: " + (e.getMessage() != null ? e.getMessage() : "Database error"));
            fallback.put("p_output", null);
            try {
                return objectMapper.writeValueAsString(fallback);
            } catch (Exception ex) {
                return "{\"p_result\":\"exception: Database error\",\"p_output\":null}";
            }
        }
    }

    public String envelopeCheckBox(String envId, String boxId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_BOX_ID", boxId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = envelopeCheckBoxCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing envelopeCheckBoxCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public Envelope getEnvelopeById(String envId) {
        String sql = "SELECT T.ENV_ID, T.ENV_NO, T.BRANCH_ID, T.UNIT_ACRONYM, \r\n" + //
                "       T.CUSTOMER_CIF, T.CUSTOMER_NAME, T.ADDRESS, \r\n" + //
                "       TO_CHAR(T.RECEIVE_DATE, 'YYYY-MM-DD') AS RECEIVE_DATE, \r\n" + //
                "       TO_CHAR(T.REGISTER_DATE, 'YYYY-MM-DD') AS REGISTER_DATE,\r\n" + //
                "       T.BOX_ID, T.RECEIPT_SHEET,\r\n" + //
                "       (SELECT BRANCH_NAME FROM CIM_BRANCH WHERE BRANCH_ID = T.BRANCH_ID) AS BRANCH_NAME, \r\n" + //
                "       (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = T.BOX_ID) AS BOX_NO, \r\n" + //
                "       T.STATUS, T.QR_CODE\r\n" + //
                "FROM CIM_ENVELOPE T \r\n" + //
                "WHERE T.ENV_ID = ?";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            Envelope envelope = new Envelope();

            envelope.setId(rs.getString("ENV_ID"));
            envelope.setEnvNo(rs.getString("ENV_NO"));
            envelope.setBranchId(rs.getString("BRANCH_ID"));
            envelope.setBranchName(rs.getString("BRANCH_NAME"));
            envelope.setUnitCode(rs.getString("UNIT_ACRONYM"));
            envelope.setCustomerCif(rs.getString("CUSTOMER_CIF"));
            envelope.setCustomerName(rs.getString("CUSTOMER_NAME"));
            envelope.setReceiveDate(rs.getString("RECEIVE_DATE"));
            envelope.setRegisterDate(rs.getString("REGISTER_DATE"));
            envelope.setBoxId(rs.getString("BOX_ID"));
            envelope.setBoxNo(rs.getString("BOX_NO"));
            envelope.setStatus(rs.getString("STATUS"));
            envelope.setReceiptSheet(rs.getString("RECEIPT_SHEET"));
            envelope.setAddress(rs.getString("ADDRESS"));
            envelope.setQrContent(rs.getString("QR_CODE"));

            return envelope;
        }, envId);
    }

    public List<Envelope> getEnvelopeByEnvNo(String envNo) {
        String sql = "SELECT T.ENV_ID, T.ENV_NO, T.BRANCH_ID, T.UNIT_ACRONYM, \r\n" + //
                "       T.CUSTOMER_CIF, T.CUSTOMER_NAME, T.ADDRESS, \r\n" + //
                "       TO_CHAR(T.RECEIVE_DATE, 'YYYY-MM-DD') AS RECEIVE_DATE, \r\n" + //
                "       TO_CHAR(T.REGISTER_DATE, 'YYYY-MM-DD') AS REGISTER_DATE,\r\n" + //
                "       T.BOX_ID, T.RECEIPT_SHEET,\r\n" + //
                "       (SELECT BRANCH_NAME FROM CIM_BRANCH WHERE BRANCH_ID = T.BRANCH_ID) AS BRANCH_NAME, \r\n" + //
                "       (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = T.BOX_ID) AS BOX_NO, \r\n" + //
                "       T.STATUS\r\n" + //
                "FROM CIM_ENVELOPE T \r\n" + //
                "WHERE T.STATUS in (10) AND T.ENV_NO = ?";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Envelope envelope = new Envelope();

            envelope.setId(rs.getString("ENV_ID"));
            envelope.setEnvId(rs.getString("ENV_ID"));
            envelope.setEnvNo(rs.getString("ENV_NO"));
            envelope.setBranchId(rs.getString("BRANCH_ID"));
            envelope.setBranchName(rs.getString("BRANCH_NAME"));
            envelope.setUnitCode(rs.getString("UNIT_ACRONYM"));
            envelope.setCustomerCif(rs.getString("CUSTOMER_CIF"));
            envelope.setCustomerName(rs.getString("CUSTOMER_NAME"));
            envelope.setReceiveDate(rs.getString("RECEIVE_DATE"));
            envelope.setRegisterDate(rs.getString("REGISTER_DATE"));
            envelope.setBoxId(rs.getString("BOX_ID"));
            envelope.setBoxNo(rs.getString("BOX_NO"));
            envelope.setStatus(rs.getString("STATUS"));
            envelope.setReceiptSheet(rs.getString("RECEIPT_SHEET"));
            envelope.setAddress(rs.getString("ADDRESS"));

            return envelope;
        }, envNo);
    }

    public List<Mortgage> getMortgagesByEnvId(String envId) {
        String sql = "SELECT T.MORTGAGE_ID, T.MORTGAGE_TYPE_ID, T.MORTGAGE_REF, \r\n" + //
                "       T.QTY, T.ORIGINAL, T.TRUE_COPY, T.COPY_SIGN, T.COPY, T.MORTGAGE_STATUS\r\n" + //
                "FROM CIM_MORTGAGE T\r\n" + //
                "WHERE T.ENV_ID = ? ORDER BY T.MORTGAGE_ID ASC";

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
            mortgage.setMortStatus(rs.getString("MORTGAGE_STATUS"));

            return mortgage;
        }, envId);
    }

    public List<Collateral> getCollateralsByEnvId(String envId) {
        String sql = "SELECT T.COLLATERAL_ID, T.COLLERTAL_NO, T.COLLERTAL_TYPE, T24_COLLATERAL_ID, \r\n" + //
                "       T.ORIGINAL, T.QTY, T.AMOUNT_VALUATION, T.AMOUNT_VALUATION_KHR, T.COLLATERAL_STATUS,\r\n" + //
                "       TO_CHAR(T.ISSUED_DATE, 'YYYY-MM-DD') AS ISSUED_DATE\r\n" + //
                "FROM CIM_COLLATERAL T\r\n" + //
                "WHERE T.ENV_ID = ? ORDER BY T.COLLATERAL_ID ASC";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Collateral collateral = new Collateral();

            collateral.setCollateralId(rs.getString("COLLATERAL_ID"));
            collateral.setCollateralNo(rs.getString("COLLERTAL_NO"));
            collateral.setCollateralType(rs.getString("COLLERTAL_TYPE"));
            collateral.setOriginal(rs.getString("ORIGINAL"));
            collateral.setQty(rs.getString("QTY"));
            collateral.setAmountValuation(rs.getString("AMOUNT_VALUATION"));
            collateral.setAmountValuationKhr(rs.getString("AMOUNT_VALUATION_KHR"));
            collateral.setIssuedDate(rs.getString("ISSUED_DATE"));
            collateral.setCollStatus(rs.getString("COLLATERAL_STATUS"));
            collateral.setT24CollateralId(rs.getString("T24_COLLATERAL_ID"));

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

    public List<Map<String, Object>> getEnvelopPageList(int page, int size, String search, String status,
            String roleName, String type, String branchId, String unitCode, String userId) {

        int offSet = (page - 1) * size;
        String sql = "WITH ENVELOPE_LIST AS\r\n" + //
                "    (SELECT 'Register' AS ENV_TYPE, T.ENV_ID, MAX(T.ENV_NO) AS ENV_NO, MAX(T.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n"
                + //
                "            MAX(T.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(T.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(T.BOX_ID) AS BOX_ID,\r\n" + //
                "            MAX(T.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(V.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(V.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY V.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(V.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_ENVELOPE T LEFT JOIN CIM_USER_LOG V ON T.ENV_ID = V.TABLE_ID\r\n" + //
                "     WHERE V.TABLE_NAME = 'CIM_ENVELOPE'\r\n" + //
                "           AND T.STATUS IN (10, 12, 13)\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND T.UNIT_ACRONYM = ? AND (V.USER_ID = ? AND V.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND T.UNIT_ACRONYM = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND (V.USER_ID = ? AND V.STATUS IN (4, 5)))\r\n" + //
                "                OR (? = 'CMD_Authorizer')\r\n" + //
                "                OR (? = 'CSD_Inputter' AND T.BRANCH_ID = ? AND (V.USER_ID = ? AND V.STATUS IN (8, 9)))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND T.BRANCH_ID = ?))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND T.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND T.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND T.STATUS IN (10, 12, 13))) \r\n" + //
                "     GROUP BY T.ENV_ID), \r\n" + //
                "  BORROW_ITEM_ENV AS \r\n" + //
                "    (SELECT X.BORROW_ID, X.ENV_ID, \r\n" + //
                "            MAX(Y.ENV_NO) AS ENV_NO,\r\n" + //
                "            MAX(Y.CUSTOMER_CIF) AS CUSTOMER_CIF, \r\n" + //
                "            MAX(Y.CUSTOMER_NAME) AS CUSTOMER_NAME \r\n" + //
                "     FROM CIM_BORROW_ITEM X LEFT JOIN CIM_ENVELOPE Y ON X.ENV_ID = Y.ENV_ID \r\n" + //
                "     GROUP BY X.BORROW_ID, X.ENV_ID), \r\n" + //
                "  BORROW_ENV_LIST AS\r\n" + //
                "    (SELECT BORROW_ID,\r\n" + //
                "            LISTAGG(ENV_NO, ', ') WITHIN GROUP (ORDER BY ENV_NO) AS ENV_NO\r\n" + //
                "     FROM BORROW_ITEM_ENV\r\n" + //
                "     GROUP BY BORROW_ID),\r\n" + //
                "  BORROW_LIST AS\r\n" + //
                "    (SELECT 'Borrow' AS ENV_TYPE, C.BORROW_ID,\r\n" + //
                "            MAX(C.BORROWER_NAME) AS BORROW_NAME,\r\n" + //
                "            MAX(C.BORROWER_CIF) AS BORROWER_CIF, \r\n" + //
                "            MAX(BE.ENV_NO) AS ENV_NO, \r\n" + //
                "            MAX(C.PURPOSE) AS PURPOSE,\r\n" + //
                "            MAX(C.DEPARTMENT) AS DEPARTMENT,\r\n" + //
                "            TO_CHAR(MAX(C.EX_RETURN_DATE), 'YYYY-MM-DD') AS EX_RETURN_DATE,\r\n" + //
                "            MAX(C.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(D.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(D.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY D.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(D.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_BORROW C LEFT JOIN CIM_USER_LOG D ON C.BORROW_ID = D.TABLE_ID \r\n" + //
                "                       JOIN BORROW_ENV_LIST BE ON BE.BORROW_ID = C.BORROW_ID \r\n" + //
                "     WHERE D.TABLE_NAME = 'CIM_BORROW'\r\n" + //
                "           AND C.STATUS IN (10, 14)\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND C.UNIT_CODE = ? AND (D.USER_ID = ? AND D.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND C.UNIT_CODE = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND ((D.USER_ID = ? AND D.STATUS IN (4, 5)) AND C.STATUS >=4 ))\r\n"
                + //
                "                OR (? = 'CMD_Authorizer' AND C.STATUS >= 6)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND C.BRANCH_ID = ? AND ((D.USER_ID = ? AND D.STATUS IN (8, 9)) AND C.STATUS >= 8))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND C.BRANCH_ID = ? AND C.STATUS >= 10))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND C.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND C.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND C.STATUS IN (10, 14))) \r\n" + //
                "     GROUP BY C.BORROW_ID), \r\n" + //
                "  RELEASE_ITEM_ENV AS \r\n" + //
                "    (SELECT RI.RELEASE_ID, RI.ENV_ID, \r\n" + //
                "            MAX(Y.ENV_NO) AS ENV_NO,\r\n" + //
                "            MAX(Y.CUSTOMER_CIF) AS CUSTOMER_CIF, \r\n" + //
                "            MAX(Y.CUSTOMER_NAME) AS CUSTOMER_NAME \r\n" + //
                "     FROM CIM_RELEASE_ITEM RI LEFT JOIN CIM_ENVELOPE Y ON RI.ENV_ID = Y.ENV_ID \r\n" + //
                "     GROUP BY RI.RELEASE_ID, RI.ENV_ID), \r\n" + //
                "  RELEASE_ENV_LIST AS\r\n" + //
                "    (SELECT RELEASE_ID,\r\n" + //
                "            LISTAGG(ENV_NO, ', ') WITHIN GROUP (ORDER BY ENV_NO) AS ENV_NO\r\n" + //
                "     FROM RELEASE_ITEM_ENV\r\n" + //
                "     GROUP BY RELEASE_ID),\r\n" + //
                "  RELEASE_LIST AS\r\n" + //
                "    (SELECT 'Release' AS ENV_TYPE, E.RELEASE_ID,\r\n" + //
                "            TO_CHAR(MAX(E.RELEASE_DATE), 'YYYY-MM-DD') AS RELEASE_DATE,\r\n" + //
                "            MAX(E.REASON) AS REASON,\r\n" + //
                "            MAX(RE.ENV_NO) AS ENV_NO, \r\n" + //
                "            MAX(E.CUSTOMER_CIF) AS CUSTOMER_CIF,\r\n" + //
                "            MAX(CE.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(E.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(F.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(F.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY F.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(F.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_RELEASE E LEFT JOIN CIM_USER_LOG F ON E.RELEASE_ID = F.TABLE_ID\r\n" + //
                "                        LEFT JOIN CIM_ENVELOPE CE ON E.CUSTOMER_CIF = CE.CUSTOMER_CIF \r\n" + //
                "                        JOIN RELEASE_ENV_LIST RE ON RE.RELEASE_ID = E.RELEASE_ID\r\n" + //
                "     WHERE F.TABLE_NAME = 'CIM_RELEASE'\r\n" + //
                "           AND E.STATUS IN (10)\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND E.UNIT_CODE = ? AND (F.USER_ID = ? AND F.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND E.UNIT_CODE = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND ((F.USER_ID = ? AND F.STATUS IN (4, 5)) AND E.STATUS >=4 ))\r\n"
                + //
                "                OR (? = 'CMD_Authorizer' AND E.STATUS >= 6)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND E.BRANCH_ID = ? AND ((F.USER_ID = ? AND F.STATUS IN (8, 9)) AND E.STATUS >= 8))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND E.BRANCH_ID = ? AND E.STATUS >= 10))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND E.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND E.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND E.STATUS IN (10))) \r\n" + //
                "     GROUP BY E.RELEASE_ID),\r\n" + //
                "  MODIFY_LIST AS\r\n" + //
                "    (SELECT 'Modify' AS APPROVAL_TYPE, 'Modify' AS ENV_TYPE, G.MODIFY_ID,\r\n" + //
                "            MAX(CE.ENV_NO) AS ENV_NO,\r\n" + //
                "            MAX(G.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n" + //
                "            MAX(G.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(G.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(G.BOX_ID) AS BOX_ID,\r\n" + //
                "            MAX(G.REQUEST_MODIFY_BY) AS REQUEST_MODIFY_BY,\r\n" + //
                "            MAX(G.REQUEST_MODIFY_DEPARTMENT) AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "            MAX(G.MODIFY_REASON) AS REASON,\r\n" + //
                "            MAX(G.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(H.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(H.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY H.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(H.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_MODIFICATION_REQUEST G LEFT JOIN CIM_USER_LOG H ON G.MODIFY_ID = H.TABLE_ID\r\n" + //
                "                                     LEFT JOIN CIM_ENVELOPE CE ON G.ENV_ID = CE.ENV_ID\r\n" + //
                "     WHERE H.TABLE_NAME = 'CIM_MODIFICATION_REQUEST'\r\n" + //
                "           AND G.STATUS IN (10)\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND G.UNIT_CODE = ? AND (H.USER_ID = ? AND H.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND G.UNIT_CODE = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND (H.USER_ID = ? AND H.STATUS IN (4, 5)))\r\n" + //
                "                OR (? = 'CMD_Authorizer')\r\n" + //
                "                OR (? = 'CSD_Inputter' AND G.BRANCH_ID = ? AND (H.USER_ID = ? AND G.STATUS IN (8, 9)))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND G.BRANCH_ID = ?))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND G.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND G.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND G.STATUS IN (10))) \r\n" + //
                "     GROUP BY G.MODIFY_ID)\r\n" + //
                "SELECT Z.* FROM(\r\n" + //
                "  SELECT EL.ENV_TYPE, TO_CHAR(EL.ENV_ID) AS ENV_ID, EL.ENV_NO, TO_CHAR(EL.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n"
                + //
                "         EL.CUSTOMER_CIF, EL.CUSTOMER_NAME, TO_CHAR(EL.BOX_ID) AS BOX_ID,\r\n" + //
                "         (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = EL.BOX_ID) AS BOX_NO,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON,\r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "         EL.STATUS, EL.SUBMITTED_DATE, EL.USER_NAME, EL.DATE_TIME\r\n" + //
                "  FROM  ENVELOPE_LIST EL\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT BL.ENV_TYPE, '' AS ENV_ID, BL.ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         '' AS CUSTOMER_CIF, '' AS CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         TO_CHAR(BL.BORROW_ID) AS BORROW_ID, TO_CHAR(BL.BORROW_NAME) AS BORROW_NAME,\r\n" + //
                "         TO_CHAR(BL.BORROWER_CIF) AS BORROWER_CIF, TO_CHAR(BL.PURPOSE) AS PURPOSE, TO_CHAR(BL.DEPARTMENT) AS DEPARTMENT,\r\n"
                + //
                "         TO_CHAR(BL.EX_RETURN_DATE) AS EX_RETURN_DATE,\r\n" + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON,\r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "         BL.STATUS, BL.SUBMITTED_DATE, BL.USER_NAME, BL.DATE_TIME\r\n" + //
                "  FROM BORROW_LIST BL\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT RL.ENV_TYPE, '' AS ENV_ID, RL.ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         RL.CUSTOMER_CIF, RL.CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         TO_CHAR(RL.RELEASE_ID) AS RELEASE_ID, RL.RELEASE_DATE, TO_CHAR(RL.REASON) AS REASON,\r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "         RL.STATUS, RL.SUBMITTED_DATE, RL.USER_NAME, RL.DATE_TIME\r\n" + //
                "  FROM RELEASE_LIST RL\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT ML.ENV_TYPE, '' AS ENV_ID, ML.ENV_NO, TO_CHAR(ML.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n" + //
                "         ML.CUSTOMER_CIF, ML.CUSTOMER_NAME, TO_CHAR(ML.BOX_ID) AS BOX_ID,\r\n" + //
                "         (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = ML.BOX_ID) AS BOX_NO,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, TO_CHAR(ML.REASON) AS REASON,\r\n" + //
                "         TO_CHAR(ML.MODIFY_ID) AS MODIFY_ID, ML.REQUEST_MODIFY_BY, ML.REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "         ML.STATUS, ML.SUBMITTED_DATE, ML.USER_NAME, ML.DATE_TIME\r\n" + //
                "  FROM MODIFY_LIST ML\r\n" + //
                ")Z\r\n" + //
                "WHERE 1 = 1\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR ((LOWER(Z.ENV_NO) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(Z.RECEIPT_SHEET) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (Z.CUSTOMER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                             OR (LOWER(Z.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (Z.BORROWER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                             OR (LOWER(Z.BORROW_NAME) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(Z.REASON) LIKE '%' || LOWER(?) || '%')))\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (Z.ENV_TYPE = ?)) \r\n" + //
                "ORDER BY Z.DATE_TIME DESC\r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> envelope = new HashMap<>();

            envelope.put("type", rs.getString("ENV_TYPE"));
            // envelope
            envelope.put("id", rs.getString("ENV_ID"));
            envelope.put("envNo", rs.getString("ENV_NO"));
            envelope.put("receiptSheet", rs.getString("RECEIPT_SHEET"));
            envelope.put("customerCif", rs.getString("CUSTOMER_CIF"));
            envelope.put("customerName", rs.getString("CUSTOMER_NAME"));
            // borrow
            envelope.put("boxId", rs.getString("BOX_ID"));
            envelope.put("boxNo", rs.getString("BOX_NO"));
            envelope.put("borrowId", rs.getString("BORROW_ID"));
            envelope.put("borrowerCif", rs.getString("BORROWER_CIF"));
            envelope.put("borrowName", rs.getString("BORROW_NAME"));
            envelope.put("purpose", rs.getString("PURPOSE"));
            envelope.put("department", rs.getString("DEPARTMENT"));
            envelope.put("exReturnDate", rs.getString("EX_RETURN_DATE"));
            // release
            envelope.put("releaseId", rs.getString("RELEASE_ID"));
            envelope.put("releaseDate", rs.getString("RELEASE_DATE"));
            envelope.put("reason", rs.getString("REASON"));
            // modify
            envelope.put("modifyId", rs.getString("MODIFY_ID"));
            envelope.put("modifyBy", rs.getString("REQUEST_MODIFY_BY"));
            envelope.put("modifyDepartment", rs.getString("REQUEST_MODIFY_DEPARTMENT"));
            // status
            envelope.put("status", rs.getString("STATUS"));
            envelope.put("submittedDate", rs.getString("SUBMITTED_DATE"));
            envelope.put("actionBy", rs.getString("USER_NAME"));

            return envelope;
        }, roleName, roleName, unitCode, userId, roleName, unitCode, roleName, userId, roleName, roleName,
                branchId, userId, roleName, branchId, status, status, status, status, roleName, roleName, unitCode,
                userId, roleName, unitCode, roleName, userId, roleName, roleName, branchId, userId, roleName, branchId,
                status, status, status, status, roleName, roleName, unitCode, userId, roleName, unitCode, roleName,
                userId, roleName, roleName, branchId, userId, roleName, branchId, status, status, status, status,
                roleName, roleName, unitCode, userId, roleName, unitCode, roleName, userId, roleName, roleName,
                branchId, userId, roleName, branchId, status, status, status, status,
                search, search, search, search, search, search, search, search, type, type, offSet, size);
    }

    public int countEnvelopPageList(String search, String status, String roleName, String type, String branchId,
            String unitCode, String userId) {
        String sql = "WITH ENVELOPE_LIST AS\r\n" + //
                "    (SELECT 'Register' AS ENV_TYPE, T.ENV_ID, MAX(T.ENV_NO) AS ENV_NO, MAX(T.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n"
                + //
                "            MAX(T.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(T.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(T.BOX_ID) AS BOX_ID,\r\n" + //
                "            MAX(T.STATUS) AS STATUS,\r\n" + //
                "            MAX(V.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_ENVELOPE T LEFT JOIN CIM_USER_LOG V ON T.ENV_ID = V.TABLE_ID\r\n" + //
                "     WHERE V.TABLE_NAME = 'CIM_ENVELOPE'\r\n" + //
                "           AND T.STATUS IN (10, 12, 13)\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND T.UNIT_ACRONYM = ? AND (V.USER_ID = ? AND V.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND T.UNIT_ACRONYM = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND (V.USER_ID = ? AND V.STATUS IN (4, 5)))\r\n" + //
                "                OR (? = 'CMD_Authorizer')\r\n" + //
                "                OR (? = 'CSD_Inputter' AND T.BRANCH_ID = ? AND (V.USER_ID = ? AND V.STATUS IN (8, 9)))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND T.BRANCH_ID = ?))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND T.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND T.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND T.STATUS IN (10, 12, 13)))\r\n" + //
                "     GROUP BY T.ENV_ID),\r\n" + //
                "  BORROW_LIST AS\r\n" + //
                "    (SELECT 'Borrow' AS ENV_TYPE, C.BORROW_ID,\r\n" + //
                "            MAX(C.BORROWER_NAME) AS BORROW_NAME,\r\n" + //
                "            MAX(C.BORROWER_CIF) AS BORROWER_CIF,\r\n" + //
                "            MAX(C.PURPOSE) AS PURPOSE,\r\n" + //
                "            MAX(C.DEPARTMENT) AS DEPARTMENT,\r\n" + //
                "            TO_CHAR(MAX(C.EX_RETURN_DATE), 'YYYY-MM-DD') AS EX_RETURN_DATE,\r\n" + //
                "            MAX(C.STATUS) AS STATUS,\r\n" + //
                "            MAX(D.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_BORROW C LEFT JOIN CIM_USER_LOG D ON C.BORROW_ID = D.TABLE_ID\r\n" + //
                "     WHERE D.TABLE_NAME = 'CIM_BORROW'\r\n" + //
                "           AND C.STATUS IN (10, 14)\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND C.UNIT_CODE = ? AND (D.USER_ID = ? AND D.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND C.UNIT_CODE = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND ((D.USER_ID = ? AND D.STATUS IN (4, 5)) AND C.STATUS >=4 ))\r\n"
                + //
                "                OR (? = 'CMD_Authorizer' AND C.STATUS >= 6)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND C.BRANCH_ID = ? AND ((D.USER_ID = ? AND D.STATUS IN (8, 9)) AND C.STATUS >= 8))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND C.BRANCH_ID = ? AND C.STATUS >= 10))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND C.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND C.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND C.STATUS IN (10, 14)))\r\n" + //
                "     GROUP BY C.BORROW_ID),\r\n" + //
                "  RELEASE_LIST AS\r\n" + //
                "    (SELECT 'Release' AS ENV_TYPE, E.RELEASE_ID,\r\n" + //
                "            TO_CHAR(MAX(E.RELEASE_DATE), 'YYYY-MM-DD') AS RELEASE_DATE,\r\n" + //
                "            MAX(E.REASON) AS REASON,\r\n" + //
                "            MAX(E.CUSTOMER_CIF) AS CUSTOMER_CIF,\r\n" + //
                "            MAX(E.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(F.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(F.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY F.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(F.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_RELEASE E LEFT JOIN CIM_USER_LOG F ON E.RELEASE_ID = F.TABLE_ID\r\n" + //
                "     WHERE F.TABLE_NAME = 'CIM_RELEASE'\r\n" + //
                "           AND E.STATUS IN (10)\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND E.UNIT_CODE = ? AND (F.USER_ID = ? AND F.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND E.UNIT_CODE = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND ((F.USER_ID = ? AND F.STATUS IN (4, 5)) AND E.STATUS >=4 ))\r\n"
                + //
                "                OR (? = 'CMD_Authorizer' AND E.STATUS >= 6)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND E.BRANCH_ID = ? AND ((F.USER_ID = ? AND F.STATUS IN (8, 9)) AND E.STATUS >= 8))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND E.BRANCH_ID = ? AND E.STATUS >= 10))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND E.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND E.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND E.STATUS IN (10)))\r\n" + //
                "     GROUP BY E.RELEASE_ID),\r\n" + //
                " MODIFY_LIST AS\r\n" + //
                " (SELECT 'Modify' AS APPROVAL_TYPE, 'Modify' AS ENV_TYPE, G.MODIFY_ID,\r\n"
                + //
                " MAX(CE.ENV_NO) AS ENV_NO,\r\n" + //
                " MAX(G.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n" + //
                " MAX(G.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(G.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                " MAX(G.BOX_ID) AS BOX_ID,\r\n" + //
                " MAX(G.REQUEST_MODIFY_BY) AS REQUEST_MODIFY_BY,\r\n" + //
                " MAX(G.REQUEST_MODIFY_DEPARTMENT) AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                " MAX(G.MODIFY_REASON) AS REASON,\r\n" + //
                " MAX(G.STATUS) AS STATUS,\r\n" + //
                " TO_CHAR(MIN(H.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                " MAX(H.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY H.DATE_TIME) AS  USER_NAME,\r\n" + //
                " MAX(H.DATE_TIME) AS DATE_TIME\r\n" + //
                " FROM CIM_MODIFICATION_REQUEST G LEFT JOIN CIM_USER_LOG H ON G.MODIFY_ID = H.TABLE_ID\r\n" + //
                " LEFT JOIN CIM_ENVELOPE CE ON G.ENV_ID = CE.ENV_ID\r\n" + //
                " WHERE H.TABLE_NAME = 'CIM_MODIFICATION_REQUEST'\r\n" + //
                " AND G.STATUS IN (10)\r\n" + //
                " AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND G.UNIT_CODE = ? AND (H.USER_ID = ? AND H.STATUS = 1))\r\n"
                + //
                " OR (? = 'ICD_Authorizer' AND G.UNIT_CODE = ?)\r\n" + //
                " OR (? = 'CMD_Inputter' AND (H.USER_ID = ? AND H.STATUS IN (4, 5)))\r\n" +
                //
                " OR (? = 'CMD_Authorizer')\r\n" + //
                " OR (? = 'CSD_Inputter' AND G.BRANCH_ID = ? AND (H.USER_ID = ? AND G.STATUS IN (8, 9)))\r\n"
                + //
                " OR (? = 'CSD_Authorizer' AND G.BRANCH_ID = ?))\r\n" + //
                " AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND G.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                " OR (UPPER(?) = 'REJECTED' AND G.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                " OR (UPPER(?) = 'APPROVED' AND G.STATUS IN (10)))\r\n" + //
                " GROUP BY G.MODIFY_ID)\r\n" + //
                "\r\n" + //
                "SELECT COUNT(*) AS COUNT_VALUE FROM(\r\n" + //
                "  SELECT EL.ENV_TYPE, TO_CHAR(EL.ENV_ID) AS ENV_ID, EL.ENV_NO, TO_CHAR(EL.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n"
                + //
                "         EL.CUSTOMER_CIF, EL.CUSTOMER_NAME, TO_CHAR(EL.BOX_ID) AS BOX_ID,\r\n" + //
                "         (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = EL.BOX_ID) AS BOX_NO,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON,\r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "         EL.STATUS, EL.DATE_TIME\r\n" + //
                "  FROM  ENVELOPE_LIST EL\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT BL.ENV_TYPE, '' AS ENV_ID, '' AS ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         '' AS CUSTOMER_CIF, '' AS CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         TO_CHAR(BL.BORROW_ID) AS BORROW_ID, TO_CHAR(BL.BORROW_NAME) AS BORROW_NAME,\r\n" + //
                "         TO_CHAR(BL.BORROWER_CIF) AS BORROWER_CIF, TO_CHAR(BL.PURPOSE) AS PURPOSE, TO_CHAR(BL.DEPARTMENT) AS DEPARTMENT,\r\n"
                + //
                "         TO_CHAR(BL.EX_RETURN_DATE) AS EX_RETURN_DATE,\r\n" + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON,\r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "         BL.STATUS, BL.DATE_TIME\r\n" + //
                "  FROM BORROW_LIST BL\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT RL.ENV_TYPE, '' AS ENV_ID, '' AS ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         RL.CUSTOMER_CIF, '' AS CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         TO_CHAR(RL.RELEASE_ID) AS RELEASE_ID, RL.RELEASE_DATE, TO_CHAR(RL.REASON) AS REASON,\r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "         RL.STATUS,\r\n" + //
                "         RL.DATE_TIME\r\n" + //
                "  FROM RELEASE_LIST RL \r\n" + //
                " UNION ALL\r\n" + //
                " SELECT ML.ENV_TYPE, '' AS ENV_ID, ML.ENV_NO, TO_CHAR(ML.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n" + //
                " ML.CUSTOMER_CIF, ML.CUSTOMER_NAME, TO_CHAR(ML.BOX_ID) AS BOX_ID,\r\n" + //
                " (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = ML.BOX_ID) AS BOX_NO,\r\n" + //
                " '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                " '' AS RELEASE_ID, '' AS RELEASE_DATE, TO_CHAR(ML.REASON) AS REASON,\r\n" +
                " TO_CHAR(ML.MODIFY_ID) AS MODIFY_ID, ML.REQUEST_MODIFY_BY, ML.REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                " ML.STATUS, \r\n" + //
                " ML.DATE_TIME\r\n" + //
                " FROM MODIFY_LIST ML\r\n" + //
                ")Z\r\n" + //
                "WHERE 1 = 1\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR ((LOWER(Z.ENV_NO) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(Z.RECEIPT_SHEET) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (Z.CUSTOMER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                             OR (LOWER(Z.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (Z.BORROWER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                             OR (LOWER(Z.BORROW_NAME) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(Z.REASON) LIKE '%' || LOWER(?) || '%')))\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (Z.ENV_TYPE = ?)) ";

        return jdbcTemplate.queryForObject(sql, Integer.class, roleName, roleName, unitCode, userId, roleName, unitCode,
                roleName, userId, roleName, roleName,
                branchId, userId, roleName, branchId, status, status, status, status, roleName, roleName, unitCode,
                userId, roleName, unitCode, roleName, userId, roleName, roleName, branchId, userId, roleName, branchId,
                status, status, status, status, roleName, roleName, unitCode, userId, roleName, unitCode, roleName,
                userId, roleName, roleName, branchId, userId, roleName, branchId, status, status, status, status,
                roleName, roleName, unitCode, userId, roleName, unitCode, roleName, userId, roleName, roleName,
                branchId, userId, roleName, branchId, status, status, status, status,
                search, search, search, search, search, search, search, search, type, type);
    }

    public List<Map<String, Object>> getEnvelopeListMyRequestsPage(int page, int size, String search, String roleName,
            String type,
            String status, String branchId, String unitCode, String userId) {

        int offSet = (page - 1) * size;
        String sql = "WITH\r\n" + //
                "  ENVELOPE_LIST AS\r\n" + //
                "    (SELECT 'Register' AS ENV_TYPE, T.ENV_ID, MAX(T.ENV_NO) AS ENV_NO, MAX(T.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n"
                + //
                "            MAX(T.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(T.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(T.BOX_ID) AS BOX_ID,\r\n" + //
                "            MAX(T.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(V.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(V.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY V.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(V.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_ENVELOPE T LEFT JOIN CIM_USER_LOG V ON T.ENV_ID = V.TABLE_ID\r\n" + //
                "     WHERE V.TABLE_NAME = 'CIM_ENVELOPE'\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND T.UNIT_ACRONYM = ? AND (V.USER_ID = ? AND V.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND T.UNIT_ACRONYM = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND ((V.USER_ID = ? AND V.STATUS IN (4, 5)) AND T.STATUS >=4 ))\r\n"
                + //
                "                OR (? = 'CMD_Authorizer' AND T.STATUS >= 6)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND T.BRANCH_ID = ? AND ((V.USER_ID = ? AND V.STATUS IN (8, 9)) AND T.STATUS >= 8))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND T.BRANCH_ID = ? AND T.STATUS >= 10))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND T.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND T.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND T.STATUS IN (10, 12, 13)))\r\n" + //
                "     GROUP BY T.ENV_ID),\r\n" + //
                "  BORROW_ITEM_ENV AS \r\n" + //
                "    (SELECT X.BORROW_ID, X.ENV_ID, \r\n" + //
                "            MAX(Y.ENV_NO) AS ENV_NO,\r\n" + //
                "            MAX(Y.CUSTOMER_CIF) AS CUSTOMER_CIF, \r\n" + //
                "            MAX(Y.CUSTOMER_NAME) AS CUSTOMER_NAME \r\n" + //
                "     FROM CIM_BORROW_ITEM X LEFT JOIN CIM_ENVELOPE Y ON X.ENV_ID = Y.ENV_ID \r\n" + //
                "     GROUP BY X.BORROW_ID, X.ENV_ID), \r\n" + //
                "  BORROW_ENV_LIST AS\r\n" + //
                "    (SELECT BORROW_ID,\r\n" + //
                "            LISTAGG(ENV_NO, ', ') WITHIN GROUP (ORDER BY ENV_NO) AS ENV_NO\r\n" + //
                "     FROM BORROW_ITEM_ENV\r\n" + //
                "     GROUP BY BORROW_ID), \r\n" + //
                "  BORROW_LIST AS\r\n" + //
                "    (SELECT 'Borrow' AS ENV_TYPE, C.BORROW_ID,\r\n" + //
                "            MAX(C.BORROWER_NAME) AS BORROW_NAME,\r\n" + //
                "            MAX(C.BORROWER_CIF) AS BORROWER_CIF,\r\n" + //
                "            MAX(BE.ENV_NO) AS ENV_NO,\r\n" + //
                "            MAX(C.PURPOSE) AS PURPOSE,\r\n" + //
                "            MAX(C.DEPARTMENT) AS DEPARTMENT,\r\n" + //
                "            TO_CHAR(MAX(C.EX_RETURN_DATE), 'YYYY-MM-DD') AS EX_RETURN_DATE,\r\n" + //
                "            MAX(C.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(D.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(D.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY D.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(D.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_BORROW C LEFT JOIN CIM_USER_LOG D ON C.BORROW_ID = D.TABLE_ID\r\n" + //
                "                       JOIN BORROW_ENV_LIST BE ON BE.BORROW_ID = C.BORROW_ID \r\n" + //
                "     WHERE D.TABLE_NAME = 'CIM_BORROW'\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND C.UNIT_CODE = ? AND (D.USER_ID = ? AND D.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND C.UNIT_CODE = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND ((D.USER_ID = ? AND D.STATUS IN (4, 5)) AND C.STATUS >=4 ))\r\n"
                + //
                "                OR (? = 'CMD_Authorizer' AND C.STATUS >= 6)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND C.BRANCH_ID = ? AND ((D.USER_ID = ? AND D.STATUS IN (8, 9)) AND C.STATUS >= 8))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND C.BRANCH_ID = ? AND C.STATUS >= 10))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND C.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND C.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND C.STATUS IN (10, 14)))\r\n" + //
                "     GROUP BY C.BORROW_ID),\r\n" + //
                "  RELEASE_ITEM_ENV AS \r\n" + //
                "    (SELECT RI.RELEASE_ID, RI.ENV_ID, \r\n" + //
                "            MAX(Y.ENV_NO) AS ENV_NO,\r\n" + //
                "            MAX(Y.CUSTOMER_CIF) AS CUSTOMER_CIF, \r\n" + //
                "            MAX(Y.CUSTOMER_NAME) AS CUSTOMER_NAME \r\n" + //
                "     FROM CIM_RELEASE_ITEM RI LEFT JOIN CIM_ENVELOPE Y ON RI.ENV_ID = Y.ENV_ID \r\n" + //
                "     GROUP BY RI.RELEASE_ID, RI.ENV_ID), \r\n" + //
                "  RELEASE_ENV_LIST AS\r\n" + //
                "    (SELECT RELEASE_ID,\r\n" + //
                "            LISTAGG(ENV_NO, ', ') WITHIN GROUP (ORDER BY ENV_NO) AS ENV_NO\r\n" + //
                "     FROM RELEASE_ITEM_ENV\r\n" + //
                "     GROUP BY RELEASE_ID), \r\n" + //
                "  RELEASE_LIST AS\r\n" + //
                "    (SELECT 'Release' AS ENV_TYPE, E.RELEASE_ID,\r\n" + //
                "            TO_CHAR(MAX(E.RELEASE_DATE), 'YYYY-MM-DD') AS RELEASE_DATE,\r\n" + //
                "            MAX(E.REASON) AS REASON,\r\n" + //
                "            MAX(RE.ENV_NO) AS ENV_NO, \r\n" + //
                "            MAX(E.CUSTOMER_CIF) AS CUSTOMER_CIF,\r\n" + //
                "            MAX(CE.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(E.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(F.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(F.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY F.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(F.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_RELEASE E\r\n" + //
                "     LEFT JOIN CIM_USER_LOG F ON E.RELEASE_ID = F.TABLE_ID\r\n" + //
                "     LEFT JOIN CIM_ENVELOPE CE ON E.CUSTOMER_CIF = CE.CUSTOMER_CIF\r\n" + //
                "     JOIN RELEASE_ENV_LIST RE ON RE.RELEASE_ID = E.RELEASE_ID\r\n" + //
                "     WHERE F.TABLE_NAME = 'CIM_RELEASE'\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND E.UNIT_CODE = ? AND (F.USER_ID = ? AND F.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND E.UNIT_CODE = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND ((F.USER_ID = ? AND F.STATUS IN (4, 5)) AND E.STATUS >=4 ))\r\n"
                + //
                "                OR (? = 'CMD_Authorizer' AND E.STATUS >= 6)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND E.BRANCH_ID = ? AND ((F.USER_ID = ? AND F.STATUS IN (8, 9)) AND E.STATUS >= 8))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND E.BRANCH_ID = ? AND E.STATUS >= 10))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND E.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND E.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND E.STATUS IN (10)))\r\n" + //
                "     GROUP BY E.RELEASE_ID), \r\n" + //
                "  MODIFY_LIST AS \r\n" + //
                "    (SELECT 'Modify' AS APPROVAL_TYPE, 'Modify' AS ENV_TYPE, G.MODIFY_ID, \r\n" + //
                "            MAX(CE.ENV_NO) AS ENV_NO, \r\n" + //
                "            MAX(G.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n" + //
                "            MAX(G.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(G.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(G.BOX_ID) AS BOX_ID,\r\n" + //
                "            MAX(G.REQUEST_MODIFY_BY) AS REQUEST_MODIFY_BY, \r\n" + //
                "            MAX(G.REQUEST_MODIFY_DEPARTMENT) AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "            MAX(G.MODIFY_REASON) AS REASON, \r\n" + //
                "            MAX(G.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(H.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(H.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY H.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(H.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_MODIFICATION_REQUEST G LEFT JOIN CIM_USER_LOG H ON G.MODIFY_ID = H.TABLE_ID\r\n" + //
                "                                     LEFT JOIN CIM_ENVELOPE CE ON G.ENV_ID = CE.ENV_ID\r\n" + //
                "     WHERE H.TABLE_NAME = 'CIM_MODIFICATION_REQUEST'\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND G.UNIT_CODE = ? AND (H.USER_ID = ? AND H.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND G.UNIT_CODE = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND ((H.USER_ID = ? AND H.STATUS IN (4, 5)) AND G.STATUS >=4 ))\r\n"
                + //
                "                OR (? = 'CMD_Authorizer' AND G.STATUS >= 6)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND G.BRANCH_ID = ? AND ((H.USER_ID = ? AND H.STATUS IN (8, 9)) AND G.STATUS >= 8))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND G.BRANCH_ID = ? AND G.STATUS >= 10))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND G.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND G.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND G.STATUS IN (10)))\r\n" + //
                "     GROUP BY G.MODIFY_ID)\r\n" + //
                "SELECT * FROM(\r\n" + //
                "  SELECT EL.ENV_TYPE, TO_CHAR(EL.ENV_ID) AS ENV_ID, EL.ENV_NO, TO_CHAR(EL.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n"
                + //
                "         EL.CUSTOMER_CIF, EL.CUSTOMER_NAME, TO_CHAR(EL.BOX_ID) AS BOX_ID,\r\n" + //
                "         (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = EL.BOX_ID) AS BOX_NO,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON, \r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "         EL.STATUS,\r\n" + //
                "         EL.SUBMITTED_DATE, EL.USER_NAME, EL.DATE_TIME\r\n" + //
                "  FROM  ENVELOPE_LIST EL\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT BL.ENV_TYPE, '' AS ENV_ID, BL.ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         '' AS CUSTOMER_CIF, '' AS CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         TO_CHAR(BL.BORROW_ID) AS BORROW_ID, TO_CHAR(BL.BORROW_NAME) AS BORROW_NAME,\r\n" + //
                "         TO_CHAR(BL.BORROWER_CIF) AS BORROWER_CIF, TO_CHAR(BL.PURPOSE) AS PURPOSE, TO_CHAR(BL.DEPARTMENT) AS DEPARTMENT,\r\n"
                + //
                "         TO_CHAR(BL.EX_RETURN_DATE) AS EX_RETURN_DATE,\r\n" + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON, \r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "         BL.STATUS,\r\n" + //
                "         BL.SUBMITTED_DATE, BL.USER_NAME, BL.DATE_TIME\r\n" + //
                "  FROM BORROW_LIST BL\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT RL.ENV_TYPE, '' AS ENV_ID, RL.ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         RL.CUSTOMER_CIF, RL.CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         TO_CHAR(RL.RELEASE_ID) AS RELEASE_ID, RL.RELEASE_DATE, TO_CHAR(RL.REASON) AS REASON, \r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "         RL.STATUS,\r\n" + //
                "         RL.SUBMITTED_DATE, RL.USER_NAME, RL.DATE_TIME\r\n" + //
                "  FROM RELEASE_LIST RL \r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT ML.ENV_TYPE, '' AS ENV_ID, ML.ENV_NO, TO_CHAR(ML.RECEIPT_SHEET) AS RECEIPT_SHEET, \r\n" + //
                "         ML.CUSTOMER_CIF, ML.CUSTOMER_NAME, TO_CHAR(ML.BOX_ID) AS BOX_ID, \r\n" + //
                "         (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = ML.BOX_ID) AS BOX_NO, \r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE, \r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, TO_CHAR(ML.REASON) AS REASON, \r\n" + //
                "         TO_CHAR(ML.MODIFY_ID) AS MODIFY_ID, ML.REQUEST_MODIFY_BY, ML.REQUEST_MODIFY_DEPARTMENT, \r\n"
                + //
                "         ML.STATUS,\r\n" + //
                "         ML.SUBMITTED_DATE, ML.USER_NAME, ML.DATE_TIME\r\n" + //
                "  FROM MODIFY_LIST ML \r\n" + //
                ")Z\r\n" + //
                "WHERE 1 = 1\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR ((LOWER(Z.ENV_NO) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(Z.RECEIPT_SHEET) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (Z.CUSTOMER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                             OR (LOWER(Z.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (Z.BORROWER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                             OR (LOWER(Z.BORROW_NAME) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(Z.REASON) LIKE '%' || LOWER(?) || '%')))\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (Z.ENV_TYPE = ?))\r\n" + //
                "ORDER BY Z.DATE_TIME DESC\r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> envelope = new HashMap<>();

            envelope.put("type", rs.getString("ENV_TYPE"));
            // envelope
            envelope.put("id", rs.getString("ENV_ID"));
            envelope.put("envNo", rs.getString("ENV_NO"));
            envelope.put("receiptSheet", rs.getString("RECEIPT_SHEET"));
            envelope.put("customerCif", rs.getString("CUSTOMER_CIF"));
            envelope.put("customerName", rs.getString("CUSTOMER_NAME"));
            envelope.put("boxId", rs.getString("BOX_ID"));
            envelope.put("boxNo", rs.getString("BOX_NO"));
            // borrow
            envelope.put("borrowId", rs.getString("BORROW_ID"));
            envelope.put("borrowName", rs.getString("BORROW_NAME"));
            envelope.put("purpose", rs.getString("PURPOSE"));
            envelope.put("department", rs.getString("DEPARTMENT"));
            envelope.put("exReturnDate", rs.getString("EX_RETURN_DATE"));
            // release
            envelope.put("releaseId", rs.getString("RELEASE_ID"));
            envelope.put("releaseDate", rs.getString("RELEASE_DATE"));
            envelope.put("reason", rs.getString("REASON"));
            // modify
            envelope.put("modifyId", rs.getString("MODIFY_ID"));
            envelope.put("modifyBy", rs.getString("REQUEST_MODIFY_BY"));
            envelope.put("modifyDepartment", rs.getString("REQUEST_MODIFY_DEPARTMENT"));

            envelope.put("status", rs.getString("STATUS"));
            envelope.put("submittedDate", rs.getString("SUBMITTED_DATE"));
            envelope.put("actionBy", rs.getString("USER_NAME"));

            return envelope;
        }, roleName, roleName, unitCode, userId, roleName, unitCode, roleName, userId, roleName, roleName,
                branchId, userId, roleName, branchId, status, status, status, status, roleName, roleName, unitCode,
                userId, roleName, unitCode, roleName, userId, roleName, roleName, branchId, userId, roleName,
                branchId, status, status, status, status, roleName, roleName, unitCode,
                userId, roleName, unitCode, roleName, userId, roleName, roleName, branchId, userId, roleName,
                branchId, status, status, status, status, roleName, roleName, unitCode,
                userId, roleName, unitCode, roleName, userId, roleName, roleName, branchId, userId, roleName,
                branchId, status, status, status, status, search, search, search, search, search, search, search,
                search,
                type, type, offSet, size);
    }

    public int countEnvelopeListMyRequests(String search, String roleName, String type,
            String status, String branchId,
            String unitCode, String userId) {

        String sql = "WITH ENVELOPE_LIST AS\r\n" + //
                "    (SELECT 'Register' AS ENV_TYPE, T.ENV_ID, MAX(T.ENV_NO) AS ENV_NO, MAX(T.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n"
                + //
                "            MAX(T.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(T.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(T.BOX_ID) AS BOX_ID,\r\n" + //
                "            MAX(T.STATUS) AS STATUS,\r\n" + //
                "            MAX(V.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_ENVELOPE T LEFT JOIN CIM_USER_LOG V ON T.ENV_ID = V.TABLE_ID\r\n" + //
                "     WHERE V.TABLE_NAME = 'CIM_ENVELOPE'\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND T.UNIT_ACRONYM = ? AND (V.USER_ID = ? AND V.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND T.UNIT_ACRONYM = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND ((V.USER_ID = ? AND V.STATUS IN (4, 5)) AND T.STATUS > = 4))\r\n"
                + //
                "                OR (? = 'CMD_Authorizer' AND T.STATUS >= 6)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND T.BRANCH_ID = ? AND ((V.USER_ID = ? AND V.STATUS IN (8, 9)) AND T.STATUS >= 8))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND T.BRANCH_ID = ? AND T.STATUS >= 10))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND T.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND T.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND T.STATUS IN (10, 12, 13)))\r\n" + //
                "     GROUP BY T.ENV_ID),\r\n" + //
                "  BORROW_LIST AS\r\n" + //
                "    (SELECT 'Borrow' AS ENV_TYPE, C.BORROW_ID,\r\n" + //
                "            MAX(C.BORROWER_NAME) AS BORROW_NAME,\r\n" + //
                "            MAX(C.BORROWER_CIF) AS BORROWER_CIF,\r\n" + //
                "            MAX(C.DEPARTMENT) AS DEPARTMENT,\r\n" + //
                "            MAX(C.PURPOSE) AS PURPOSE,\r\n" + //
                "            TO_CHAR(MAX(C.EX_RETURN_DATE), 'YYYY-MM-DD') AS EX_RETURN_DATE,\r\n" + //
                "            MAX(C.STATUS) AS STATUS,\r\n" + //
                "            MAX(D.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_BORROW C LEFT JOIN CIM_USER_LOG D ON C.BORROW_ID = D.TABLE_ID\r\n" + //
                "     WHERE D.TABLE_NAME = 'CIM_BORROW'\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND C.UNIT_CODE = ? AND (D.USER_ID = ? AND D.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND C.UNIT_CODE = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND ((D.USER_ID = ? AND D.STATUS IN (4, 5)) AND C.STATUS >=4 ))\r\n"
                + //
                "                OR (? = 'CMD_Authorizer' AND C.STATUS >= 6)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND C.BRANCH_ID = ? AND ((D.USER_ID = ? AND D.STATUS IN (8, 9)) AND C.STATUS >= 8))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND C.BRANCH_ID = ? AND C.STATUS >= 10))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND C.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND C.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND C.STATUS IN (10, 14)))\r\n" + //
                "     GROUP BY C.BORROW_ID),\r\n" + //
                "  RELEASE_LIST AS\r\n" + //
                "    (SELECT 'Release' AS ENV_TYPE, E.RELEASE_ID,\r\n" + //
                "            TO_CHAR(MAX(E.RELEASE_DATE), 'YYYY-MM-DD') AS RELEASE_DATE,\r\n" + //
                "            MAX(E.REASON) AS REASON,\r\n" + //
                "            MAX(E.CUSTOMER_CIF) AS CUSTOMER_CIF,\r\n" + //
                "            MAX(E.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(F.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(F.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_RELEASE E LEFT JOIN CIM_USER_LOG F ON E.RELEASE_ID = F.TABLE_ID\r\n" + //
                "     WHERE F.TABLE_NAME = 'CIM_RELEASE'\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND E.UNIT_CODE = ? AND (F.USER_ID = ? AND F.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND E.UNIT_CODE = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND ((F.USER_ID = ? AND F.STATUS IN (4, 5)) AND E.STATUS >=4 ))\r\n"
                + //
                "                OR (? = 'CMD_Authorizer' AND E.STATUS >= 6)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND E.BRANCH_ID = ? AND ((F.USER_ID = ? AND F.STATUS IN (8, 9)) AND E.STATUS >= 8))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND E.BRANCH_ID = ? AND E.STATUS >= 10))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND E.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND E.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND E.STATUS IN (10)))\r\n" + //
                "     GROUP BY E.RELEASE_ID), \r\n" + //
                "  MODIFY_LIST AS \r\n" + //
                "    (SELECT 'Modify' AS APPROVAL_TYPE, 'Modify' AS ENV_TYPE, G.MODIFY_ID, \r\n" + //
                "            MAX(CE.ENV_NO) AS ENV_NO, \r\n" + //
                "            MAX(G.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n" + //
                "            MAX(G.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(G.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(G.BOX_ID) AS BOX_ID,\r\n" + //
                "            MAX(G.REQUEST_MODIFY_BY) AS REQUEST_MODIFY_BY, \r\n" + //
                "            MAX(G.REQUEST_MODIFY_DEPARTMENT) AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "            MAX(G.MODIFY_REASON) AS REASON, \r\n" + //
                "            MAX(G.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(H.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(H.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY H.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(H.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_MODIFICATION_REQUEST G LEFT JOIN CIM_USER_LOG H ON G.MODIFY_ID = H.TABLE_ID\r\n" + //
                "                                     LEFT JOIN CIM_ENVELOPE CE ON G.ENV_ID = CE.ENV_ID\r\n" + //
                "     WHERE H.TABLE_NAME = 'CIM_MODIFICATION_REQUEST'\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND G.UNIT_CODE = ? AND (H.USER_ID = ? AND H.STATUS = 1))\r\n"
                + //
                "                OR (? = 'ICD_Authorizer' AND G.UNIT_CODE = ?)\r\n" + //
                "                OR (? = 'CMD_Inputter' AND ((H.USER_ID = ? AND H.STATUS IN (4, 5)) AND G.STATUS >=4 ))\r\n"
                + //
                "                OR (? = 'CMD_Authorizer' AND G.STATUS >= 6)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND G.BRANCH_ID = ? AND ((H.USER_ID = ? AND H.STATUS IN (8, 9)) AND G.STATUS >= 8))\r\n"
                + //
                "                OR (? = 'CSD_Authorizer' AND G.BRANCH_ID = ? AND G.STATUS >= 10))\r\n" + //
                "           AND ((TRIM(?) IS NULL) OR (UPPER(?) = 'PENDING' AND G.STATUS IN (1, 2, 4, 6, 8))\r\n" + //
                "                OR (UPPER(?) = 'REJECTED' AND G.STATUS IN (3, 5, 7, 9, 11))\r\n" + //
                "                OR (UPPER(?) = 'APPROVED' AND G.STATUS IN (10)))\r\n" + //
                "     GROUP BY G.MODIFY_ID)\r\n" + //
                "     \r\n" + //
                "SELECT COUNT(*) AS COUNT_VALUE FROM(\r\n" + //
                "  SELECT EL.ENV_TYPE, TO_CHAR(EL.ENV_ID) AS ENV_ID, EL.ENV_NO, TO_CHAR(EL.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n"
                + //
                "         EL.CUSTOMER_CIF, EL.CUSTOMER_NAME, TO_CHAR(EL.BOX_ID) AS BOX_ID,\r\n" + //
                "         (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = EL.BOX_ID) AS BOX_NO,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON, \r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "         EL.STATUS, EL.DATE_TIME\r\n" + //
                "  FROM  ENVELOPE_LIST EL\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT BL.ENV_TYPE, '' AS ENV_ID, '' AS ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         '' AS CUSTOMER_CIF, '' AS CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         TO_CHAR(BL.BORROW_ID) AS BORROW_ID, TO_CHAR(BL.BORROW_NAME) AS BORROW_NAME,\r\n" + //
                "         TO_CHAR(BL.BORROWER_CIF) AS BORROWER_CIF, TO_CHAR(BL.PURPOSE) AS PURPOSE, TO_CHAR(BL.DEPARTMENT) AS DEPARTMENT,\r\n"
                + //
                "         TO_CHAR(BL.EX_RETURN_DATE) AS EX_RETURN_DATE,\r\n" + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON, \r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "         BL.STATUS, BL.DATE_TIME\r\n" + //
                "  FROM BORROW_LIST BL\r\n" + //
                "  UNION ALL \r\n" + //
                "  SELECT RL.ENV_TYPE, '' AS ENV_ID, '' AS ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         RL.CUSTOMER_CIF, '' AS CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         TO_CHAR(RL.RELEASE_ID) AS RELEASE_ID, RL.RELEASE_DATE, TO_CHAR(RL.REASON) AS REASON, \r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "         RL.STATUS, RL.DATE_TIME\r\n" + //
                "  FROM RELEASE_LIST RL \r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT ML.ENV_TYPE, '' AS ENV_ID, ML.ENV_NO, TO_CHAR(ML.RECEIPT_SHEET) AS RECEIPT_SHEET, \r\n" + //
                "         ML.CUSTOMER_CIF, ML.CUSTOMER_NAME, TO_CHAR(ML.BOX_ID) AS BOX_ID, \r\n" + //
                "         (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = ML.BOX_ID) AS BOX_NO, \r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE, \r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, TO_CHAR(ML.REASON) AS REASON, \r\n" + //
                "         TO_CHAR(ML.MODIFY_ID) AS MODIFY_ID, ML.REQUEST_MODIFY_BY, ML.REQUEST_MODIFY_DEPARTMENT, \r\n"
                + //
                "         ML.STATUS, ML.DATE_TIME\r\n" + //
                "  FROM MODIFY_LIST ML \r\n" + //
                ")Z\r\n" + //
                "WHERE 1 = 1\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR ((LOWER(Z.ENV_NO) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(Z.RECEIPT_SHEET) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (Z.CUSTOMER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                             OR (LOWER(Z.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (Z.BORROWER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                             OR (LOWER(Z.BORROW_NAME) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(Z.REASON) LIKE '%' || LOWER(?) || '%')))\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (Z.ENV_TYPE = ?)) ";

        return jdbcTemplate.queryForObject(sql, Integer.class,
                roleName, roleName, unitCode, userId, roleName, unitCode, roleName, userId, roleName, roleName,
                branchId, userId, roleName, branchId, status, status, status, status, roleName, roleName, unitCode,
                userId, roleName, unitCode, roleName, userId, roleName, roleName, branchId, userId, roleName,
                branchId, status, status, status, status, roleName, roleName, unitCode,
                userId, roleName, unitCode, roleName, userId, roleName, roleName, branchId, userId, roleName,
                branchId, status, status, status, status, roleName, roleName, unitCode,
                userId, roleName, unitCode, roleName, userId, roleName, roleName, branchId, userId, roleName,
                branchId, status, status, status, status, search, search, search, search, search, search, search,
                search, type,
                type);
    }

    public List<Map<String, Object>> getApprovalEnvelopePage(int page, int size, String search, String type,
            String roleName,
            String branchId,
            String unitCode, String userId) {

        int offSet = (page - 1) * size;
        String sql = "WITH \r\n" + //
                "  ENVELOPE_LIST AS\r\n" + //
                "    (SELECT 'Envelope' AS APPROVAL_TYPE, 'Register' AS ENV_TYPE, T.ENV_ID, MAX(T.ENV_NO) AS ENV_NO,\r\n"
                + //
                "            MAX(T.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n" + //
                "            MAX(T.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(T.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(T.BOX_ID) AS BOX_ID,\r\n" + //
                "            MAX(T.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(V.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(V.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY V.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(V.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_ENVELOPE T LEFT JOIN CIM_USER_LOG V ON T.ENV_ID = V.TABLE_ID\r\n" + //
                "     WHERE V.TABLE_NAME = 'CIM_ENVELOPE'\r\n" + //
                "           AND ((? = 'Admin' AND T.STATUS IN (1, 2, 4, 6, 8)) OR (? = 'ICD_Authorizer' AND T.UNIT_ACRONYM = ? AND T.STATUS = 1)\r\n"
                + //
                "                OR (? = 'CMD_Inputter' AND T.STATUS = 2)\r\n" + //
                "                OR (? = 'CMD_Authorizer' AND T.STATUS = 4)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND T.BRANCH_ID = ? AND T.STATUS = 6)\r\n" + //
                "                OR (? = 'CSD_Authorizer' AND T.BRANCH_ID = ? AND T.STATUS = 8))\r\n" + //
                "     GROUP BY T.ENV_ID),\r\n" + //
                "  CYCLE_LIST AS\r\n" + //
                "    (SELECT 'Cycle' AS APPROVAL_TYPE, A.CYCLE_ID, MAX(A.CYCLE_NO) AS CYCLE_NO, MAX(A.DESCRIPTION) AS DESCRIPTION,\r\n"
                + //
                "            TO_CHAR(MAX(A.START_DATE), 'YYYY-MM-DD') AS START_DATE,\r\n" + //
                "            TO_CHAR(MAX(A.END_DATE), 'YYYY-MM-DD') AS END_DATE,\r\n" + //
                "            MAX(A.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(B.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(B.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY B.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(B.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_CYCLE A LEFT JOIN CIM_USER_LOG B ON A.CYCLE_ID = B.TABLE_ID\r\n" + //
                "     WHERE B.TABLE_NAME = 'CIM_CYCLE'\r\n" + //
                "           AND A.STATUS = 3\r\n" + //
                "           AND ((? = 'Admin') OR (? IN ('CSD_Authorizer', 'RMD_Authorizer')))\r\n" + //
                "     GROUP BY A.CYCLE_ID),\r\n" + //
                "  BORROW_ITEM_ENV AS \r\n" + //
                "    (SELECT X.BORROW_ID, X.ENV_ID, \r\n" + //
                "            MAX(Y.ENV_NO) AS ENV_NO,\r\n" + //
                "            MAX(Y.CUSTOMER_CIF) AS CUSTOMER_CIF, \r\n" + //
                "            MAX(Y.CUSTOMER_NAME) AS CUSTOMER_NAME \r\n" + //
                "     FROM CIM_BORROW_ITEM X LEFT JOIN CIM_ENVELOPE Y ON X.ENV_ID = Y.ENV_ID \r\n" + //
                "     GROUP BY X.BORROW_ID, X.ENV_ID), \r\n" + //
                "  BORROW_ENV_LIST AS\r\n" + //
                "    (SELECT BORROW_ID,\r\n" + //
                "            LISTAGG(ENV_NO, ', ') WITHIN GROUP (ORDER BY ENV_NO) AS ENV_NO\r\n" + //
                "     FROM BORROW_ITEM_ENV\r\n" + //
                "     GROUP BY BORROW_ID), \r\n" + //
                "  BORROW_LIST AS\r\n" + //
                "    (SELECT 'Borrow' AS APPROVAL_TYPE, 'Borrow' AS ENV_TYPE, C.BORROW_ID,\r\n" + //
                "            MAX(C.BORROWER_NAME) AS BORROW_NAME,\r\n" + //
                "            MAX(C.BORROWER_CIF) AS BORROWER_CIF,\r\n" + //
                "            MAX(BE.ENV_NO) AS ENV_NO,\r\n" + //
                "            MAX(C.PURPOSE) AS PURPOSE,\r\n" + //
                "            MAX(C.DEPARTMENT) AS DEPARTMENT,\r\n" + //
                "            MAX(C.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MAX(C.EX_RETURN_DATE), 'YYYY-MM-DD') AS EX_RETURN_DATE,\r\n" + //
                "            TO_CHAR(MIN(D.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(D.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY D.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(D.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_BORROW C LEFT JOIN CIM_USER_LOG D ON C.BORROW_ID = D.TABLE_ID\r\n" + //
                "                       JOIN BORROW_ENV_LIST BE ON BE.BORROW_ID = C.BORROW_ID \r\n" + //
                "     WHERE D.TABLE_NAME = 'CIM_BORROW'\r\n" + //
                "           AND ((? = 'Admin' AND C.STATUS IN (1, 2, 4, 6, 8)) OR (? = 'ICD_Authorizer' AND C.UNIT_CODE = ? AND C.STATUS = 1)\r\n"
                + //
                "                OR (? = 'CMD_Inputter' AND C.STATUS = 2)\r\n" + //
                "                OR (? = 'CMD_Authorizer' AND C.STATUS = 4)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND C.BRANCH_ID = ? AND C.STATUS = 6)\r\n" + //
                "                OR (? = 'CSD_Authorizer' AND C.BRANCH_ID = ? AND C.STATUS = 8))\r\n" + //
                "     GROUP BY C.BORROW_ID),\r\n" + //
                "  RELEASE_ITEM_ENV AS \r\n" + //
                "    (SELECT RI.RELEASE_ID, RI.ENV_ID, \r\n" + //
                "            MAX(Y.ENV_NO) AS ENV_NO,\r\n" + //
                "            MAX(Y.CUSTOMER_CIF) AS CUSTOMER_CIF, \r\n" + //
                "            MAX(Y.CUSTOMER_NAME) AS CUSTOMER_NAME \r\n" + //
                "     FROM CIM_RELEASE_ITEM RI LEFT JOIN CIM_ENVELOPE Y ON RI.ENV_ID = Y.ENV_ID \r\n" + //
                "     GROUP BY RI.RELEASE_ID, RI.ENV_ID), \r\n" + //
                "  RELEASE_ENV_LIST AS\r\n" + //
                "    (SELECT RELEASE_ID,\r\n" + //
                "            LISTAGG(ENV_NO, ', ') WITHIN GROUP (ORDER BY ENV_NO) AS ENV_NO\r\n" + //
                "     FROM RELEASE_ITEM_ENV\r\n" + //
                "     GROUP BY RELEASE_ID), \r\n" + //
                "  RELEASE_LIST AS\r\n" + //
                "    (SELECT 'Release' AS APPROVAL_TYPE, 'Release' AS ENV_TYPE, E.RELEASE_ID,\r\n" + //
                "            TO_CHAR(MAX(E.RELEASE_DATE), 'YYYY-MM-DD') AS RELEASE_DATE,\r\n" + //
                "            MAX(E.REASON) AS REASON,\r\n" + //
                "            MAX(RE.ENV_NO) AS ENV_NO, \r\n" + //
                "            MAX(E.CUSTOMER_CIF) AS CUSTOMER_CIF,\r\n" + //
                "            MAX(CE.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(E.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(F.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(F.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY F.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(F.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_RELEASE E LEFT JOIN CIM_USER_LOG F ON E.RELEASE_ID = F.TABLE_ID\r\n" + //
                "                        LEFT JOIN CIM_ENVELOPE CE ON E.CUSTOMER_CIF = CE.CUSTOMER_CIF \r\n" + //
                "                        JOIN RELEASE_ENV_LIST RE ON RE.RELEASE_ID = E.RELEASE_ID\r\n" + //
                "     WHERE F.TABLE_NAME = 'CIM_RELEASE'\r\n" + //
                "           AND ((? = 'Admin' AND E.STATUS IN (1, 2, 4, 6, 8)) OR (? = 'ICD_Authorizer' AND E.UNIT_CODE = ? AND E.STATUS = 1)\r\n"
                + //
                "                OR (? = 'CMD_Inputter' AND E.STATUS = 2)\r\n" + //
                "                OR (? = 'CMD_Authorizer' AND E.STATUS = 4)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND E.BRANCH_ID = ? AND E.STATUS = 6)\r\n" + //
                "                OR (? = 'CSD_Authorizer' AND E.BRANCH_ID = ? AND E.STATUS = 8))\r\n" + //
                "     GROUP BY E.RELEASE_ID), \r\n" + //
                "  MODIFY_LIST AS \r\n" + //
                "    (SELECT 'Modify' AS APPROVAL_TYPE, 'Modify' AS ENV_TYPE, G.MODIFY_ID, \r\n" + //
                "            MAX(CE.ENV_NO) AS ENV_NO, \r\n" + //
                "            MAX(G.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n" + //
                "            MAX(G.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(G.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(G.BOX_ID) AS BOX_ID,\r\n" + //
                "            MAX(G.REQUEST_MODIFY_BY) AS REQUEST_MODIFY_BY, \r\n" + //
                "            MAX(G.REQUEST_MODIFY_DEPARTMENT) AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "            MAX(G.MODIFY_REASON) AS REASON, \r\n" + //
                "            MAX(G.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(H.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(H.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY H.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(H.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_MODIFICATION_REQUEST G LEFT JOIN CIM_USER_LOG H ON G.MODIFY_ID = H.TABLE_ID\r\n" + //
                "                                     LEFT JOIN CIM_ENVELOPE CE ON G.ENV_ID = CE.ENV_ID\r\n" + //
                "     WHERE H.TABLE_NAME = 'CIM_MODIFICATION_REQUEST'\r\n" + //
                "           AND ((? = 'Admin' AND G.STATUS IN (1, 2, 4, 6, 8)) OR (? = 'ICD_Authorizer' AND G.UNIT_CODE = ? AND G.STATUS = 1)\r\n"
                + //
                "                OR (? = 'CMD_Inputter' AND G.STATUS = 2)\r\n" + //
                "                OR (? = 'CMD_Authorizer' AND G.STATUS = 4)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND G.BRANCH_ID = ? AND G.STATUS = 6)\r\n" + //
                "                OR (? = 'CSD_Authorizer' AND G.BRANCH_ID = ? AND G.STATUS = 8))\r\n" + //
                "     GROUP BY G.MODIFY_ID)\r\n" + //
                "     \r\n" + //
                "SELECT Z.* FROM(\r\n" + //
                "  SELECT X.APPROVAL_TYPE, X.ENV_TYPE, TO_CHAR(X.ENV_ID) AS ENV_ID, X.ENV_NO, TO_CHAR(X.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n"
                + //
                "         X.CUSTOMER_CIF, X.CUSTOMER_NAME, TO_CHAR(X.BOX_ID) AS BOX_ID,\r\n" + //
                "         (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = X.BOX_ID) AS BOX_NO,\r\n" + //
                "         '' AS CYCLE_ID, '' AS CYCLE_NO, '' AS DESCRIPTION,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON, \r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "         X.STATUS,\r\n" + //
                "         X.SUBMITTED_DATE, X.USER_NAME, X.DATE_TIME\r\n" + //
                "  FROM  ENVELOPE_LIST X\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT Y.APPROVAL_TYPE, '' AS ENV_TYPE, '' AS ENV_ID, '' AS ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         '' AS CUSTOMER_CIF, '' AS CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         TO_CHAR(Y.CYCLE_ID) AS CYCLE_ID, Y.CYCLE_NO, TO_CHAR(Y.DESCRIPTION) AS DESCRIPTION,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON, \r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "         Y.STATUS,\r\n" + //
                "         Y.SUBMITTED_DATE, Y.USER_NAME, Y.DATE_TIME\r\n" + //
                "  FROM CYCLE_LIST Y\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT BL.APPROVAL_TYPE, BL.ENV_TYPE, '' AS ENV_ID, BL.ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         '' AS CUSTOMER_CIF, '' AS CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         '' AS CYCLE_ID, '' AS CYCLE_NO, '' AS DESCRIPTION,\r\n" + //
                "         TO_CHAR(BL.BORROW_ID) AS BORROW_ID, TO_CHAR(BL.BORROW_NAME) AS BORROW_NAME,\r\n" + //
                "         TO_CHAR(BL.BORROWER_CIF) AS BORROWER_CIF, TO_CHAR(BL.PURPOSE) AS PURPOSE, TO_CHAR(BL.DEPARTMENT) AS DEPARTMENT,\r\n"
                + //
                "         TO_CHAR(BL.EX_RETURN_DATE) AS EX_RETURN_DATE,\r\n" + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON, \r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "         BL.STATUS,\r\n" + //
                "         BL.SUBMITTED_DATE, BL.USER_NAME, BL.DATE_TIME\r\n" + //
                "  FROM BORROW_LIST BL\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT RL.APPROVAL_TYPE, RL.ENV_TYPE, '' AS ENV_ID, RL.ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         RL.CUSTOMER_CIF, RL.CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         '' AS CYCLE_ID, '' AS CYCLE_NO, '' AS DESCRIPTION,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         TO_CHAR(RL.RELEASE_ID) AS RELEASE_ID, RL.RELEASE_DATE, TO_CHAR(RL.REASON) AS REASON, \r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "         RL.STATUS,\r\n" + //
                "         RL.SUBMITTED_DATE, RL.USER_NAME, RL.DATE_TIME\r\n" + //
                "  FROM RELEASE_LIST RL\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT ML.APPROVAL_TYPE, ML.ENV_TYPE, '' AS ENV_ID, ML.ENV_NO, TO_CHAR(ML.RECEIPT_SHEET) AS RECEIPT_SHEET, \r\n"
                + //
                "         ML.CUSTOMER_CIF, ML.CUSTOMER_NAME, TO_CHAR(ML.BOX_ID) AS BOX_ID, \r\n" + //
                "         (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = ML.BOX_ID) AS BOX_NO, \r\n" + //
                "         '' AS CYCLE_ID, '' AS CYCLE_NO, '' AS DESCRIPTION,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE, \r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, TO_CHAR(ML.REASON) AS REASON, \r\n" + //
                "         TO_CHAR(ML.MODIFY_ID) AS MODIFY_ID, ML.REQUEST_MODIFY_BY, ML.REQUEST_MODIFY_DEPARTMENT, \r\n"
                + //
                "         ML.STATUS,\r\n" + //
                "         ML.SUBMITTED_DATE, ML.USER_NAME, ML.DATE_TIME\r\n" + //
                "  FROM MODIFY_LIST ML \r\n" + //
                ")Z\r\n" + //
                "WHERE 1 = 1\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR ((LOWER(Z.ENV_NO) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(Z.RECEIPT_SHEET) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (Z.CUSTOMER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                             OR (LOWER(Z.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (Z.BORROWER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                             OR (LOWER(Z.BORROW_NAME) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(Z.REASON) LIKE '%' || LOWER(?) || '%')))\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (Z.ENV_TYPE = ?))\r\n" + //
                "ORDER BY Z.DATE_TIME DESC\r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> envelope = new HashMap<>();

            envelope.put("approvalType", rs.getString("APPROVAL_TYPE"));
            envelope.put("type", rs.getString("ENV_TYPE"));
            // envelope
            envelope.put("id", rs.getString("ENV_ID"));
            envelope.put("envNo", rs.getString("ENV_NO"));
            envelope.put("receiptSheet", rs.getString("RECEIPT_SHEET"));
            envelope.put("customerCif", rs.getString("CUSTOMER_CIF"));
            envelope.put("customerName", rs.getString("CUSTOMER_NAME"));
            envelope.put("boxId", rs.getString("BOX_ID"));
            envelope.put("boxNo", rs.getString("BOX_NO"));
            // cycle
            envelope.put("cycleId", rs.getString("CYCLE_ID"));
            envelope.put("cycleNo", rs.getString("CYCLE_NO"));
            envelope.put("description", rs.getString("DESCRIPTION"));
            // borrow
            envelope.put("borrowId", rs.getString("BORROW_ID"));
            envelope.put("borrowName", rs.getString("BORROW_NAME"));
            envelope.put("purpose", rs.getString("PURPOSE"));
            envelope.put("department", rs.getString("DEPARTMENT"));
            envelope.put("exReturnDate", rs.getString("EX_RETURN_DATE"));
            // release
            envelope.put("releaseId", rs.getString("RELEASE_ID"));
            envelope.put("releaseDate", rs.getString("RELEASE_DATE"));
            envelope.put("reason", rs.getString("REASON"));
            // modify
            envelope.put("modifyId", rs.getString("MODIFY_ID"));
            envelope.put("modifyBy", rs.getString("REQUEST_MODIFY_BY"));
            envelope.put("modifyDepartment", rs.getString("REQUEST_MODIFY_DEPARTMENT"));

            envelope.put("status", rs.getString("STATUS"));
            envelope.put("submittedDate", rs.getString("SUBMITTED_DATE"));
            envelope.put("actionBy", rs.getString("USER_NAME"));

            return envelope;
        }, roleName, roleName, unitCode, roleName, roleName, roleName, branchId,
                roleName, branchId, roleName, roleName, roleName, roleName, unitCode,
                roleName, roleName, roleName, branchId, roleName, branchId,
                roleName, roleName, unitCode, roleName, roleName, roleName, branchId,
                roleName, branchId, roleName, roleName, unitCode, roleName, roleName, roleName, branchId,
                roleName, branchId, search, search, search, search, search, search, search, search,
                type, type, offSet, size);
    }

    public int countApprovalEnvelope(String search, String type, String roleName, String branchId,
            String unitCode, String userId) {

        String sql = "WITH\r\n" + //
                "  ENVELOPE_LIST AS\r\n" + //
                "    (SELECT 'Envelope' AS APPROVAL_TYPE, 'Register' AS ENV_TYPE, T.ENV_ID, MAX(T.ENV_NO) AS ENV_NO,\r\n"
                + //
                "            MAX(T.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n" + //
                "            MAX(T.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(T.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(T.BOX_ID) AS BOX_ID,\r\n" + //
                "            MAX(T.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(V.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(V.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY V.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(V.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_ENVELOPE T LEFT JOIN CIM_USER_LOG V ON T.ENV_ID = V.TABLE_ID\r\n" + //
                "     WHERE V.TABLE_NAME = 'CIM_ENVELOPE'\r\n" + //
                "           AND ((? = 'Admin' AND T.STATUS IN (1, 2, 4, 6, 8)) OR (? = 'ICD_Authorizer' AND T.UNIT_ACRONYM = ? AND T.STATUS = 1)\r\n"
                + //
                "                OR (? = 'CMD_Inputter' AND T.STATUS = 2)\r\n" + //
                "                OR (? = 'CMD_Authorizer' AND T.STATUS = 4)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND T.BRANCH_ID = ? AND T.STATUS = 6)\r\n" + //
                "                OR (? = 'CSD_Authorizer' AND T.BRANCH_ID = ? AND T.STATUS = 8))\r\n" + //
                "     GROUP BY T.ENV_ID),\r\n" + //
                "\r\n" + //
                "  CYCLE_LIST AS\r\n" + //
                "    (SELECT 'Cycle' AS APPROVAL_TYPE, A.CYCLE_ID, MAX(A.CYCLE_NO) AS CYCLE_NO, MAX(A.DESCRIPTION) AS DESCRIPTION,\r\n"
                + //
                "            TO_CHAR(MAX(A.START_DATE), 'YYYY-MM-DD') AS START_DATE,\r\n" + //
                "            TO_CHAR(MAX(A.END_DATE), 'YYYY-MM-DD') AS END_DATE,\r\n" + //
                "            MAX(A.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(B.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(B.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY B.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(B.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_CYCLE A LEFT JOIN CIM_USER_LOG B ON A.CYCLE_ID = B.TABLE_ID\r\n" + //
                "     WHERE B.TABLE_NAME = 'CIM_CYCLE'\r\n" + //
                "           AND A.STATUS = 3\r\n" + //
                "           AND ((? = 'Admin') OR (? IN ('CSD_Authorizer', 'RMD_Authorizer')))\r\n" + //
                "     GROUP BY A.CYCLE_ID),\r\n" + //
                "  BORROW_LIST AS\r\n" + //
                "    (SELECT 'Borrow' AS APPROVAL_TYPE, 'Borrow' AS ENV_TYPE, C.BORROW_ID,\r\n" + //
                "            MAX(C.BORROWER_NAME) AS BORROW_NAME,\r\n" + //
                "            MAX(C.BORROWER_CIF) AS BORROWER_CIF,\r\n" + //
                "            MAX(C.PURPOSE) AS PURPOSE,\r\n" + //
                "            MAX(C.DEPARTMENT) AS DEPARTMENT,\r\n" + //
                "            TO_CHAR(MAX(C.EX_RETURN_DATE), 'YYYY-MM-DD') AS EX_RETURN_DATE,\r\n" + //
                "            MAX(C.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(D.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(D.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY D.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(D.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_BORROW C LEFT JOIN CIM_USER_LOG D ON C.BORROW_ID = D.TABLE_ID\r\n" + //
                "     WHERE D.TABLE_NAME = 'CIM_BORROW'\r\n" + //
                "           AND ((? = 'Admin' AND C.STATUS IN (1, 2, 4, 6, 8)) OR (? = 'ICD_Authorizer' AND C.UNIT_CODE = ? AND C.STATUS = 1)\r\n"
                + //
                "                OR (? = 'CMD_Inputter' AND C.STATUS = 2)\r\n" + //
                "                OR (? = 'CMD_Authorizer' AND C.STATUS = 4)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND C.BRANCH_ID = ? AND C.STATUS = 6)\r\n" + //
                "                OR (? = 'CSD_Authorizer' AND C.BRANCH_ID = ? AND C.STATUS = 8))\r\n" + //
                "     GROUP BY C.BORROW_ID),\r\n" + //
                "  RELEASE_LIST AS\r\n" + //
                "    (SELECT 'Release' AS APPROVAL_TYPE, 'Release' AS ENV_TYPE, E.RELEASE_ID,\r\n" + //
                "            TO_CHAR(MAX(E.RELEASE_DATE), 'YYYY-MM-DD') AS RELEASE_DATE,\r\n" + //
                "            MAX(E.REASON) AS REASON,\r\n" + //
                "            MAX(E.CUSTOMER_CIF) AS CUSTOMER_CIF,\r\n" + //
                "            MAX(E.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(F.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(F.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY F.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(F.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_RELEASE E LEFT JOIN CIM_USER_LOG F ON E.RELEASE_ID = F.TABLE_ID\r\n" + //
                "     WHERE F.TABLE_NAME = 'CIM_RELEASE'\r\n" + //
                "           AND ((? = 'Admin' AND E.STATUS IN (1, 2, 4, 6, 8)) OR (? = 'ICD_Authorizer' AND E.UNIT_CODE = ? AND E.STATUS = 1)\r\n"
                + //
                "                OR (? = 'CMD_Inputter' AND E.STATUS = 2)\r\n" + //
                "                OR (? = 'CMD_Authorizer' AND E.STATUS = 4)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND E.BRANCH_ID = ? AND E.STATUS = 6)\r\n" + //
                "                OR (? = 'CSD_Authorizer' AND E.BRANCH_ID = ? AND E.STATUS = 8))\r\n" + //
                "     GROUP BY E.RELEASE_ID),\r\n" + //
                "  MODIFY_LIST AS\r\n" + //
                "    (SELECT 'Modify' AS APPROVAL_TYPE, 'Modify' AS ENV_TYPE, G.MODIFY_ID,\r\n" + //
                "            MAX(CE.ENV_NO) AS ENV_NO,\r\n" + //
                "            MAX(G.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n" + //
                "            MAX(G.CUSTOMER_CIF) AS CUSTOMER_CIF, MAX(G.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "            MAX(G.BOX_ID) AS BOX_ID,\r\n" + //
                "            MAX(G.REQUEST_MODIFY_BY) AS REQUEST_MODIFY_BY,\r\n" + //
                "            MAX(G.REQUEST_MODIFY_DEPARTMENT) AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "            MAX(G.MODIFY_REASON) AS REASON,\r\n" + //
                "            MAX(G.STATUS) AS STATUS,\r\n" + //
                "            TO_CHAR(MIN(H.DATE_TIME), 'YYYY-MM-DD HH24:MI:SS') AS SUBMITTED_DATE,\r\n" + //
                "            MAX(H.USER_NAME) KEEP (DENSE_RANK FIRST ORDER BY H.DATE_TIME) AS USER_NAME,\r\n" + //
                "            MAX(H.DATE_TIME) AS DATE_TIME\r\n" + //
                "     FROM CIM_MODIFICATION_REQUEST G LEFT JOIN CIM_USER_LOG H ON G.MODIFY_ID = H.TABLE_ID\r\n" + //
                "                                     LEFT JOIN CIM_ENVELOPE CE ON G.ENV_ID = CE.ENV_ID\r\n" + //
                "     WHERE H.TABLE_NAME = 'CIM_MODIFICATION_REQUEST'\r\n" + //
                "           AND ((? = 'Admin' AND G.STATUS IN (1, 2, 4, 6, 8)) OR (? = 'ICD_Authorizer' AND G.UNIT_CODE = ? AND G.STATUS = 1)\r\n"
                + //
                "                OR (? = 'CMD_Inputter' AND G.STATUS = 2)\r\n" + //
                "                OR (? = 'CMD_Authorizer' AND G.STATUS = 4)\r\n" + //
                "                OR (? = 'CSD_Inputter' AND G.BRANCH_ID = ? AND G.STATUS = 6)\r\n" + //
                "                OR (? = 'CSD_Authorizer' AND G.BRANCH_ID = ? AND G.STATUS = 8))\r\n" + //
                "     GROUP BY G.MODIFY_ID)\r\n" + //
                "\r\n" + //
                "SELECT COUNT(*) AS COUNT_VALUE FROM(\r\n" + //
                "  SELECT X.APPROVAL_TYPE, X.ENV_TYPE, TO_CHAR(X.ENV_ID) AS ENV_ID, X.ENV_NO, TO_CHAR(X.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n"
                + //
                "         X.CUSTOMER_CIF, X.CUSTOMER_NAME, TO_CHAR(X.BOX_ID) AS BOX_ID,\r\n" + //
                "         (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = X.BOX_ID) AS BOX_NO,\r\n" + //
                "         '' AS CYCLE_ID, '' AS CYCLE_NO, '' AS DESCRIPTION,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON,\r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "         X.STATUS,\r\n" + //
                "         X.SUBMITTED_DATE, X.USER_NAME, X.DATE_TIME\r\n" + //
                "  FROM  ENVELOPE_LIST X\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT Y.APPROVAL_TYPE, '' AS ENV_TYPE, '' AS ENV_ID, '' AS ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         '' AS CUSTOMER_CIF, '' AS CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         TO_CHAR(Y.CYCLE_ID) AS CYCLE_ID, Y.CYCLE_NO, TO_CHAR(Y.DESCRIPTION) AS DESCRIPTION,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON,\r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "         Y.STATUS,\r\n" + //
                "         Y.SUBMITTED_DATE, Y.USER_NAME, Y.DATE_TIME\r\n" + //
                "  FROM CYCLE_LIST Y\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT BL.APPROVAL_TYPE, BL.ENV_TYPE, '' AS ENV_ID, '' AS ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         '' AS CUSTOMER_CIF, '' AS CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         '' AS CYCLE_ID, '' AS CYCLE_NO, '' AS DESCRIPTION,\r\n" + //
                "         TO_CHAR(BL.BORROW_ID) AS BORROW_ID, TO_CHAR(BL.BORROW_NAME) AS BORROW_NAME,\r\n" + //
                "         TO_CHAR(BL.BORROWER_CIF) AS BORROWER_CIF, TO_CHAR(BL.PURPOSE) AS PURPOSE, TO_CHAR(BL.DEPARTMENT) AS DEPARTMENT,\r\n"
                + //
                "         TO_CHAR(BL.EX_RETURN_DATE) AS EX_RETURN_DATE,\r\n" + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, '' AS REASON,\r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "         BL.STATUS,\r\n" + //
                "         BL.SUBMITTED_DATE, BL.USER_NAME, BL.DATE_TIME\r\n" + //
                "  FROM BORROW_LIST BL\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT RL.APPROVAL_TYPE, RL.ENV_TYPE, '' AS ENV_ID, '' AS ENV_NO, '' AS RECEIPT_SHEET,\r\n" + //
                "         RL.CUSTOMER_CIF, '' AS CUSTOMER_NAME, '' AS BOX_ID, '' AS BOX_NO,\r\n" + //
                "         '' AS CYCLE_ID, '' AS CYCLE_NO, '' AS DESCRIPTION,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         TO_CHAR(RL.RELEASE_ID) AS RELEASE_ID, RL.RELEASE_DATE, TO_CHAR(RL.REASON) AS REASON,\r\n" + //
                "         '' AS MODIFY_ID, '' AS REQUEST_MODIFY_BY, '' AS REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "         RL.STATUS,\r\n" + //
                "         RL.SUBMITTED_DATE, RL.USER_NAME, RL.DATE_TIME\r\n" + //
                "  FROM RELEASE_LIST RL\r\n" + //
                "  UNION ALL\r\n" + //
                "  SELECT ML.APPROVAL_TYPE, ML.ENV_TYPE, '' AS ENV_ID, ML.ENV_NO, TO_CHAR(ML.RECEIPT_SHEET) AS RECEIPT_SHEET,\r\n"
                + //
                "         ML.CUSTOMER_CIF, ML.CUSTOMER_NAME, TO_CHAR(ML.BOX_ID) AS BOX_ID,\r\n" + //
                "         (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = ML.BOX_ID) AS BOX_NO,\r\n" + //
                "         '' AS CYCLE_ID, '' AS CYCLE_NO, '' AS DESCRIPTION,\r\n" + //
                "         '' AS BORROW_ID, '' AS BORROW_NAME, '' AS BORROWER_CIF, '' AS PURPOSE, '' AS DEPARTMENT, '' AS EX_RETURN_DATE,\r\n"
                + //
                "         '' AS RELEASE_ID, '' AS RELEASE_DATE, TO_CHAR(ML.REASON) AS REASON,\r\n" + //
                "         TO_CHAR(ML.MODIFY_ID) AS MODIFY_ID, ML.REQUEST_MODIFY_BY, ML.REQUEST_MODIFY_DEPARTMENT,\r\n" + //
                "         ML.STATUS,\r\n" + //
                "         ML.SUBMITTED_DATE, ML.USER_NAME, ML.DATE_TIME\r\n" + //
                "  FROM MODIFY_LIST ML\r\n" + //
                "\r\n" + //
                ")Z\r\n" + //
                "WHERE 1 = 1\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR ((LOWER(Z.ENV_NO) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (LOWER(Z.RECEIPT_SHEET) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (Z.CUSTOMER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                             OR (LOWER(Z.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "                             OR (Z.BORROWER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                             OR (LOWER(Z.BORROW_NAME) LIKE '%' || LOWER(?) || '%')\r\n" + //
                "               OR (LOWER(Z.REASON) LIKE '%' || LOWER(?) || '%')))\r\n" + //
                "      AND ((TRIM(?) IS NULL) OR (Z.ENV_TYPE = ?)) ";

        return jdbcTemplate.queryForObject(sql, Integer.class,
                roleName, roleName, unitCode, roleName, roleName, roleName, branchId,
                roleName, branchId, roleName, roleName, roleName, roleName, unitCode,
                roleName, roleName, roleName, branchId, roleName, branchId,
                roleName, roleName, unitCode, roleName, roleName, roleName, branchId,
                roleName, branchId, roleName, roleName, unitCode, roleName, roleName, roleName, branchId,
                roleName, branchId, search, search, search, search, search, search, search, search,
                type, type);
    }

    public List<Envelope> getEnvelopeByBoxId(int page, int size, String boxId) {

        int offSet = (page - 1) * size;
        String sql = "SELECT T.ENV_ID, T.ENV_NO, T.RECEIPT_SHEET, \r\n" + //
                "       T.CUSTOMER_CIF, T.CUSTOMER_NAME, \r\n" + //
                "       T.STATUS\r\n" + //
                "FROM CIM_ENVELOPE T\r\n" + //
                "WHERE T.BOX_ID = ? AND T.STATUS IN (10, 12)\r\n" + //
                "ORDER BY T.ENV_ID DESC \r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Envelope envelope = new Envelope();

            envelope.setId(rs.getString("ENV_ID"));
            envelope.setEnvNo(rs.getString("ENV_NO"));
            envelope.setReceiptSheet(rs.getString("RECEIPT_SHEET"));
            envelope.setCustomerCif(rs.getString("CUSTOMER_CIF"));
            envelope.setCustomerName(rs.getString("CUSTOMER_NAME"));
            envelope.setStatus(rs.getString("STATUS"));

            return envelope;
        }, boxId, offSet, size);
    }

    public int getEnvelopeByBoxIdCount(String boxId) {
        String sql = "SELECT COUNT(*) AS COUNT_VALUE " + //
                "FROM CIM_ENVELOPE T " + //
                "WHERE T.BOX_ID = ?  AND T.STATUS IN (10, 12)";

        return jdbcTemplate.queryForObject(sql, Integer.class, boxId);
    }

    public List<Map<String, String>> getUnitSelect(String search) {
        String sql = "SELECT T.UNIT_ACRONYM, T.UNIT_NAME \r\n" + //
                "FROM CIM_UNIT T\r\n" + //
                "WHERE ((TRIM(?) IS NULL) OR (UPPER(T.UNIT_NAME) LIKE ('%' || UPPER(?) || '%') OR UPPER(T.UNIT_ACRONYM) LIKE ('%' || UPPER(?) || '%')))";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, String> unit = new HashMap<>();

            unit.put("value", rs.getString("UNIT_ACRONYM"));
            unit.put("text", rs.getString("UNIT_NAME"));

            return unit;
        }, search, search, search);
    }

    public List<Map<String, String>> getEnvelopeByCif(String cif) {
        String sql = "SELECT T.ENV_ID, T.ENV_NO, T.RECEIPT_SHEET, T.STATUS, \r\n" + //
                "       T.BOX_ID, \r\n" + //
                "       (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = T.BOX_ID) AS BOX_NO, \r\n" + //
                "       (SELECT COUNT(*) FROM CIM_MORTGAGE WHERE ENV_ID = T.ENV_ID) AS COUNT_MORTGAGE, \r\n" + //
                "       (SELECT COUNT(*) FROM CIM_COLLATERAL WHERE ENV_ID = T.ENV_ID) AS COUNT_COLLATERAL\r\n" + //
                "FROM CIM_ENVELOPE T\r\n" + //
                "WHERE T.STATUS = 10\r\n" + //
                "      AND T.CUSTOMER_CIF = ?";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, String> map = new HashMap<>();

            map.put("envId", rs.getString("ENV_ID"));
            map.put("envNo", rs.getString("ENV_NO"));
            map.put("receiptSheet", rs.getString("RECEIPT_SHEET"));
            map.put("status", rs.getString("STATUS"));
            map.put("boxId", rs.getString("BOX_ID"));
            map.put("boxNo", rs.getString("BOX_NO"));
            map.put("countMortgage", rs.getString("COUNT_MORTGAGE"));
            map.put("countCollateral", rs.getString("COUNT_COLLATERAL"));

            return map;
        }, cif);
    }

    public List<Map<String, String>> getEnvelopeByCifForRelease(String cif) {
        String sql = "SELECT T.ENV_ID, T.ENV_NO, T.RECEIPT_SHEET, T.STATUS, \r\n" + //
                "       T.BOX_ID, \r\n" + //
                "       (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = T.BOX_ID) AS BOX_NO, \r\n" + //
                "       (SELECT COUNT(*) FROM CIM_MORTGAGE WHERE ENV_ID = T.ENV_ID) AS COUNT_MORTGAGE, \r\n" + //
                "       (SELECT COUNT(*) FROM CIM_COLLATERAL WHERE ENV_ID = T.ENV_ID) AS COUNT_COLLATERAL\r\n" + //
                "FROM CIM_ENVELOPE T\r\n" + //
                "WHERE T.STATUS = 10\r\n" + //
                "      AND T.CUSTOMER_CIF = ?";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, String> map = new HashMap<>();

            map.put("envId", rs.getString("ENV_ID"));
            map.put("envNo", rs.getString("ENV_NO"));
            map.put("receiptSheet", rs.getString("RECEIPT_SHEET"));
            map.put("status", rs.getString("STATUS"));
            map.put("boxId", rs.getString("BOX_ID"));
            map.put("boxNo", rs.getString("BOX_NO"));
            map.put("countMortgage", rs.getString("COUNT_MORTGAGE"));
            map.put("countCollateral", rs.getString("COUNT_COLLATERAL"));

            return map;
        }, cif);
    }

}