package com.amineadmane.parabank.pages;

import com.amineadmane.parabank.data.User;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {

    private static final By REGISTER_BUTTON = By.cssSelector("input[value='Register']");
    private static final By WELCOME_TEXT = By.cssSelector("#rightPanel p");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage openPage() {
        open("/register.htm");
        return this;
    }

    private static By field(String name) {
        return By.id(name);
    }

    public void fill(User user, String repeatedPassword) {
        type(field("customer.firstName"), user.firstName());
        type(field("customer.lastName"), user.lastName());
        type(field("customer.address.street"), user.street());
        type(field("customer.address.city"), user.city());
        type(field("customer.address.state"), user.state());
        type(field("customer.address.zipCode"), user.zipCode());
        type(field("customer.phoneNumber"), user.phone());
        type(field("customer.ssn"), user.ssn());
        type(field("customer.username"), user.username());
        type(field("customer.password"), user.password());
        type(field("repeatedPassword"), repeatedPassword);
    }

    public void submit() {
        click(REGISTER_BUTTON);
    }

    public String successText() {
        return filledText(WELCOME_TEXT);
    }

    /** Server-side validation message displayed next to a field, e.g. "First name is required.". */
    public String errorFor(String fieldId) {
        return textOf(By.id(fieldId + ".errors"));
    }
}
