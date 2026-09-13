package com.main.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class T24 {

    private final JdbcTemplate jdbcTemplate;

    public T24(@Qualifier("collateralJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public List<Map<String, String>> getCifInfo(String cif) {
        String sql = "SELECT B.COLLATERAL_ID, C.SHORT_NAME AS CUSTOMER_NAME, \r\n" + //
                "       A.COLL_STATUS, B.EXECUTION_VALUE, \r\n" + //
                "       B.ADDRESS, B.DESCRIPTION, \r\n" + //
                "       TO_CHAR(TO_DATE(B.VALUE_DATE, 'YYYYMMDD'), 'YYYY-MM-DD') AS ISSUED_DATE\r\n" + //
                "FROM CBC_COLLATERAL_REF A, CBC_COLLATERAL B, CBC_CUSTOMER C\r\n" + //
                "WHERE A.RECID = B.COLLATERAL_ID \r\n" + //
                "      AND SUBSTR(A.RECID, 1, INSTR(A.RECID, '.') - 1) = C.CUSTOMER_CODE\r\n" + //
                "      AND A.COLL_STATUS = '05'\r\n" + //
                "      AND A.RECID LIKE '%' || ? || '%'";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, String> map = new HashMap<>();

            map.put("collateralNo", rs.getString("COLLATERAL_ID"));
            map.put("customerName", rs.getString("CUSTOMER_NAME"));
            map.put("collStatus", rs.getString("COLL_STATUS"));
            map.put("executionValue", rs.getString("EXECUTION_VALUE"));
            map.put("description", rs.getString("DESCRIPTION"));
            map.put("address", rs.getString("ADDRESS"));
            map.put("issuedDate", rs.getString("ISSUED_DATE"));

            return map;
        }, cif);
    }

    public List<Map<String, Object>> getCollateralListFromT24() {
        String sql = "SELECT B.COLLATERAL_ID, C.CUSTOMER_CODE, C.SHORT_NAME, \r\n" + //
                "       A.COLL_STATUS, B.EXECUTION_VALUE,\r\n" + //
                "       TO_CHAR(TO_DATE(B.VALUE_DATE, 'YYYYMMDD'), 'YYYY-MM-DD') AS ISSUED_DATE, \r\n" + //
                "       B.ADDRESS, B.DESCRIPTION\r\n" + //
                "FROM CBC_COLLATERAL_REF A, CBC_COLLATERAL B, CBC_CUSTOMER C \r\n" + //
                "WHERE A.RECID = B.COLLATERAL_ID \r\n" + //
                "      AND SUBSTR(A.RECID, 1, INSTR(A.RECID, '.') - 1) = C.CUSTOMER_CODE ";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> map = new HashMap<>();

            map.put("collateralId", rs.getString("COLLATERAL_ID"));
            map.put("collStatus", rs.getString("COLL_STATUS"));
            map.put("customerCif", rs.getString("CUSTOMER_CODE"));
            map.put("customerName", rs.getString("SHORT_NAME"));
            map.put("amountValuation", rs.getString("EXECUTION_VALUE"));

            return map;
        });
    }

}