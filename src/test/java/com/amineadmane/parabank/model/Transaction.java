package com.amineadmane.parabank.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Transaction(long id, long accountId, String type, BigDecimal amount, String description) {
}
