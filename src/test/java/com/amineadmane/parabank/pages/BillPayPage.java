package com.amineadmane.parabank.pages;

import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class BillPayPage extends BasePage {

    private static final By FROM_ACCOUNT = By.name("fromAccountId");
    private static final By SEND_BUTTON = By.cssSelector("input[value='Send Payment']");
    private static final By PAYEE_NAME_RESULT = By.cssSelector("#billpayResult #payeeName");
    private static final By AMOUNT_RESULT = By.cssSelector("#billpayResult #amount");
    private static final By FORM = By.id("billpayForm");

    public BillPayPage(WebDriver driver) {
        super(driver);
    }

    public BillPayPage openPage() {
        open("/billpay.htm");
        return this;
    }

    /**
     * Fills the form from a Gherkin data table.
     * Keys: name, street, city, state, zipCode, phone, account, verifyAccount, amount.
     */
    public void fill(Map<String, String> payee, long fromAccountId) {
        type(By.name("payee.name"), payee.get("name"));
        type(By.name("payee.address.street"), payee.get("street"));
        type(By.name("payee.address.city"), payee.get("city"));
        type(By.name("payee.address.state"), payee.get("state"));
        type(By.name("payee.address.zipCode"), payee.get("zipCode"));
        type(By.name("payee.phoneNumber"), payee.get("phone"));
        type(By.name("payee.accountNumber"), payee.get("account"));
        type(By.name("verifyAccount"), payee.get("verifyAccount"));
        type(By.name("amount"), payee.get("amount"));
        selectByVisibleTextWhenLoaded(FROM_ACCOUNT, String.valueOf(fromAccountId));
    }

    public void send() {
        click(SEND_BUTTON);
    }

    public String payeeNameResult() {
        return filledText(PAYEE_NAME_RESULT);
    }

    public String amountResult() {
        return filledText(AMOUNT_RESULT);
    }

    public String accountMismatchError() {
        return visibleErrorIn(FORM);
    }
}
