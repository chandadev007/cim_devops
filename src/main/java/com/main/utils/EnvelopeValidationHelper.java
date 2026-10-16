package com.main.utils;

import org.springframework.http.ResponseEntity;

import com.main.service.BorrowService;
import com.main.service.ModificationService;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public final class EnvelopeValidationHelper {

    private EnvelopeValidationHelper() {
    }

    public static ResponseEntity<?> validateEnvelopes(JsonNode envelopes, String excludeId,
            String emptyMessage, BorrowService borrowService, ModificationService modificationService,
            Utilities utilities, ObjectMapper objectMapper) throws Exception {
        if (envelopes == null || !envelopes.isArray() || envelopes.isEmpty()) {
            return utilities.failure(emptyMessage);
        }

        String envValidate = "";
        String envItemValidate = "";

        for (JsonNode envelope : envelopes) {
            String subMessage = "";
            String envId = envelope.path("envId").asString();
            String procedureResult = borrowService.borrowEnvValidate(envId, excludeId != null ? excludeId : "");
            JsonNode procedureNode = objectMapper.readTree(procedureResult);
            String pResult = procedureNode.path("p_result").asString();

            if (utilities.isSuccess(pResult)) {
                JsonNode mortgages = envelope.path("mortgages");
                JsonNode collaterals = envelope.path("collaterals");

                if (mortgages != null && mortgages.isArray()) {
                    for (JsonNode mortgage : mortgages) {
                        String mortgageId = mortgage.path("mortgageId").asString();
                        String mortgageValidate = modificationService.modEnvItemValidate("1", mortgageId);
                        JsonNode mortgageValidateNode = objectMapper.readTree(mortgageValidate);
                        String mortgageValidateResult = mortgageValidateNode.path("p_result").asString();
                        if (!utilities.isSuccess(mortgageValidateResult)) {
                            if (utilities.isBlank(subMessage)) {
                                subMessage = mortgageValidateResult;
                            } else {
                                subMessage += ", " + mortgageValidateResult;
                            }
                        }
                    }
                }
                if (collaterals != null && collaterals.isArray()) {
                    for (JsonNode collateral : collaterals) {
                        String collateralId = collateral.path("collateralId").asString();
                        String collateralValidate = modificationService.modEnvItemValidate("2", collateralId);
                        JsonNode collateralValidateNode = objectMapper.readTree(collateralValidate);
                        String collateralValidateResult = collateralValidateNode.path("p_result").asString();
                        if (!utilities.isSuccess(collateralValidateResult)) {
                            if (utilities.isBlank(subMessage)) {
                                subMessage = collateralValidateResult;
                            } else {
                                subMessage += ", " + collateralValidateResult;
                            }
                        }
                    }
                } else {
                    return utilities.failure("Collateral item not allow null or empty");
                }

                if (!utilities.isBlank(subMessage)) {
                    if (utilities.isBlank(envItemValidate)) {
                        envItemValidate = subMessage;
                    } else {
                        envItemValidate += "; " + subMessage;
                    }
                }
            } else {
                if (utilities.isBlank(envValidate)) {
                    envValidate = pResult;
                } else {
                    envValidate += ", " + pResult;
                }
            }
        }

        if (!utilities.isBlank(envValidate)) {
            return utilities.failure(envValidate + " are processing in other modules");
        } else if (!utilities.isBlank(envItemValidate)) {
            return utilities.failure(envItemValidate + " are already borrowed or released");
        }

        return null;
    }
}
