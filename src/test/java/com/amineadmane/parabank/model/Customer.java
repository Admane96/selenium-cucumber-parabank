package com.amineadmane.parabank.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Customer(long id, String firstName, String lastName, Address address, String phoneNumber, String ssn) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Address(String street, String city, String state, String zipCode) {
    }
}
