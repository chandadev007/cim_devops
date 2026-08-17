package com.main.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.main.model.Envelope;
import com.main.model.Pagination;
import com.main.model.TemplateResponse;
import com.main.model.TemplateResponseWithPagination;
import com.main.service.EnvelopeService;
import com.main.utils.Utilities;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class EnvelopeController {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Utilities utilities;
    private final EnvelopeService envelopeService;

    public EnvelopeController(Utilities utilities, EnvelopeService envelopeService) {
        this.utilities = utilities;
        this.envelopeService = envelopeService;
    }

    // cim_101 : ENVELOPE_CREATE
    public ResponseEntity<?> cim_101(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {

            String customerCif = data.path("customerCif").asText();
            String customerName = data.path("customerName").asText();
            String receiveDate = data.path("receiveDate").asText();
            String registerDate = data.path("registerDate").asText();
            String address = data.path("address").asText();

            // init envelope to db
            String procedureCreate = envelopeService.evelopeCreate(branchId, unitCode, customerCif, customerName,
                    receiveDate,
                    registerDate, address);

            JsonNode procedureCreateNode = objectMapper.readTree(procedureCreate);
            String outEnvId = procedureCreateNode.path("out_env_id").asText();
            String pResult = procedureCreateNode.path("p_result").asText();

            if ((pResult == null || !"success".equalsIgnoreCase(pResult)) || (outEnvId == null || outEnvId.isEmpty())) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "The process failed to execute: " + pResult));
            }
            // create user log
            envelopeService.envelopUserLog(outEnvId, userId, userName, "CREATE", "");

            // init mortgate to db
            JsonNode mortgageListNode = data.path("mortgages");
            if (mortgageListNode != null) {
                for (JsonNode mortgate : mortgageListNode) {
                    String mortgageType = mortgate.path("mortgageType").asText();
                    String mortgageRef = mortgate.path("mortgageRef").asText();
                    String qty = mortgate.path("qty").asText();
                    String original = mortgate.path("original").asText();
                    String trueCopy = mortgate.path("trueCopy").asText();
                    String copySign = mortgate.path("copySign").asText();
                    String copy = mortgate.path("copy").asText();

                    envelopeService.mortgageCreate(outEnvId, mortgageType, mortgageRef, qty, original,
                            trueCopy, copySign,
                            copy);
                }
            }

            // init collateral to db
            JsonNode collateralListNode = data.path("collaterals");
            if (collateralListNode != null) {
                for (JsonNode collateral : collateralListNode) {
                    String collateralNo = collateral.path("collateralNo").asText();
                    String collateralType = collateral.path("collateralType").asText();
                    String original = collateral.path("original").asText();
                    String qty = collateral.path("qty").asText();
                    String amountValuation = collateral.path("amountValuation").asText();
                    String issuedDate = collateral.path("issuedDate").asText();

                    envelopeService.collateralCreate(outEnvId, collateralNo, collateralType, original,
                            qty, amountValuation, issuedDate);
                }
            }

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_102 : ENVELOPE_EDIT
    public ResponseEntity<?> cim_102(JsonNode data, String branchId, String unitCode, String userId, String userName) {
        try {

            String envId = data.path("id").asText();
            String customerCif = data.path("customerCif").asText();
            String customerName = data.path("customerName").asText();
            String receiveDate = data.path("receiveDate").asText();
            String registerDate = data.path("registerDate").asText();
            String address = data.path("address").asText();

            // edit envelope
            String procedureEdit = envelopeService.envelopeEdit(envId, branchId, unitCode, customerCif, customerName,
                    receiveDate, registerDate, address);

            JsonNode procedureEditNode = objectMapper.readTree(procedureEdit);
            String pResult = procedureEditNode.path("p_result").asText();

            if (pResult == null || !"success".equalsIgnoreCase(pResult)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "The process failed to execute: " + pResult));
            }
            // create user log
            envelopeService.envelopUserLog(envId, userId, userName, "EDIT/UPDATE", "");

            // update mortgage to db
            JsonNode mortgageListNode = data.path("mortgages");
            if (mortgageListNode != null) {
                for (JsonNode mortgate : mortgageListNode) {
                    String mortgageId = mortgate.path("mortgageId").asText();
                    String mortgageType = mortgate.path("mortgageType").asText();
                    String mortgageRef = mortgate.path("mortgageRef").asText();
                    String qty = mortgate.path("qty").asText();
                    String original = mortgate.path("original").asText();
                    String trueCopy = mortgate.path("trueCopy").asText();
                    String copySign = mortgate.path("copySign").asText();
                    String copy = mortgate.path("copy").asText();
                    String status = mortgate.path("status").asText();

                    envelopeService.mortgageEdit(envId, mortgageId, mortgageType, mortgageRef, qty, original,
                            trueCopy, copySign, copy, status);
                }
            }

            // update collateral to db
            JsonNode collateralListNode = data.path("collaterals");
            if (collateralListNode != null) {
                for (JsonNode collateral : collateralListNode) {
                    String collateralId = collateral.path("collateralId").asText();
                    String collateralNo = collateral.path("collateralNo").asText();
                    String collateralType = collateral.path("collateralType").asText();
                    String original = collateral.path("original").asText();
                    String qty = collateral.path("qty").asText();
                    String amountValuation = collateral.path("amountValuation").asText();
                    String issuedDate = collateral.path("issuedDate").asText();
                    String status = collateral.path("status").asText();

                    envelopeService.collateralEdit(envId, collateralId, collateralNo, collateralType, original,
                            qty, amountValuation, issuedDate, status);
                }
            }

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_103 : ENVELOPE_DETAIL
    public ResponseEntity<?> cim_103(JsonNode data) {
        try {
            String envId = data.path("id").asText();
            if (envId == null || envId.isEmpty()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "Envelope ID is required"));
            }
            // Get envelope detail
            Envelope envelope = envelopeService.getEnvelopeById(envId);
            envelope.setMortgages(envelopeService.getMortgagesByEnvId(envId));
            envelope.setCollaterals(envelopeService.getCollateralsByEnvId(envId));
            envelope.setUserHistories(envelopeService.getUserHistoriesByEnvId(envId));

            TemplateResponse<Envelope> response = new TemplateResponse<>();
            response.setError("0");
            response.setErrorDetail("Process executed successfully");
            response.setData(envelope);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_104 : ENVELOPE_LIST
    public ResponseEntity<?> cim_104(JsonNode data, String branchId, String unitCode, String userId, String roleName) {
        try {
            int page = data.path("pageIndex").asInt(1);
            int size = data.path("pageSize").asInt(10);
            String search = data.path("search").asText();
            String status = data.path("status").asText();

            List<Envelope> envelopes = envelopeService.getEnvelopPageList(page, size, search, roleName, status,
                    branchId, unitCode, userId);
            int count = envelopeService.countEnvelopPageList(search, roleName, status,
                    branchId, unitCode, userId);

            Pagination pagination = new Pagination();
            int totalPages = count / size;
            if (count % size > 0) {
                totalPages++;
            }
            pagination.setTotalPages(totalPages);
            pagination.setPageIndex(page);
            pagination.setPageSize(size);
            pagination.setFirstPage(1);
            pagination.setLastPage(totalPages);
            pagination.setTotalElements(count);

            TemplateResponseWithPagination<List<Envelope>> response = new TemplateResponseWithPagination<>();
            response.setError("0");
            response.setErrorDetail("Process executed successfully");
            response.setData(envelopes);
            response.setPageable(pagination);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_105 : Envelope approve by ICD_Authorizer
    public ResponseEntity<?> cim_105(JsonNode data, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (envId == null || envId.isEmpty()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "Envelope ID is required"));
            }
            String procedureResult = envelopeService.envelopeApprove(envId, "1.1", "");

            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("result").asText();
            if (pResult == null && !"success".equalsIgnoreCase(pResult)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "The process failed to execute: " + pResult));
            }
            // create user log
            envelopeService.envelopUserLog(envId, userId, userName, "CHECK/APPROVE", comment);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_106 : Envelope reject by ICD_Authorizer
    public ResponseEntity<?> cim_106(JsonNode data, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (envId == null || envId.isEmpty()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "Envelope ID is required"));
            }
            String procedureResult = envelopeService.envelopeReject(envId, "1.1");

            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("result").asText();
            if (pResult == null && !"success".equalsIgnoreCase(pResult)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail", "The process failed to execute: " + pResult));
            }
            // create user log
            envelopeService.envelopUserLog(envId, userId, userName, "REJECT", comment);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_107 : Envelope approve by CMD_Inputter
    public ResponseEntity<?> cim_107(JsonNode data, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (envId == null || envId.isEmpty()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "Envelope ID is required"));
            }
            String procedureResult = envelopeService.envelopeApprove(envId, "2.1", "");

            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("result").asText();
            if (pResult == null && !"success".equalsIgnoreCase(pResult)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "The process failed to execute: " + pResult));
            }
            // create user log
            envelopeService.envelopUserLog(envId, userId, userName, "CHECK/APPROVE", comment);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_108 : Envelope reject by CMD_Inputter
    public ResponseEntity<?> cim_108(JsonNode data, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (envId == null || envId.isEmpty()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "Envelope ID is required"));
            }
            String procedureResult = envelopeService.envelopeReject(envId, "2.1");

            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("result").asText();
            if (pResult == null && !"success".equalsIgnoreCase(pResult)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "The process failed to execute: " + pResult));
            }
            // create user log
            envelopeService.envelopUserLog(envId, userId, userName, "REJECT", comment);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_109 : Envelope approve CMD_Authorizer
    public ResponseEntity<?> cim_109(JsonNode data, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (envId == null || envId.isEmpty()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "Envelope ID is required"));
            }
            String procedureResult = envelopeService.envelopeApprove(envId, "3.1", "");

            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("result").asText();
            if (pResult == null && !"success".equalsIgnoreCase(pResult)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "The process failed to execute: " + pResult));
            }
            // create user log
            envelopeService.envelopUserLog(envId, userId, userName, "CHECK/APPROVE", comment);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_110 : Envelope reject CMD_Authorizer
    public ResponseEntity<?> cim_110(JsonNode data, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (envId == null || envId.isEmpty()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "Envelope ID is required"));
            }
            String procedureResult = envelopeService.envelopeReject(envId, "3.1");

            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("result").asText();
            if (pResult == null && !"success".equalsIgnoreCase(pResult)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "The process failed to execute: " + pResult));
            }
            // create user log
            envelopeService.envelopUserLog(envId, userId, userName, "REJECT", comment);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_111 : Envelope approve by CSD_Inputter
    public ResponseEntity<?> cim_111(JsonNode data, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();
            String boxId = data.path("boxId").asText();

            if (envId == null || envId.isEmpty()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "Envelope ID is required"));
            }
            if (boxId == null || boxId.isEmpty()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "Box ID is required"));
            }
            String procedureResult = envelopeService.envelopeApprove(envId, "4.1", boxId);

            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("result").asText();
            if (pResult == null && !"success".equalsIgnoreCase(pResult)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "The process failed to execute: " + pResult));
            }
            // create user log
            envelopeService.envelopUserLog(envId, userId, userName, "CHECK/APPROVE", comment);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_112 : Envelope reject CSD_Inputter
    public ResponseEntity<?> cim_112(JsonNode data, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (envId == null || envId.isEmpty()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "Envelope ID is required"));
            }
            String procedureResult = envelopeService.envelopeReject(envId, "4.1");

            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("result").asText();
            if (pResult == null && !"success".equalsIgnoreCase(pResult)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "The process failed to execute: " + pResult));
            }
            // create user log
            envelopeService.envelopUserLog(envId, userId, userName, "REJECT", comment);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_113 : Envelope approve by CSD_Authorizer
    public ResponseEntity<?> cim_113(JsonNode data, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (envId == null || envId.isEmpty()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "Envelope ID is required"));
            }
            String procedureResult = envelopeService.envelopeApprove(envId, "5.1", "");

            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("result").asText();
            if (pResult == null && !"success".equalsIgnoreCase(pResult)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "The process failed to execute: " + pResult));
            }
            // create user log
            envelopeService.envelopUserLog(envId, userId, userName, "CHECK/APPROVE", comment);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

    // cim_114 : Envelope reject CSD_Authorizer
    public ResponseEntity<?> cim_114(JsonNode data, String userId, String userName) {
        try {
            String envId = data.path("id").asText();
            String comment = data.path("comment").asText();

            if (envId == null || envId.isEmpty()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "Envelope ID is required"));
            }
            String procedureResult = envelopeService.envelopeReject(envId, "5.1");

            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("result").asText();
            if (pResult == null && !"success".equalsIgnoreCase(pResult)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("error", "1", "errorDetail",
                                "The process failed to execute: " + pResult));
            }
            // create user log
            envelopeService.envelopUserLog(envId, userId, userName, "REJECT", comment);

            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "0", "errorDetail", "Process executed successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(utilities.buildErrorJson("Error Internal Server"));
        }
    }

}