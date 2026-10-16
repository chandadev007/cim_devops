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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.main.utils.Utilities;

import jakarta.annotation.PostConstruct;
import tools.jackson.databind.ObjectMapper;

@Repository
public class ReconciliationRepository {

    private static final Logger log = LoggerFactory.getLogger(ReconciliationRepository.class);

    @Value("${spring.datasource.applicationdb.schema}")
    private String dbSchema;

    @Value("${spring.datasource.applicationdb.catalog-name}")
    private String catalogName;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JdbcTemplate jdbcTemplate;

    private SimpleJdbcCall reconcileImportCall;

    public ReconciliationRepository(
            @Qualifier("applicationJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    private void init() {
        this.reconcileImportCall = reconcileImportCall("RECONCILE_IMPORT");
    }

    private SimpleJdbcCall reconcileImportCall(String procedureName) {
        return new SimpleJdbcCall(jdbcTemplate)
                .withSchemaName(dbSchema)
                .withCatalogName(catalogName)
                .withProcedureName(procedureName)
                .declareParameters(
                        new SqlParameter("IN_ENV_ID", Types.VARCHAR),
                        new SqlParameter("IN_STATUS_MATCH", Types.VARCHAR),
                        new SqlParameter("IN_COLLATERAL_ID_MATCH", Types.VARCHAR),
                        new SqlParameter("IN_CIF_MATCH", Types.VARCHAR),
                        new SqlParameter("IN_EXPOSURE_VALUE_MATCH", Types.VARCHAR),
                        new SqlParameter("IN_CIM_STATUS", Types.VARCHAR),
                        new SqlParameter("IN_T24_STATUS", Types.VARCHAR),
                        new SqlParameter("IN_CIM_COLLATERAL_ID", Types.VARCHAR),
                        new SqlParameter("IN_T24_COLLATERAL_ID", Types.VARCHAR),
                        new SqlParameter("IN_CIM_CIF_NUMBER", Types.VARCHAR),
                        new SqlParameter("IN_T24_CIF_NUMBER", Types.VARCHAR),
                        new SqlParameter("IN_CIM_EXPOSURE_VALUE", Types.VARCHAR),
                        new SqlParameter("IN_T24_EXPOSURE_VALUE", Types.VARCHAR),
                        new SqlParameter("IN_CIM_NAME_CUSTOMER", Types.VARCHAR),
                        new SqlParameter("IN_T24_NAME_CUSTOMER", Types.VARCHAR),
                        new SqlOutParameter("P_RESULT", Types.VARCHAR));
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public String reconcileImport(String envId, String statusMatch, String collateralIdMatch, String cifMatch,
            String exposureValueMatch, String cimStatus, String t24Status,
            String cimCollateralId, String t24CollateralId,
            String cimCifNumber, String t24CifNumber,
            String cimExposureValue, String t24ExposureValue,
            String cimNameCustomer, String t24NameCustomer) {
        SqlParameterSource in = new MapSqlParameterSource()
                .addValue("IN_ENV_ID", envId)
                .addValue("IN_STATUS_MATCH", statusMatch)
                .addValue("IN_COLLATERAL_ID_MATCH", collateralIdMatch)
                .addValue("IN_CIF_MATCH", cifMatch)
                .addValue("IN_EXPOSURE_VALUE_MATCH", exposureValueMatch)
                .addValue("IN_CIM_STATUS", cimStatus)
                .addValue("IN_T24_STATUS", t24Status)
                .addValue("IN_CIM_COLLATERAL_ID", cimCollateralId)
                .addValue("IN_T24_COLLATERAL_ID", t24CollateralId)
                .addValue("IN_CIM_CIF_NUMBER", cimCifNumber)
                .addValue("IN_T24_CIF_NUMBER", t24CifNumber)
                .addValue("IN_CIM_EXPOSURE_VALUE", cimExposureValue)
                .addValue("IN_T24_EXPOSURE_VALUE", t24ExposureValue)
                .addValue("IN_CIM_NAME_CUSTOMER", cimNameCustomer)
                .addValue("IN_T24_NAME_CUSTOMER", t24NameCustomer);

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, Object> out = reconcileImportCall.execute(in);
            responseMap.put("p_result", out.get("P_RESULT"));
            return objectMapper.writeValueAsString(responseMap);
        } catch (Exception e) {
            log.error("Error executing reconcileImportCall: {}", e.getMessage(), e);
            return Utilities.formatProcedureException(e);
        }
    }

    public List<Map<String, Object>> getCollateralListFromCIM() {
        String sql = "SELECT T.COLLERTAL_NO, T.T24_COLLATERAL_ID, T.ORIGINAL, T.QTY, \r\n" + //
                "       T.AMOUNT_VALUATION, T.AMOUNT_VALUATION_KHR, \r\n" + //
                "       TO_CHAR(T.ISSUED_DATE, 'YYYY-MM-DD') AS ISSUED_DATE, T.T24_COLLATERAL_ID, \r\n" + //
                "       T.COLLERTAL_TYPE, T.COLLATERAL_STATUS, \r\n" + //
                "       V.ENV_ID, V.CUSTOMER_CIF, V.CUSTOMER_NAME, V.ENV_ID\r\n" + //
                "FROM CIM_COLLATERAL T, CIM_ENVELOPE V \r\n" + //
                "WHERE V.ENV_ID = T.ENV_ID AND  V.STATUS = 10 ";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> map = new HashMap<>();

            map.put("collateralId", rs.getString("T24_COLLATERAL_ID"));
            map.put("collStatus", rs.getString("COLLATERAL_STATUS"));
            map.put("customerCif", rs.getString("CUSTOMER_CIF"));
            map.put("customerName", rs.getString("CUSTOMER_NAME"));
            map.put("amountValuation", rs.getString("AMOUNT_VALUATION"));
            map.put("envId", rs.getString("ENV_ID"));

            return map;
        });
    }

    public List<Map<String, Object>> listPageReconciliation(int page, int size, String search, String status,
            String reconcileDate) {

        int safePage = Math.max(1, page);
        int safeSize = size <= 0 ? 10 : size;
        int offset = (safePage - 1) * safeSize;
        String safeStatus = (status == null || status.isBlank()) ? null : status.replaceAll("[^0-9,]", "");
        if (safeStatus != null && safeStatus.isBlank()) {
            safeStatus = null;
        }
        String sql = "WITH\r\n" + //
                "  MATCH_LIST AS\r\n" + //
                "    (SELECT A.RECONCILE_ID, A.RECONCILE_DATE,\r\n" + //
                "            A.STATUS_MATCH, A.CIF_MATCH AS CUSTOMER_CIF,\r\n" + //
                "            CASE\r\n" + //
                "              WHEN A.CIM_NAME_CUSTOMER IS NOT NULL THEN\r\n" + //
                "                A.CIM_NAME_CUSTOMER\r\n" + //
                "              ELSE\r\n" + //
                "                A.T24_NAME_CUSTOMER\r\n" + //
                "            END AS CUSTOMER_NAME,\r\n" + //
                "            A.EXPOSURE_VALUE_MATCH, A.CIM_EXPOSURE_VALUE, A.T24_EXPOSURE_VALUE,\r\n" + //
                "            A.COLLATERAL_ID_MATCH AS COLLATERAL_ID\r\n" + //
                "     FROM CIM_RECONCILIATION A\r\n" + //
                "     WHERE A.STATUS_MATCH = 0\r\n" + //
                "    ),\r\n" + //
                "  MISS_MATCH_LIST AS\r\n" + //
                "    (\r\n" + //
                "     SELECT B.RECONCILE_ID, B.RECONCILE_DATE,\r\n" + //
                "            B.STATUS_MATCH,\r\n" + //
                "            CASE\r\n" + //
                "              WHEN B.CIM_CIF_NUMBER IS NOT NULL THEN B.CIM_CIF_NUMBER\r\n" + //
                "              ELSE B.T24_CIF_NUMBER\r\n" + //
                "            END AS CUSTOMER_CIF,\r\n" + //
                "            CASE\r\n" + //
                "              WHEN B.CIM_NAME_CUSTOMER IS NOT NULL THEN\r\n" + //
                "                B.CIM_NAME_CUSTOMER\r\n" + //
                "              ELSE\r\n" + //
                "                B.T24_NAME_CUSTOMER\r\n" + //
                "            END AS CUSTOMER_NAME,\r\n" + //
                "            B.EXPOSURE_VALUE_MATCH, B.CIM_EXPOSURE_VALUE, B.T24_EXPOSURE_VALUE,\r\n" + //
                "            CASE\r\n" + //
                "              WHEN B.CIM_COLLATERAL_ID IS NOT NULL THEN B.CIM_COLLATERAL_ID\r\n" + //
                "              ELSE B.T24_COLLATERAL_ID\r\n" + //
                "            END AS COLLATERAL_ID\r\n" + //
                "     FROM CIM_RECONCILIATION B\r\n" + //
                "     WHERE B.STATUS_MATCH = 1\r\n" + //
                "    ),\r\n" + //
                "  MISSING_CIM AS\r\n" + //
                "    (SELECT C.RECONCILE_ID, C.RECONCILE_DATE,\r\n" + //
                "            C.STATUS_MATCH, C.T24_CIF_NUMBER AS CUSTOMER_CIF,\r\n" + //
                "            C.T24_NAME_CUSTOMER AS CUSTOMER_NAME, \r\n" + //
                "            C.EXPOSURE_VALUE_MATCH, C.CIM_EXPOSURE_VALUE, C.T24_EXPOSURE_VALUE,\r\n" + //
                "            C.T24_COLLATERAL_ID AS COLLATERAL_ID\r\n" + //
                "     FROM CIM_RECONCILIATION C\r\n" + //
                "     WHERE C.STATUS_MATCH = 2\r\n" + //
                "    ),\r\n" + //
                "  MISSING_T24 AS\r\n" + //
                "    (SELECT D.RECONCILE_ID, D.RECONCILE_DATE,\r\n" + //
                "            D.STATUS_MATCH, D.CIM_CIF_NUMBER AS CUSTOMER_CIF,\r\n" + //
                "            D.CIM_NAME_CUSTOMER AS CUSTOMER_NAME, \r\n" + //
                "            D.EXPOSURE_VALUE_MATCH, D.CIM_EXPOSURE_VALUE, D.T24_EXPOSURE_VALUE,\r\n" + //
                "            D.CIM_COLLATERAL_ID AS COLLATERAL_ID\r\n" + //
                "     FROM CIM_RECONCILIATION D\r\n" + //
                "     WHERE D.STATUS_MATCH = 3\r\n" + //
                "    )\r\n" + //
                "SELECT Z.*\r\n" + //
                "FROM (\r\n" + //
                "      SELECT X.CUSTOMER_CIF, MAX(X.CUSTOMER_NAME) AS CUSTOMER_NAME, \r\n" + //
                "             TO_CHAR(MAX(X.RECONCILE_DATE), 'YYYY-MM-DD') AS RECONCILE_DATE, \r\n" + //
                "             COUNT(X.COLLATERAL_ID) AS TOTAL_VALUE,  \r\n" + //
                "             SUM(CASE WHEN X.STATUS_MATCH = 0 THEN 1 ELSE 0 END) AS MATCH_COUNT, \r\n" + //
                "             SUM(CASE WHEN X.STATUS_MATCH = 1 THEN 1 ELSE 0 END) AS MISSING_COUNT,   \r\n" + //
                "             SUM(CASE WHEN X.STATUS_MATCH = 2  THEN 1 ELSE 0 END) AS MISSING_CIM_COUNT,   \r\n" + //
                "             SUM(CASE WHEN X.STATUS_MATCH = 3  THEN 1 ELSE 0 END) AS MISSING_T24_COUNT, \r\n" + //
                "             SUM(X.EXPOSURE_VALUE_MATCH) AS EXPOSURE_VALUE_MATCH, \r\n" + //
                "             SUM(X.CIM_EXPOSURE_VALUE) AS CIM_EXPOSURE_VALUE, \r\n" + //
                "             SUM(X.T24_EXPOSURE_VALUE) AS T24_EXPOSURE_VALUE\r\n" + //
                "      FROM (\r\n" + //
                "            SELECT * FROM MATCH_LIST\r\n" + //
                "            UNION ALL\r\n" + //
                "            SELECT * FROM MISS_MATCH_LIST\r\n" + //
                "            UNION ALL\r\n" + //
                "            SELECT * FROM MISSING_CIM\r\n" + //
                "            UNION ALL\r\n" + //
                "            SELECT * FROM MISSING_T24\r\n" + //
                "      )X\r\n" + //
                "      WHERE 1 = 1\r\n" + //
                "            AND ((TRIM(?) IS NULL AND TRUNC(X.RECONCILE_DATE) = TRUNC(SYSDATE)) OR (TO_CHAR(X.RECONCILE_DATE, 'YYYY-MM-DD') = ?))\r\n"
                + //
                "            AND ((TRIM(?) IS NULL) OR (X.CUSTOMER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                                    OR (LOWER(X.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%')) \r\n" + //
                "            AND ((TRIM(?) IS NULL) OR (INSTR(',' || ? || ',', ',' || TO_CHAR(X.STATUS_MATCH) || ',') > 0))\r\n" + //
                "            \r\n" + //
                "      GROUP BY X.CUSTOMER_CIF\r\n" + //
                ")Z\r\n" + //
                "ORDER BY Z.RECONCILE_DATE DESC\r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> map = new HashMap<>();

            map.put("customerCif", rs.getString("CUSTOMER_CIF"));
            map.put("customerName", rs.getString("CUSTOMER_NAME"));
            map.put("reconcileDate", rs.getString("RECONCILE_DATE"));
            map.put("totalValue", rs.getString("TOTAL_VALUE"));
            map.put("matchCount", rs.getString("MATCH_COUNT"));
            map.put("missingCount", rs.getString("MISSING_COUNT"));
            map.put("missingCimCount", rs.getString("MISSING_CIM_COUNT"));
            map.put("missingT24Count", rs.getString("MISSING_T24_COUNT"));
            map.put("exposureValueMatch", rs.getString("EXPOSURE_VALUE_MATCH"));
            map.put("cimExposureValue", rs.getString("CIM_EXPOSURE_VALUE"));
            map.put("t24ExposureValue", rs.getString("T24_EXPOSURE_VALUE"));

            return map;
        }, reconcileDate, reconcileDate, search, search, search, safeStatus, safeStatus, offset, size);
    }

    public int countReconciliation(String search, String status, String reconcileDate) {
        String safeStatus = (status == null || status.isBlank()) ? null : status.replaceAll("[^0-9,]", "");
        if (safeStatus != null && safeStatus.isBlank()) {
            safeStatus = null;
        }
        String sql = "WITH\r\n" + //
                "  MATCH_LIST AS\r\n" + //
                "    (SELECT A.RECONCILE_ID, A.RECONCILE_DATE,\r\n" + //
                "            A.STATUS_MATCH, A.CIF_MATCH AS CUSTOMER_CIF,\r\n" + //
                "            CASE\r\n" + //
                "              WHEN A.CIM_NAME_CUSTOMER IS NOT NULL THEN\r\n" + //
                "                A.CIM_NAME_CUSTOMER\r\n" + //
                "              ELSE\r\n" + //
                "                A.T24_NAME_CUSTOMER\r\n" + //
                "            END AS CUSTOMER_NAME,\r\n" + //
                "            A.EXPOSURE_VALUE_MATCH, A.CIM_EXPOSURE_VALUE, A.T24_EXPOSURE_VALUE,\r\n" + //
                "            A.COLLATERAL_ID_MATCH AS COLLATERAL_ID\r\n" + //
                "     FROM CIM_RECONCILIATION A\r\n" + //
                "     WHERE A.STATUS_MATCH = 0\r\n" + //
                "    ),\r\n" + //
                "  MISS_MATCH_LIST AS\r\n" + //
                "    (\r\n" + //
                "     SELECT B.RECONCILE_ID, B.RECONCILE_DATE,\r\n" + //
                "            B.STATUS_MATCH,\r\n" + //
                "            CASE\r\n" + //
                "              WHEN B.CIM_CIF_NUMBER IS NOT NULL THEN B.CIM_CIF_NUMBER\r\n" + //
                "              ELSE B.T24_CIF_NUMBER\r\n" + //
                "            END AS CUSTOMER_CIF,\r\n" + //
                "            CASE\r\n" + //
                "              WHEN B.CIM_NAME_CUSTOMER IS NOT NULL THEN\r\n" + //
                "                B.CIM_NAME_CUSTOMER\r\n" + //
                "              ELSE\r\n" + //
                "                B.T24_NAME_CUSTOMER\r\n" + //
                "            END AS CUSTOMER_NAME,\r\n" + //
                "            B.EXPOSURE_VALUE_MATCH, B.CIM_EXPOSURE_VALUE, B.T24_EXPOSURE_VALUE,\r\n" + //
                "            CASE\r\n" + //
                "              WHEN B.CIM_COLLATERAL_ID IS NOT NULL THEN B.CIM_COLLATERAL_ID\r\n" + //
                "              ELSE B.T24_COLLATERAL_ID\r\n" + //
                "            END AS COLLATERAL_ID\r\n" + //
                "     FROM CIM_RECONCILIATION B\r\n" + //
                "     WHERE B.STATUS_MATCH = 1\r\n" + //
                "    ),\r\n" + //
                "  MISSING_CIM AS\r\n" + //
                "    (SELECT C.RECONCILE_ID, C.RECONCILE_DATE,\r\n" + //
                "            C.STATUS_MATCH, C.T24_CIF_NUMBER AS CUSTOMER_CIF,\r\n" + //
                "            C.T24_NAME_CUSTOMER AS CUSTOMER_NAME,\r\n" + //
                "            C.EXPOSURE_VALUE_MATCH, C.CIM_EXPOSURE_VALUE, C.T24_EXPOSURE_VALUE,\r\n" + //
                "            C.T24_COLLATERAL_ID AS COLLATERAL_ID\r\n" + //
                "     FROM CIM_RECONCILIATION C\r\n" + //
                "     WHERE C.STATUS_MATCH = 2\r\n" + //
                "    ),\r\n" + //
                "  MISSING_T24 AS\r\n" + //
                "    (SELECT D.RECONCILE_ID, D.RECONCILE_DATE,\r\n" + //
                "            D.STATUS_MATCH, D.CIM_CIF_NUMBER AS CUSTOMER_CIF,\r\n" + //
                "            D.CIM_NAME_CUSTOMER AS CUSTOMER_NAME,\r\n" + //
                "            D.EXPOSURE_VALUE_MATCH, D.CIM_EXPOSURE_VALUE, D.T24_EXPOSURE_VALUE,\r\n" + //
                "            D.CIM_COLLATERAL_ID AS COLLATERAL_ID\r\n" + //
                "     FROM CIM_RECONCILIATION D\r\n" + //
                "     WHERE D.STATUS_MATCH = 3\r\n" + //
                "    )\r\n" + //
                "SELECT COUNT(*) AS TOTAL_VALUE\r\n" + //
                "FROM (\r\n" + //
                "      SELECT X.CUSTOMER_CIF, MAX(X.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "             TO_CHAR(MAX(X.RECONCILE_DATE), 'YYYY-MM-DD') AS RECONCILE_DATE,\r\n" + //
                "             COUNT(X.COLLATERAL_ID) AS TOTAL_VALUE,\r\n" + //
                "             SUM(CASE WHEN X.STATUS_MATCH = 0 THEN 1 ELSE 0 END) AS MATCH_COUNT,\r\n" + //
                "             SUM(CASE WHEN X.STATUS_MATCH = 1 THEN 1 ELSE 0 END) AS MISSING_COUNT,\r\n" + //
                "             SUM(CASE WHEN X.STATUS_MATCH = 2  THEN 1 ELSE 0 END) AS MISSING_CIM_COUNT,\r\n" + //
                "             SUM(CASE WHEN X.STATUS_MATCH = 3  THEN 1 ELSE 0 END) AS MISSING_T24_COUNT,\r\n" + //
                "             SUM(X.EXPOSURE_VALUE_MATCH) AS EXPOSURE_VALUE_MATCH,\r\n" + //
                "             SUM(X.CIM_EXPOSURE_VALUE) AS CIM_EXPOSURE_VALUE,\r\n" + //
                "             SUM(X.T24_EXPOSURE_VALUE) AS T24_EXPOSURE_VALUE\r\n" + //
                "      FROM (\r\n" + //
                "            SELECT * FROM MATCH_LIST\r\n" + //
                "            UNION ALL\r\n" + //
                "            SELECT * FROM MISS_MATCH_LIST\r\n" + //
                "            UNION ALL\r\n" + //
                "            SELECT * FROM MISSING_CIM\r\n" + //
                "            UNION ALL\r\n" + //
                "            SELECT * FROM MISSING_T24\r\n" + //
                "      )X\r\n" + //
                "      WHERE 1 = 1\r\n" + //
                "            AND ((TRIM(?) IS NULL AND TRUNC(X.RECONCILE_DATE) = TRUNC(SYSDATE)) OR (TO_CHAR(X.RECONCILE_DATE, 'YYYY-MM-DD') = ?))\r\n"
                + //
                "            AND ((TRIM(?) IS NULL) OR (X.CUSTOMER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                                     OR (LOWER(X.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%'))\r\n" + //
                "            AND ((TRIM(?) IS NULL) OR (INSTR(',' || ? || ',', ',' || TO_CHAR(X.STATUS_MATCH) || ',') > 0))\r\n" + //
                "\r\n" + //
                "      GROUP BY X.CUSTOMER_CIF\r\n" + //
                ")Z ";

        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, reconcileDate, reconcileDate, search, search,
                    search, safeStatus, safeStatus);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Error executing countReconciliation: {}", e.getMessage(), e);
            return 0;
        }
    }

    public List<Map<String, Object>> reconcileDashboard(String search, String status, String reconcileDate) {
        String safeStatus = (status == null || status.isBlank()) ? null : status.replaceAll("[^0-9,]", "");
        if (safeStatus != null && safeStatus.isBlank()) {
            safeStatus = null;
        }
        String sql = "WITH\r\n" + //
                "  MATCH_LIST AS\r\n" + //
                "    (SELECT A.RECONCILE_ID, A.RECONCILE_DATE,\r\n" + //
                "            A.STATUS_MATCH, A.CIF_MATCH AS CUSTOMER_CIF,\r\n" + //
                "            CASE\r\n" + //
                "              WHEN A.CIM_NAME_CUSTOMER IS NOT NULL THEN\r\n" + //
                "                A.CIM_NAME_CUSTOMER\r\n" + //
                "              ELSE\r\n" + //
                "                A.T24_NAME_CUSTOMER\r\n" + //
                "            END AS CUSTOMER_NAME,\r\n" + //
                "            A.EXPOSURE_VALUE_MATCH, A.CIM_EXPOSURE_VALUE, A.T24_EXPOSURE_VALUE,\r\n" + //
                "            A.COLLATERAL_ID_MATCH AS COLLATERAL_ID\r\n" + //
                "     FROM CIM_RECONCILIATION A\r\n" + //
                "     WHERE A.STATUS_MATCH = 0\r\n" + //
                "    ),\r\n" + //
                "  MISS_MATCH_LIST AS\r\n" + //
                "    (\r\n" + //
                "     SELECT B.RECONCILE_ID, B.RECONCILE_DATE,\r\n" + //
                "            B.STATUS_MATCH,\r\n" + //
                "            CASE\r\n" + //
                "              WHEN B.CIM_CIF_NUMBER IS NOT NULL THEN B.CIM_CIF_NUMBER\r\n" + //
                "              ELSE B.T24_CIF_NUMBER\r\n" + //
                "            END AS CUSTOMER_CIF,\r\n" + //
                "            CASE\r\n" + //
                "              WHEN B.CIM_NAME_CUSTOMER IS NOT NULL THEN\r\n" + //
                "                B.CIM_NAME_CUSTOMER\r\n" + //
                "              ELSE\r\n" + //
                "                B.T24_NAME_CUSTOMER\r\n" + //
                "            END AS CUSTOMER_NAME,\r\n" + //
                "            B.EXPOSURE_VALUE_MATCH, B.CIM_EXPOSURE_VALUE, B.T24_EXPOSURE_VALUE,\r\n" + //
                "            CASE\r\n" + //
                "              WHEN B.CIM_COLLATERAL_ID IS NOT NULL THEN B.CIM_COLLATERAL_ID\r\n" + //
                "              ELSE B.T24_COLLATERAL_ID\r\n" + //
                "            END AS COLLATERAL_ID\r\n" + //
                "     FROM CIM_RECONCILIATION B\r\n" + //
                "     WHERE B.STATUS_MATCH = 1\r\n" + //
                "    ),\r\n" + //
                "  MISSING_CIM AS\r\n" + //
                "    (SELECT C.RECONCILE_ID, C.RECONCILE_DATE,\r\n" + //
                "            C.STATUS_MATCH, C.T24_CIF_NUMBER AS CUSTOMER_CIF,\r\n" + //
                "            C.T24_NAME_CUSTOMER AS CUSTOMER_NAME,\r\n" + //
                "            C.EXPOSURE_VALUE_MATCH, C.CIM_EXPOSURE_VALUE, C.T24_EXPOSURE_VALUE,\r\n" + //
                "            C.T24_COLLATERAL_ID AS COLLATERAL_ID\r\n" + //
                "     FROM CIM_RECONCILIATION C\r\n" + //
                "     WHERE C.STATUS_MATCH = 2\r\n" + //
                "    ),\r\n" + //
                "  MISSING_T24 AS\r\n" + //
                "    (SELECT D.RECONCILE_ID, D.RECONCILE_DATE,\r\n" + //
                "            D.STATUS_MATCH, D.CIM_CIF_NUMBER AS CUSTOMER_CIF,\r\n" + //
                "            D.CIM_NAME_CUSTOMER AS CUSTOMER_NAME,\r\n" + //
                "            D.EXPOSURE_VALUE_MATCH, D.CIM_EXPOSURE_VALUE, D.T24_EXPOSURE_VALUE,\r\n" + //
                "            D.CIM_COLLATERAL_ID AS COLLATERAL_ID\r\n" + //
                "     FROM CIM_RECONCILIATION D\r\n" + //
                "     WHERE D.STATUS_MATCH = 3\r\n" + //
                "    )\r\n" + //
                "SELECT COUNT(*) AS TOTAL_CIF, \r\n" + //
                "       NVL(SUM(Z.TOTAL_VALUE), 0) AS TOTAL_COLLATERAL, \r\n" + //
                "       NVL(SUM(Z.MATCH_COUNT), 0) AS MATCH_COUNT, \r\n" + //
                "       NVL(SUM(Z.MISSING_COUNT), 0) AS MISMATCH_COUNT, \r\n" + //
                "       NVL(SUM(Z.MISSING_CIM_COUNT + Z.MISSING_T24_COUNT), 0) AS MISSING_COUNT\r\n" + //
                "       \r\n" + //
                "FROM (\r\n" + //
                "      SELECT X.CUSTOMER_CIF, MAX(X.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n" + //
                "             TO_CHAR(MAX(X.RECONCILE_DATE), 'YYYY-MM-DD') AS RECONCILE_DATE,\r\n" + //
                "             COUNT(X.CUSTOMER_CIF) AS TOTAL_VALUE,\r\n" + //
                "             SUM(CASE WHEN X.STATUS_MATCH = 0 THEN 1 ELSE 0 END) AS MATCH_COUNT,\r\n" + //
                "             SUM(CASE WHEN X.STATUS_MATCH = 1 THEN 1 ELSE 0 END) AS MISSING_COUNT,\r\n" + //
                "             SUM(CASE WHEN X.STATUS_MATCH = 2  THEN 1 ELSE 0 END) AS MISSING_CIM_COUNT,\r\n" + //
                "             SUM(CASE WHEN X.STATUS_MATCH = 3  THEN 1 ELSE 0 END) AS MISSING_T24_COUNT,\r\n" + //
                "             SUM(X.EXPOSURE_VALUE_MATCH) AS EXPOSURE_VALUE_MATCH,\r\n" + //
                "             SUM(X.CIM_EXPOSURE_VALUE) AS CIM_EXPOSURE_VALUE,\r\n" + //
                "             SUM(X.T24_EXPOSURE_VALUE) AS T24_EXPOSURE_VALUE\r\n" + //
                "      FROM (\r\n" + //
                "            SELECT * FROM MATCH_LIST\r\n" + //
                "            UNION ALL\r\n" + //
                "            SELECT * FROM MISS_MATCH_LIST\r\n" + //
                "            UNION ALL\r\n" + //
                "            SELECT * FROM MISSING_CIM\r\n" + //
                "            UNION ALL\r\n" + //
                "            SELECT * FROM MISSING_T24\r\n" + //
                "      )X\r\n" + //
                "      WHERE 1 = 1\r\n" + //
                "            AND ((TRIM(?) IS NULL AND TRUNC(X.RECONCILE_DATE) = TRUNC(SYSDATE)) OR (TO_CHAR(X.RECONCILE_DATE, 'YYYY-MM-DD') = ?))\r\n"
                + //
                "            AND ((TRIM(?) IS NULL) OR (X.CUSTOMER_CIF LIKE '%' || ? || '%')\r\n" + //
                "                                     OR (LOWER(X.CUSTOMER_NAME) LIKE '%' || LOWER(?) || '%'))\r\n" + //
                "            AND ((TRIM(?) IS NULL) OR (INSTR(',' || ? || ',', ',' || TO_CHAR(X.STATUS_MATCH) || ',') > 0))\r\n" + //
                "      GROUP BY X.CUSTOMER_CIF\r\n" + //
                ")Z";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> map = new HashMap<>();

            double totalCollaterals = rs.getDouble("TOTAL_COLLATERAL");
            double allMatchedCount = rs.getDouble("MATCH_COUNT");
            String matchRate = "0";
            if (totalCollaterals > 0 && allMatchedCount > 0) {
                matchRate = String.format("%.2f", (allMatchedCount / totalCollaterals) * 100);
            } else {
                matchRate = "0";
            }

            map.put("totalCustomers", rs.getString("TOTAL_CIF"));
            map.put("totalCollaterals", rs.getString("TOTAL_COLLATERAL"));
            map.put("allMatchedCount", rs.getString("MATCH_COUNT"));
            map.put("mismatchCount", rs.getString("MISMATCH_COUNT"));
            map.put("missingCount", rs.getString("MISSING_COUNT"));
            map.put("matchRate", matchRate);

            Map<String, Object> fillCount = new HashMap<>();
            fillCount.put("all", rs.getString("TOTAL_COLLATERAL"));
            fillCount.put("allMatch", rs.getString("MATCH_COUNT"));
            fillCount.put("mismatch", rs.getString("MISMATCH_COUNT"));
            fillCount.put("missing", rs.getString("MISSING_COUNT"));

            map.put("filterCounts", fillCount);
            return map;
        }, reconcileDate, reconcileDate, search, search, search, safeStatus, safeStatus);
    }

    public List<Map<String, Object>> getReconcileDetailByCif(String customerCif, String reconcileDate) {
        String sql = "SELECT TO_CHAR(T.RECONCILE_DATE, 'YYYY-MM-DD') AS RECONCILE_DATE, \r\n" + //
                "       T.STATUS_MATCH, T.COLLATERAL_ID_MATCH, T.CIF_MATCH, T.EXPOSURE_VALUE_MATCH, \r\n" + //
                "       T.ENV_ID, (SELECT ENV_NO FROM CIM_ENVELOPE WHERE ENV_ID = T.ENV_ID) AS ENV_NO, \r\n" + //
                "       T.CIM_STATUS, T.T24_STATUS, \r\n" + //
                "       T.CIM_COLLATERAL_ID, T.T24_COLLATERAL_ID, \r\n" + //
                "       T.CIM_CIF_NUMBER, T.T24_CIF_NUMBER, \r\n" + //
                "       T.CIM_NAME_CUSTOMER, T.T24_NAME_CUSTOMER,  \r\n" + //
                "       T.CIM_EXPOSURE_VALUE, T.T24_EXPOSURE_VALUE\r\n" + //
                "FROM CIM_RECONCILIATION T \r\n" + //
                "WHERE (T.CIF_MATCH = ? OR T.CIM_CIF_NUMBER = ? OR T.T24_CIF_NUMBER = ?) \r\n" + //
                "      AND ((TRIM(?) IS NULL AND TRUNC(T.RECONCILE_DATE) = TRUNC(SYSDATE) ) OR (TO_CHAR(T.RECONCILE_DATE, 'YYYY-MM-DD') = ?))";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> map = new HashMap<>();

            map.put("reconcileDate", rs.getString("RECONCILE_DATE"));
            map.put("statusMatch", rs.getString("STATUS_MATCH"));
            map.put("collateralIdMatch", rs.getString("COLLATERAL_ID_MATCH"));
            map.put("cifMatch", rs.getString("CIF_MATCH"));
            map.put("exposureValueMatch", rs.getString("EXPOSURE_VALUE_MATCH"));
            map.put("envId", rs.getString("ENV_ID"));
            map.put("envNo", rs.getString("ENV_NO"));

            Map<String, Object> cim = new HashMap<>();
            cim.put("status", rs.getString("CIM_STATUS"));
            cim.put("collateralId", rs.getString("CIM_COLLATERAL_ID"));
            cim.put("cifNumber", rs.getString("CIM_CIF_NUMBER"));
            cim.put("nameCustomer", rs.getString("CIM_NAME_CUSTOMER"));
            cim.put("exposureValue", rs.getString("CIM_EXPOSURE_VALUE"));

            Map<String, Object> t24 = new HashMap<>();
            t24.put("status", rs.getString("T24_STATUS"));
            t24.put("collateralId", rs.getString("T24_COLLATERAL_ID"));
            t24.put("cifNumber", rs.getString("T24_CIF_NUMBER"));
            t24.put("nameCustomer", rs.getString("T24_NAME_CUSTOMER"));
            t24.put("exposureValue", rs.getString("T24_EXPOSURE_VALUE"));

            map.put("cim", cim);
            map.put("t24", t24);

            return map;
        }, customerCif, customerCif, customerCif, reconcileDate, reconcileDate);
    }

    public List<Map<String, Object>> borrowAlertPage(int page, int size, String userId, String branch, String unitCode,
            String roleName) {
        int safePage = Math.max(1, page);
        int safeSize = size <= 0 ? 10 : size;
        int offset = (safePage - 1) * safeSize;
        String sql = "SELECT Z.*, \r\n" + //
                "       CASE\r\n" + //
                "         WHEN Z.REMAIN_DAY < 0 THEN 'Overdue ' || ABS(Z.REMAIN_DAY)\r\n" + //
                "         WHEN Z.REMAIN_DAY = 0 THEN 'Expire Today'\r\n" + //
                "         ELSE 'Comming soon in ' || Z.REMAIN_DAY\r\n" + //
                "       END AS STATUS\r\n" + //
                "FROM (\r\n" + //
                "  WITH BORROW_LIST AS\r\n" + //
                "         (SELECT C.BORROW_ID,\r\n" + //
                "                 MAX(D.USER_ID) KEEP (DENSE_RANK FIRST ORDER BY D.DATE_TIME) AS USER_ID\r\n" + //
                "          FROM CIM_BORROW C LEFT JOIN CIM_USER_LOG D ON C.BORROW_ID = D.TABLE_ID\r\n" + //
                "          WHERE D.TABLE_NAME = 'CIM_BORROW'\r\n" + //
                "          GROUP BY C.BORROW_ID), \r\n" + //
                "       ENV_LIST AS \r\n" + //
                "         (SELECT X.BORROW_ID, \r\n" + //
                "                 X.ENV_ID, \r\n" + //
                "                 MAX(Y.ENV_NO) AS ENV_NO, \r\n" + //
                "                 MAX(Y.CUSTOMER_CIF) AS CUSTOMER_CIF, \r\n" + //
                "                 MAX(Y.CUSTOMER_NAME) AS CUSTOMER_NAME\r\n" + //
                "          FROM CIM_BORROW_ITEM X LEFT JOIN CIM_ENVELOPE Y ON X.ENV_ID = Y.ENV_ID\r\n" + //
                "          GROUP BY X.BORROW_ID, X.ENV_ID)\r\n" + //
                "  SELECT A.BORROW_ID,\r\n" + //
                "         TO_CHAR(MAX(A.EX_RETURN_DATE), 'YYYY-MM-DD') AS DUE_DATE,\r\n" + //
                "         LISTAGG(B.ENV_NO, ', ') WITHIN GROUP (ORDER BY B.ENV_NO) AS ENV_NO,\r\n" + //
                "         LISTAGG(B.CUSTOMER_CIF, ', ') WITHIN GROUP (ORDER BY B.CUSTOMER_CIF) AS CUSTOMER_CIF,\r\n" + //
                "         LISTAGG(B.CUSTOMER_NAME, ', ') WITHIN GROUP (ORDER BY B.CUSTOMER_NAME) AS CUSTOMER_NAME,\r\n"
                + //
                "         (TRUNC(MAX(EX_RETURN_DATE)) -TRUNC(SYSDATE)) AS REMAIN_DAY\r\n" + //
                "  FROM CIM_BORROW A \r\n" + //
                "  JOIN ENV_LIST B ON A.BORROW_ID = B.BORROW_ID\r\n" + //
                "  JOIN BORROW_LIST F ON A.BORROW_ID = F.BORROW_ID\r\n" + //
                "  WHERE A.RETURNED = 0 AND A.STATUS = 10\r\n" + //
                "        AND (TRUNC(EX_RETURN_DATE) -TRUNC(SYSDATE)) <= 30\r\n" + //
                "        AND ((? = 'Admin') OR (? IN ('ICD_Inputter') AND F.USER_ID = ?)\r\n" + //
                "                            OR (? IN ('CMD_Inputter') AND A.UNIT_CODE = ?)\r\n" + //
                "                            OR (? IN ('CMD_Inputter', 'CMD_Authorizer', 'RMD_Inputter', 'RMD_Authorizer'))\r\n"
                + //
                "                            OR (? IN ('CSD_Inputter', 'CSD_Authorizer') AND A.BRANCH_ID = ?))\r\n" + //
                "  GROUP BY A.BORROW_ID\r\n" + //
                ")Z\r\n" + //
                "ORDER BY Z.REMAIN_DAY ASC\r\n" + //
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> map = new HashMap<>();

            map.put("borrowId", rs.getString("BORROW_ID"));
            map.put("dueDate", rs.getString("DUE_DATE"));
            map.put("envNo", rs.getString("ENV_NO"));
            map.put("customerCif", rs.getString("CUSTOMER_CIF"));
            map.put("customerName", rs.getString("CUSTOMER_NAME"));
            map.put("remainDay", rs.getString("REMAIN_DAY"));
            map.put("status", rs.getString("STATUS"));

            return map;
        }, roleName, roleName, userId, roleName, unitCode, roleName, roleName, branch, offset, size);
    }

    public int countBorrowAlert(String userId, String branch, String unitCode, String roleName) {
        String sql = "SELECT COUNT(*) AS TOTAL_VALUE \r\n" + //
                "FROM (\r\n" + //
                "  WITH BORROW_LIST AS \r\n" + //
                "       (SELECT C.BORROW_ID, \r\n" + //
                "               MAX(D.USER_ID) KEEP (DENSE_RANK FIRST ORDER BY D.DATE_TIME) AS USER_ID\r\n" + //
                "        FROM CIM_BORROW C LEFT JOIN CIM_USER_LOG D ON C.BORROW_ID = D.TABLE_ID\r\n" + //
                "        WHERE D.TABLE_NAME = 'CIM_BORROW'\r\n" + //
                "        GROUP BY C.BORROW_ID)\r\n" + //
                "  SELECT A.BORROW_ID,\r\n" + //
                "         TO_CHAR(MAX(A.EX_RETURN_DATE), 'YYYY-MM-DD') AS DUE_DATE,\r\n" + //
                "         LISTAGG(E.ENV_NO, ', ') WITHIN GROUP (ORDER BY E.ENV_NO) AS ENV_NO, \r\n" + //
                "         LISTAGG(E.CUSTOMER_CIF, ', ') WITHIN GROUP (ORDER BY E.CUSTOMER_CIF) AS CUSTOMER_CIF,\r\n" + //
                "         LISTAGG(E.CUSTOMER_NAME, ', ') WITHIN GROUP (ORDER BY E.CUSTOMER_NAME) AS CUSTOMER_NAME, \r\n"
                + //
                "         (TRUNC(MAX(EX_RETURN_DATE)) -TRUNC(SYSDATE)) AS REMAIN_DAY\r\n" + //
                "  FROM CIM_BORROW A\r\n" + //
                "  JOIN CIM_BORROW_ITEM B ON A.BORROW_ID = B.BORROW_ID\r\n" + //
                "  JOIN CIM_ENVELOPE E ON E.ENV_ID = B.ENV_ID\r\n" + //
                "  JOIN BORROW_LIST F ON A.BORROW_ID = F.BORROW_ID \r\n" + //
                "  WHERE A.RETURNED = 0 AND A.STATUS = 10 \r\n" + //
                "        AND (TRUNC(EX_RETURN_DATE) -TRUNC(SYSDATE)) <= 30\r\n" + //
                "        AND ((? = 'Admin') OR (? IN ('ICD_Inputter') AND F.USER_ID = ?)\r\n" + //
                "                            OR (? IN ('CMD_Inputter') AND A.UNIT_CODE = ?)\r\n" + //
                "                            OR (? IN ('CMD_Inputter', 'CMD_Authorizer', 'RMD_Inputter', 'RMD_Authorizer'))\r\n"
                + //
                "                            OR (? IN ('CSD_Inputter', 'CSD_Authorizer') AND A.BRANCH_ID = ?))\r\n" + //
                "  GROUP BY A.BORROW_ID \r\n" + //
                ")Z \r\n" + //
                "";

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, roleName, roleName, userId, roleName, unitCode, roleName,
                roleName, branch);
        return count != null ? count : 0;
    }

    public List<Map<String, Object>> getDashbaordLastAction(String branchId, String unitCode, String roleName) {
        String sql = "SELECT DECODE(A.TABLE_NAME, \r\n" + //
                "            'CIM_ENVELOPE', 'Register',\r\n" + //
                "            'CIM_MODIFICATION_REQUEST', 'Modify',\r\n" + //
                "            'CIM_BORROW', 'Borrow',\r\n" + //
                "            'CIM_RELEASE', 'Release',\r\n" + //
                "            'CIM_BOX', 'Box',\r\n" + //
                "            'CIM_CYCLE', 'Stock Cycle',\r\n" + //
                "            'CIM_CYCLE_ENVELOPE', 'Register', \r\n" + //
                "            'Unknown')\r\n" + //
                "       AS ENT_TYPE,\r\n" + //
                "       CASE\r\n" + //
                "          WHEN A.TABLE_NAME = 'CIM_CYCLE_ENVELOPE' THEN\r\n" + //
                "               (SELECT TO_CHAR(E.ENV_ID)\r\n" + //
                "                FROM CIM_CYCLE_ENVELOPE E\r\n" + //
                "                WHERE E.ID = A.TABLE_ID)\r\n" + //
                "          WHEN TRIM(A.TABLE_NAME) IS NOT NULL THEN\r\n" + //
                "               TO_CHAR(A.TABLE_ID)\r\n" + //
                "          ELSE 'Unknown'\r\n" + //
                "       END AS ENT_ID,\r\n" + //
                "       DECODE (A.TABLE_NAME,\r\n" + //
                "           'CIM_ENVELOPE', TO_CHAR((SELECT ENV_NO FROM CIM_ENVELOPE WHERE ENV_ID = A.TABLE_ID)),\r\n" + //
                "           'CIM_MODIFICATION_REQUEST', TO_CHAR((SELECT ENV_NO FROM CIM_MODIFICATION_REQUEST CMR, CIM_ENVELOPE CE\r\n"
                + //
                "                                                WHERE CMR.ENV_ID = CE.ENV_ID AND CMR.MODIFY_ID = A.TABLE_ID)),\r\n"
                + //
                "           'CIM_BORROW', TO_CHAR((SELECT LISTAGG(CE.ENV_NO, ', ') WITHIN GROUP (ORDER BY CE.ENV_NO)\r\n"
                + //
                "                                  FROM CIM_ENVELOPE CE WHERE CE.ENV_ID IN\r\n" + //
                "                                  (SELECT ENV_ID FROM CIM_BORROW_ITEM\r\n" + //
                "                                  WHERE BORROW_ID = A.TABLE_ID\r\n" + //
                "                                  GROUP BY ENV_ID))),\r\n" + //
                "           'CIM_RELEASE', TO_CHAR((SELECT LISTAGG(CE.ENV_NO, ', ') WITHIN GROUP (ORDER BY CE.ENV_NO)\r\n"
                + //
                "                                  FROM CIM_ENVELOPE CE WHERE CE.ENV_ID IN\r\n" + //
                "                                  (SELECT ENV_ID FROM CIM_RELEASE_ITEM\r\n" + //
                "                                   WHERE RELEASE_ID = A.TABLE_ID\r\n" + //
                "                                   GROUP BY ENV_ID))),\r\n" + //
                "           'CIM_BOX', TO_CHAR((SELECT BOX_NO FROM CIM_BOX WHERE BOX_ID = A.TABLE_ID)),\r\n" + //
                "           'CIM_CYCLE', TO_CHAR((SELECT CYCLE_NO FROM CIM_CYCLE WHERE CYCLE_ID = A.TABLE_ID)), \r\n" + //
                "           'CIM_CYCLE_ENVELOPE', TO_CHAR((SELECT ENV_NO FROM CIM_CYCLE_ENVELOPE WHERE ID = A.TABLE_ID)), \r\n"
                + //
                "           'Unknown'\r\n" + //
                "       ) AS ENT_NO,\r\n" + //
                "       DECODE (A.TABLE_NAME,\r\n" + //
                "           'CIM_ENVELOPE', TO_CHAR((SELECT CUSTOMER_NAME FROM CIM_ENVELOPE WHERE ENV_ID = A.TABLE_ID)),\r\n"
                + //
                "           'CIM_MODIFICATION_REQUEST', TO_CHAR((SELECT CE.CUSTOMER_NAME FROM CIM_MODIFICATION_REQUEST CMR, CIM_ENVELOPE CE\r\n"
                + //
                "                                                WHERE CMR.ENV_ID = CE.ENV_ID AND CMR.MODIFY_ID = A.TABLE_ID)),\r\n"
                + //
                "           'CIM_BORROW', TO_CHAR((SELECT LISTAGG(CE.CUSTOMER_NAME, ', ') WITHIN GROUP (ORDER BY CE.ENV_NO)\r\n"
                + //
                "                                  FROM CIM_ENVELOPE CE WHERE CE.ENV_ID IN\r\n" + //
                "                                  (SELECT ENV_ID FROM CIM_BORROW_ITEM\r\n" + //
                "                                  WHERE BORROW_ID = A.TABLE_ID\r\n" + //
                "                                  GROUP BY ENV_ID))),\r\n" + //
                "           'CIM_RELEASE', TO_CHAR((SELECT LISTAGG(CE.CUSTOMER_NAME, ', ') WITHIN GROUP (ORDER BY CE.ENV_NO)\r\n"
                + //
                "                                  FROM CIM_ENVELOPE CE WHERE CE.ENV_ID IN\r\n" + //
                "                                  (SELECT ENV_ID FROM CIM_RELEASE_ITEM\r\n" + //
                "                                   WHERE RELEASE_ID = A.TABLE_ID\r\n" + //
                "                                   GROUP BY ENV_ID))),\r\n" + //
                "           'CIM_BOX', '',\r\n" + //
                "           'CIM_CYCLE', '',\r\n" + //
                "           'CIM_CYCLE_ENVELOPE', TO_CHAR((SELECT CUSTOMER_NAME FROM CIM_CYCLE_ENVELOPE WHERE ID = A.TABLE_ID)), \r\n"
                + //
                "           'Unknown'\r\n" + //
                "       ) AS CUSTOMER_NAME,\r\n" + //
                "       A.ACTION_TYPE, A.STATUS,\r\n" + //
                "       A.USER_NAME, TO_CHAR(A.DATE_TIME, 'YYYY-MM-DD HH24:MI:SS') AS DATE_TIME\r\n" + //
                "FROM CIM_USER_LOG A\r\n" + //
                "WHERE ((? = 'Admin') OR (? IN ('ICD_Inputter', 'ICD_Authorizer') AND A.UNIT_CODE = ?)\r\n" + //
                "                      OR (? IN ('CMD_Inputter', 'CMD_Authorizer', 'RMD_Inputter', 'RMD_Authorizer'))\r\n"
                + //
                "                      OR (? IN ('CSD_Inputter', 'CSD_Authorizer') AND A.BRANCH_ID = ?))\r\n" + //
                "ORDER BY A.LOG_ID DESC\r\n" + //
                "FETCH FIRST 10 ROW ONLY ";

        return jdbcTemplate.query(sql, (row, col) -> {
            Map<String, Object> map = new HashMap<>();

            map.put("entType", row.getString("ENT_TYPE"));
            map.put("entId", row.getString("ENT_ID"));
            map.put("entNo", row.getString("ENT_NO"));
            map.put("customerName", row.getString("CUSTOMER_NAME"));
            map.put("actionType", row.getString("ACTION_TYPE"));
            map.put("status", row.getString("STATUS"));
            map.put("userName", row.getString("USER_NAME"));
            map.put("dateTime", row.getString("DATE_TIME"));

            return map;
        }, roleName, roleName, unitCode, roleName, roleName, branchId);
    }

    public Map<String, Object> getDashboardCount(String branchId, String unitCode, String userId, String roleName) {
        String sql = "WITH \r\n" + //
                "  ENVELOPE_LIST AS\r\n" + //
                "    (SELECT A.ENV_ID AS ENT_ID, MAX(A.STATUS) AS STATUS\r\n" + //
                "     FROM CIM_ENVELOPE A LEFT JOIN CIM_USER_LOG B ON A.ENV_ID = B.TABLE_ID\r\n" + //
                "     WHERE B.TABLE_NAME = 'CIM_ENVELOPE' \r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND B.USER_ID = ?)\r\n" + //
                "                               OR (? IN ('ICD_Authorizer') AND A.UNIT_ACRONYM = ?)\r\n" + //
                "                               OR (? IN ('CMD_Inputter', 'CMD_Authorizer'))\r\n" + //
                "                               OR (? IN ('CSD_Inputter', 'CSD_Authorizer') AND A.BRANCH_ID = ?))\r\n" + //
                "     GROUP BY A.ENV_ID), \r\n" + //
                "  BORROW_LIST AS \r\n" + //
                "    (SELECT C.BORROW_ID AS  ENT_ID, MAX(C.STATUS) AS STATUS\r\n" + //
                "     FROM CIM_BORROW C LEFT JOIN CIM_USER_LOG D ON C.BORROW_ID = D.TABLE_ID \r\n" + //
                "     WHERE  D.TABLE_NAME = 'CIM_BORROW'\r\n" + //
                "           AND ((? = 'Admin') OR (? = 'ICD_Inputter' AND D.USER_ID = ?)\r\n" + //
                "                               OR (? IN ('ICD_Authorizer') AND C.UNIT_CODE = ?)\r\n" + //
                "                               OR (? IN ('CMD_Inputter', 'CMD_Authorizer'))\r\n" + //
                "                               OR (? IN ('CSD_Inputter', 'CSD_Authorizer') AND C.BRANCH_ID = ?))\r\n" + //
                "     GROUP BY C.BORROW_ID), \r\n" + //
                "  BOXES_LIST AS \r\n" + //
                "    (SELECT E.BOX_ID AS ENT_ID, MAX(E.STATUS) AS STATUS\r\n" + //
                "     FROM CIM_BOX E LEFT JOIN CIM_USER_LOG F ON E.BOX_ID = F.TABLE_ID \r\n" + //
                "     WHERE F.TABLE_NAME = 'CIM_BOX' \r\n" + //
                "           AND ((? = 'Admin') OR (? IN ('CSD_Inputter', 'CSD_Authorizer') AND E.BRANCH_ID = ?))\r\n" + //
                "     GROUP BY E.BOX_ID)\r\n" + //
                "SELECT Z.* FROM( \r\n" + //
                "  SELECT \r\n" + //
                "       (SELECT COUNT(*) FROM ENVELOPE_LIST WHERE STATUS IN (10, 12, 13)) AS ENVELOPE_TOTAL, \r\n" + //
                "       (SELECT COUNT(*) FROM ENVELOPE_LIST WHERE STATUS IN (10)) AS ENVELOPE_IN_VAULT, \r\n" + //
                "       (SELECT COUNT(*) FROM ENVELOPE_LIST WHERE STATUS IN (12)) AS ENVELOPE_ON_BORROW, \r\n" + //
                "       (SELECT COUNT(*) FROM ENVELOPE_LIST WHERE STATUS IN (13)) AS ENVELOPE_CHECKOUT, \r\n" + //
                "       (SELECT COUNT(*) FROM BOXES_LIST) AS BOX_TOTAL, \r\n" + //
                "       (SELECT COUNT(*) FROM BOXES_LIST WHERE STATUS IN (1)) AS BOX_ACTIVE, \r\n" + //
                "       (SELECT COUNT(*) FROM BOXES_LIST WHERE STATUS IN (2)) AS BOX_FULL\r\n" + //
                "  FROM DUAL\r\n" + //
                ")Z\r\n" + //
                "";

        Map<String, Object> map = new HashMap<>();
        jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    map.put("totalEnvelopes", rs.getString("ENVELOPE_TOTAL"));
                    map.put("inVault", rs.getString("ENVELOPE_IN_VAULT"));
                    map.put("onBorrow", rs.getString("ENVELOPE_ON_BORROW"));
                    map.put("checkedOut", rs.getString("ENVELOPE_CHECKOUT"));
                    map.put("totalBoxes", rs.getString("BOX_TOTAL"));
                    map.put("activeBoxes", rs.getString("BOX_ACTIVE"));
                    map.put("sealedBoxes", rs.getString("BOX_FULL"));

                    return null;
                },
                roleName, roleName, userId, roleName, unitCode, roleName, roleName, branchId,
                roleName, roleName, userId, roleName, unitCode, roleName, roleName, branchId,
                roleName, roleName, branchId);

        return map;
    }
}
