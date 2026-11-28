package com.amineadmane.parabank.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

/** Money is handled as BigDecimal: never use double for amounts. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Account(long id, long customerId, String type, BigDecimal balance) {
}
