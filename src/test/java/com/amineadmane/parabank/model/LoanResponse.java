package com.amineadmane.parabank.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LoanResponse(String loanProviderName, boolean approved, String message, Long accountId) {
}
