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
public class ModificationRepository {

    private static final Logger log = LoggerFactory.getLogger(ModificationRepository.class);

    @Value("${spring.datasource.applicationdb.schema}")
    private String dbSchema;

    @Value("${spring.datasource.applicationdb.catalog-name}")
    private String catalogName;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JdbcTemplate jdbcTemplate;

    private SimpleJdbcCall modificationCreateCall;
    private SimpleJdbcCall modificationEditCall;
    private SimpleJdbcCall modificationApproveCall;
    private SimpleJdbcCall modificationRejectCall;
    private SimpleJdbcCall mortgageModificationCreateCall;
    private SimpleJdbcCall modificationUserLogCall;
    private SimpleJdbcCall collateralModificationCreateCall;
    private SimpleJdbcCall mortgageModificationEditCall;
    private SimpleJdbcCall collateralModificationEditCall;
    private SimpleJdbcCall collateralModificationUpdateNoCall;
    private SimpleJdbcCall collateralModificationValidationCall;
    private SimpleJdbcCall modEnvValidateCall;
    private SimpleJdbcCall modEnvItemValidateCall;
    private SimpleJdbcCall modItemRemoveableCall;

    public ModificationRepository(
            @Qualifier("applicationJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    private void init() {
        this.modificationCreateCall = modificationCreateCall("MODIFICATION_CREATE");
        this.modificationEditCall = modificationEditCall("MODIFICATION_EDIT");
        this.modificationApproveCall = modificationApproveCall("MODIFICATION_APPROVE");
        this.modificationRejectCall = modificationRejectCall("MODIFICATION_REJECT");
        this.mortgageModificationCreateCall = mortgageModificationCreateCall("MORTGAGE_MOFICATION_CREATE");
        this.modificationUserLogCall = modificationUserLogCall("MODIFICATION_USER_LOG");
        this.collateralModificationCreateCall = collateralModificationCreateCall("COLLATERAL_MODIFICATION_CREATE");
        this.mortgageModificationEditCall = mortgageModificationEditCall("MORTGAGE_MOFICATION_EDIT");
        this.collateralModificationEditCall = collateralModificationEditCall("COLLATERAL_MODIFICATION_EDIT");
        this.collateralModificationUpdateNoCall = collateralModificationUpdateNoCall(
                "COLLATERAL_MODIFICATION_UPDATE_NO");
        this.collateralModificationValidationCall = collateralModificationValidationCall(
                "COLLATERAL_MODIFICATION_VALIDATION");
        this.modEnvValidateCall = modEnvValidateCall("MOD_ENV_VALIDATE");
        this.modEnvItemValidateCall = modEnvItemValidateCall("MOD_ENV_ITEM_VALIDATE");
        this.modItemRemoveableCall = modItemRemoveableCall("MOD_ITEM_REMOVEABLE");
    }

    private SimpleJdbcCall modificationCreateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT_CODE", Types.VARCHAR),
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_RECEIPT_SHEET", Types.VARCHAR),
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlParameter("IN_CUSTOMER_CIF", Types.VARCHAR),
                        new SqlParameter("IN_CUSTOMER_NAME", Types.VARCHAR),
                        new SqlParameter("IN_RECEIVE_DATE", Types.VARCHAR),
                        new SqlParameter("IN_REGISTER_DATE", Types.VARCHAR),
                        new SqlParameter("IN_ADDRESS", Types.NVARCHAR),
                        new SqlParameter("IN_MODIFY_BY", Types.VARCHAR),
                        new SqlParameter("IN_MODIFY_DEPARTMENT", Types.VARCHAR),
                        new SqlParameter("IN_REASON", Types.NVARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR),
                        new SqlOutParameter("OUT_ID", Types.VARCHAR));
    }

    private SimpleJdbcCall modificationEditCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_MODIFY_ID", Types.VARCHAR),
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_RECEIPT_SHEET", Types.VARCHAR),
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlParameter("IN_CUSTOMER_CIF", Types.VARCHAR),
                        new SqlParameter("IN_CUSTOMER_NAME", Types.VARCHAR),
                        new SqlParameter("IN_RECEIVE_DATE", Types.VARCHAR),
                        new SqlParameter("IN_REGISTER_DATE", Types.VARCHAR),
                        new SqlParameter("IN_ADDRESS", Types.NVARCHAR),
                        new SqlParameter("IN_MODIFY_BY", Types.VARCHAR),
                        new SqlParameter("IN_MODIFY_DEPARTMENT", Types.VARCHAR),
                        new SqlParameter("IN_REASON", Types.NVARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall modificationApproveCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_MODIFY_ID", Types.VARCHAR),
                        new SqlParameter("IN_PHASE", Types.VARCHAR),
                        new SqlParameter("IN_BOX_ID", Types.VARCHAR),
                        new SqlParameter("IN_RECEIPT_SHEET", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall modificationRejectCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_MODIFY_ID", Types.VARCHAR),
                        new SqlParameter("IN_PHASE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall mortgageModificationCreateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_MODIFY_ID", Types.VARCHAR),
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_MORTGAGE_ID", Types.VARCHAR),
                        new SqlParameter("IN_MORTGAGE_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_MORTGAGE_REF", Types.NVARCHAR),
                        new SqlParameter("IN_QTY", Types.VARCHAR),
                        new SqlParameter("IN_ORIGINAL", Types.VARCHAR),
                        new SqlParameter("IN_TRUE_COPY", Types.VARCHAR),
                        new SqlParameter("IN_COPY_SIGN", Types.VARCHAR),
                        new SqlParameter("IN_COPY", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall mortgageModificationEditCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_MORTGAGE_MOD_ID", Types.VARCHAR),
                        new SqlParameter("IN_MODIFY_ID", Types.VARCHAR),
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

    private SimpleJdbcCall modificationUserLogCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_MODIFY_ID", Types.VARCHAR),
                        new SqlParameter("IN_USER_ID", Types.VARCHAR),
                        new SqlParameter("IN_USER_NAME", Types.VARCHAR),
                        new SqlParameter("IN_ACTION_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_COMMENT", Types.NVARCHAR),
                        new SqlParameter("IN_DESCRIPTION", Types.VARCHAR),
                        new SqlParameter("IN_BRANCH_ID", Types.VARCHAR),
                        new SqlParameter("IN_UNIT_CODE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall collateralModificationCreateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_MODIFY_ID", Types.VARCHAR),
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_NO", Types.NVARCHAR),
                        new SqlParameter("IN_COLLATERAL_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_ORIGINAL", Types.VARCHAR),
                        new SqlParameter("IN_QTY", Types.VARCHAR),
                        new SqlParameter("IN_AMOUNT_VALUATION", Types.VARCHAR),
                        new SqlParameter("IN_AMOUNT_VALUATION_KHR", Types.VARCHAR),
                        new SqlParameter("IN_ISSUED_DATE", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_STATUS", Types.VARCHAR),
                        new SqlParameter("IN_T24_COLLATERAL_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall collateralModificationEditCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_COLLATERAL_MOD_ID", Types.VARCHAR),
                        new SqlParameter("IN_MODIFY_ID", Types.VARCHAR),
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_NO", Types.NVARCHAR),
                        new SqlParameter("IN_COLLATERAL_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_ORIGINAL", Types.VARCHAR),
                        new SqlParameter("IN_QTY", Types.VARCHAR),
                        new SqlParameter("IN_AMOUNT_VALUATION", Types.VARCHAR),
                        new SqlParameter("IN_AMOUNT_VALUATION_KHR", Types.VARCHAR),
                        new SqlParameter("IN_ISSUED_DATE", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_STATUS", Types.VARCHAR),
                        new SqlParameter("IN_T24_COLLATERAL_ID", Types.VARCHAR),
                        new SqlParameter("IN_STATUS", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall collateralModificationUpdateNoCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_MODIFY_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_NO", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall collateralModificationValidationCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_MODIFY_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_ID", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_NO", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall modEnvValidateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall modEnvItemValidateCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ITEM_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_ITEM_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    private SimpleJdbcCall modItemRemoveableCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ITEM_LIST", Types.VARCHAR),
                        new SqlParameter("IN_ITEM_TYPE", Types.VARCHAR),
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public String modificationCreate(String branchId, String unitCode, String envId, String receiptSheet, String boxId,
            String customerCif,
            String customerName, String receiveDate, String registerDate, String address,
            String modifyBy, String modifyDepartment, String reason) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT_CODE", unitCode)
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_RECEIPT_SHEET", receiptSheet)
                .addValue("IN_BOX_ID", boxId)
                .addValue("IN_CUSTOMER_CIF", customerCif)
                .addValue("IN_CUSTOMER_NAME", customerName)
                .addValue("IN_RECEIVE_DATE", receiveDate)
                .addValue("IN_REGISTER_DATE", registerDate)
                .addValue("IN_ADDRESS", address)
                .addValue("IN_MODIFY_BY", modifyBy)
                .addValue("IN_MODIFY_DEPARTMENT", modifyDepartment)
                .addValue("IN_REASON", reason);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = modificationCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            responseMap.put("out_id", out.get("OUT_ID"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing modificationCreateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureExceptionWithOutId(e);
        }
    }

    public String modificationCreate(String envId, String receiptSheet, String boxId, String customerCif,
            String customerName, String receiveDate, String registerDate, String address,
            String modifyBy, String modifyDepartment, String reason) {
        return modificationCreate(null, null, envId, receiptSheet, boxId, customerCif, customerName, receiveDate,
                registerDate, address, modifyBy, modifyDepartment, reason);
    }

    public String modificationEdit(String modifyId, String envId, String receiptSheet, String boxId,
            String customerCif, String customerName, String receiveDate, String registerDate,
            String address, String modifyBy, String modifyDepartment, String reason) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_MODIFY_ID", modifyId)
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_RECEIPT_SHEET", receiptSheet)
                .addValue("IN_BOX_ID", boxId)
                .addValue("IN_CUSTOMER_CIF", customerCif)
                .addValue("IN_CUSTOMER_NAME", customerName)
                .addValue("IN_RECEIVE_DATE", receiveDate)
                .addValue("IN_REGISTER_DATE", registerDate)
                .addValue("IN_ADDRESS", address)
                .addValue("IN_MODIFY_BY", modifyBy)
                .addValue("IN_MODIFY_DEPARTMENT", modifyDepartment)
                .addValue("IN_REASON", reason);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = modificationEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing modificationEditCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String modificationApprove(String modifyId, String phase, String boxId, String receiptSheet) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_MODIFY_ID", modifyId)
                .addValue("IN_PHASE", phase)
                .addValue("IN_BOX_ID", boxId)
                .addValue("IN_RECEIPT_SHEET", receiptSheet);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = modificationApproveCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing modificationApproveCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String modificationReject(String modifyId, String phase) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_MODIFY_ID", modifyId)
                .addValue("IN_PHASE", phase);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = modificationRejectCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing modificationRejectCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String mortgageModificationCreate(String modifyId, String envId, String mortgageId,
            String mortgageType, String mortgageRef, String qty, String original,
            String trueCopy, String copySign, String copy) {
        SqlParameterSource in = new MapSqlParameterSource()

                .addValue("IN_MODIFY_ID", modifyId)
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_MORTGAGE_ID", mortgageId)
                .addValue("IN_MORTGAGE_TYPE", mortgageType)
                .addValue("IN_MORTGAGE_REF", mortgageRef)
                .addValue("IN_QTY", qty)
                .addValue("IN_ORIGINAL", original)
                .addValue("IN_TRUE_COPY", trueCopy)
                .addValue("IN_COPY_SIGN", copySign)
                .addValue("IN_COPY", copy);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = mortgageModificationCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing mortgageModificationCreateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String modificationUserLog(String modifyId, String userId, String userName, String actionType,
            String comment, String description, String branchId, String unitCode) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_MODIFY_ID", modifyId)
                .addValue("IN_USER_ID", userId)
                .addValue("IN_USER_NAME", userName)
                .addValue("IN_ACTION_TYPE", actionType)
                .addValue("IN_COMMENT", comment)
                .addValue("IN_DESCRIPTION", description)
                .addValue("IN_BRANCH_ID", branchId)
                .addValue("IN_UNIT_CODE", unitCode);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = modificationUserLogCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing modificationUserLogCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String collateralModificationCreate(String modifyId, String envId, String collateralId,
            String collateralNo, String collateralType, String original, String qty,
            String amountValuation, String amountValuationKhr, String issuedDate, String collateralStatus,
            String t24CollateralId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_MODIFY_ID", modifyId)
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_COLLATERAL_ID", collateralId)
                .addValue("IN_COLLATERAL_NO", collateralNo)
                .addValue("IN_COLLATERAL_TYPE", collateralType)
                .addValue("IN_ORIGINAL", original)
                .addValue("IN_QTY", qty)
                .addValue("IN_AMOUNT_VALUATION", amountValuation)
                .addValue("IN_AMOUNT_VALUATION_KHR", amountValuationKhr)
                .addValue("IN_ISSUED_DATE", issuedDate)
                .addValue("IN_COLLATERAL_STATUS", collateralStatus)
                .addValue("IN_T24_COLLATERAL_ID", t24CollateralId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = collateralModificationCreateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing collateralModificationCreateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String mortgageModificationEdit(String mortgageModId, String modifyId, String envId, String mortgageId,
            String mortgageType, String mortgageRef, String qty, String original,
            String trueCopy, String copySign, String copy, String status) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_MORTGAGE_MOD_ID", mortgageModId)
                .addValue("IN_MODIFY_ID", modifyId)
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
            Map<String, Object> out = mortgageModificationEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing mortgageModificationEditCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String collateralModificationEdit(String collateralModId, String modifyId, String envId, String collateralId,
            String collateralNo, String collateralType, String original, String qty,
            String amountValuation, String amountValuationKhr, String issuedDate, String collateralStatus,
            String t24CollateralId, String status) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_COLLATERAL_MOD_ID", collateralModId)
                .addValue("IN_MODIFY_ID", modifyId)
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_COLLATERAL_ID", collateralId)
                .addValue("IN_COLLATERAL_NO", collateralNo)
                .addValue("IN_COLLATERAL_TYPE", collateralType)
                .addValue("IN_ORIGINAL", original)
                .addValue("IN_QTY", qty)
                .addValue("IN_AMOUNT_VALUATION", amountValuation)
                .addValue("IN_AMOUNT_VALUATION_KHR", amountValuationKhr)
                .addValue("IN_ISSUED_DATE", issuedDate)
                .addValue("IN_COLLATERAL_STATUS", collateralStatus)
                .addValue("IN_T24_COLLATERAL_ID", t24CollateralId)
                .addValue("IN_STATUS", status);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = collateralModificationEditCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing collateralModificationEditCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String collateralModificationUpdateNo(String modifyId, String collateralId, String collateralNo) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_MODIFY_ID", modifyId)
                .addValue("IN_COLLATERAL_ID", collateralId)
                .addValue("IN_COLLATERAL_NO", collateralNo);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = collateralModificationUpdateNoCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing collateralModificationUpdateNoCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String collateralModificationValidation(String modifyId, String collateralId, String collateralNo) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_MODIFY_ID", modifyId)
                .addValue("IN_COLLATERAL_ID", collateralId)
                .addValue("IN_COLLATERAL_NO", collateralNo);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = collateralModificationValidationCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing collateralModificationValidationCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String modEnvValidate(String envId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = modEnvValidateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing modEnvValidateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String modificationEnvValidate(String envId) {
        return modEnvValidate(envId);
    }

    public String modEnvItemValidate(String itemType, String itemId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ITEM_TYPE", itemType)
                .addValue("IN_ITEM_ID", itemId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = modEnvItemValidateCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing modEnvItemValidateCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String modificationEnvItemValidate(String itemType, String itemId) {
        return modEnvItemValidate(itemType, itemId);
    }

    public String modItemRemoveable(String itemList, String itemType, String envId) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ITEM_LIST", itemList)
                .addValue("IN_ITEM_TYPE", itemType)
                .addValue("IN_ENV_ID", envId);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = modItemRemoveableCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing modItemRemoveableCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public String modificationItemRemoveable(String itemList, String itemType, String envId) {
        return modItemRemoveable(itemList, itemType, envId);
    }

    public Map<String, Object> getModificationById(String modifyId) {
        String sql = "SELECT T.MODIFY_ID, T.ENV_ID, \r\n" + //
                "       (SELECT ENV_NO FROM CIM_ENVELOPE WHERE ENV_ID = T.ENV_ID) AS ENV_NO, \r\n" + //
                "       T.CUSTOMER_CIF, T.CUSTOMER_NAME, T.ADDRESS, T.RECEIPT_SHEET, \r\n" + //
                "       T.BOX_ID, \r\n" + //
                "       (SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = T.BOX_ID) AS BOX_NO, \r\n" + //
                "       TO_CHAR(T.RECEIVE_DATE, 'YYYY-MM-DD') AS RECEIVE_DATE, \r\n" + //
                "       TO_CHAR(T.REGISTER_DATE, 'YYYY-MM-DD') AS REGISTER_DATE, \r\n" + //
                "       T.REQUEST_MODIFY_BY, T.REQUEST_MODIFY_DEPARTMENT, \r\n" + //
                "       T.MODIFY_REASON, \r\n" + //
                "       T.STATUS\r\n" + //
                "FROM CIM_MODIFICATION_REQUEST T \r\n" + //
                "WHERE T.MODIFY_ID = ?";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            Map<String, Object> modify = new HashMap<>();

            modify.put("modifyId", rs.getString("MODIFY_ID"));
            modify.put("envId", rs.getString("ENV_ID"));
            modify.put("envNo", rs.getString("ENV_NO"));
            modify.put("customerCif", rs.getString("CUSTOMER_CIF"));
            modify.put("customerName", rs.getString("CUSTOMER_NAME"));
            modify.put("address", rs.getString("ADDRESS"));
            modify.put("receiptSheet", rs.getString("RECEIPT_SHEET"));
            modify.put("boxId", rs.getString("BOX_ID"));
            modify.put("boxNo", rs.getString("BOX_NO"));
            modify.put("receiveDate", rs.getString("RECEIVE_DATE"));
            modify.put("registerDate", rs.getString("REGISTER_DATE"));
            modify.put("modifyBy", rs.getString("REQUEST_MODIFY_BY"));
            modify.put("modifyDepartment", rs.getString("REQUEST_MODIFY_DEPARTMENT"));
            modify.put("reason", rs.getString("MODIFY_REASON"));
            modify.put("status", rs.getString("STATUS"));

            return modify;
        }, modifyId);
    }

    public List<Map<String, Object>> getMortgageModificationByModifyId(String modifyId) {
        String sql = "SELECT T.MORTGAGE_MOD_ID, T.MORTGAGE_ID, T.MORTGAGE_TYPE_ID, \r\n" + //
                "       (SELECT MORTGAGE_TYPE_NAME FROM CIM_MORTGAGE_TYPE WHERE MORTGAGE_TYPE_ID = T.MORTGAGE_TYPE_ID) AS MORTGAGE_TYPE_NAME, \r\n"
                + //
                "       T.MORTGAGE_REF, T.QTY, T.ORIGINAL, T.TRUE_COPY, T.COPY_SIGN, T.COPY, T.MORTGAGE_STATUS\r\n" + //
                "FROM CIM_MORTGAGE_MODIFICATION T \r\n" + //
                "WHERE T.MODIFY_ID = ? ORDER BY T.MORTGAGE_MOD_ID ASC";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> mortgages = new HashMap<>();

            mortgages.put("mortgageModId", rs.getString("MORTGAGE_MOD_ID"));
            mortgages.put("mortgageId", rs.getString("MORTGAGE_ID"));
            mortgages.put("mortgageType", rs.getString("MORTGAGE_TYPE_ID"));
            mortgages.put("mortgageTypeName", rs.getString("MORTGAGE_TYPE_NAME"));
            mortgages.put("mortgageRef", rs.getString("MORTGAGE_REF"));
            mortgages.put("qty", rs.getString("QTY"));
            mortgages.put("original", rs.getString("ORIGINAL"));
            mortgages.put("trueCopy", rs.getString("TRUE_COPY"));
            mortgages.put("copySign", rs.getString("COPY_SIGN"));
            mortgages.put("copy", rs.getString("COPY"));
            mortgages.put("mortStatus", rs.getString("MORTGAGE_STATUS"));

            return mortgages;
        }, modifyId);
    }

    public List<Map<String, Object>> getCollateralModificationByModifyId(String modifyId) {
        String sql = "SELECT T.COLLATERAL_MOD_ID, T.COLLATERAL_ID, T.COLLATERAL_NO, T.COLLATERAL_TYPE, \r\n" + //
                "       T.ORIGINAL, T.QTY, T.AMOUNT_VALUATION, T.AMOUNT_VALUATION_KHR, \r\n" + //
                "       TO_CHAR(T.ISSUED_DATE, 'YYYY-MM-DD') AS ISSUED_DATE, \r\n" + //
                "       T.T24_COLLATERAL_ID, T.COLLATERAL_STATUS\r\n" + //
                "FROM CIM_COLLATERAL_MODIFICATION T \r\n" + //
                "WHERE T.MODIFY_ID = ? ORDER BY T.COLLATERAL_MOD_ID ASC";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> collateral = new HashMap<>();

            collateral.put("collateralModId", rs.getString("COLLATERAL_MOD_ID"));
            collateral.put("collateralId", rs.getString("COLLATERAL_ID"));
            collateral.put("collateralNo", rs.getString("COLLATERAL_NO"));
            collateral.put("collateralType", rs.getString("COLLATERAL_TYPE"));
            collateral.put("original", rs.getString("ORIGINAL"));
            collateral.put("qty", rs.getString("QTY"));
            collateral.put("amountValuation", rs.getString("AMOUNT_VALUATION"));
            collateral.put("amountValuationKhr", rs.getString("AMOUNT_VALUATION_KHR"));
            collateral.put("issuedDate", rs.getString("ISSUED_DATE"));
            collateral.put("collStatus", rs.getString("COLLATERAL_STATUS"));
            collateral.put("t24CollateralId", rs.getString("T24_COLLATERAL_ID"));

            return collateral;
        }, modifyId);
    }

    public List<UserHistory> getUserHistoriesByModifyId(String modifyId) {
        String sql = "SELECT T.USER_ID, T.USER_NAME, TO_CHAR(T.DATE_TIME, 'YYYY-MM-DD HH24:MI:SS')\r\n" + //
                "AS DATE_TIME,\r\n" + //
                "T.DESCRIPTION, T.COMMENTED\r\n" + //
                "FROM CIM_USER_LOG T\r\n" + //
                "WHERE T.TABLE_NAME = 'CIM_MODIFICATION_REQUEST'\r\n" + //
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
        }, modifyId);
    }

}
