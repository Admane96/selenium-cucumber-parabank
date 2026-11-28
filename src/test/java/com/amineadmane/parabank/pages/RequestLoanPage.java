package com.amineadmane.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RequestLoanPage extends BasePage {

    private static final By AMOUNT = By.id("amount");
    private static final By DOWN_PAYMENT = By.id("downPayment");
    private static final By FROM_ACCOUNT = By.id("fromAccountId");
    private static final By APPLY_BUTTON = By.cssSelector("input[value='Apply Now']");
    private static final By LOAN_STATUS = By.id("loanStatus");

    public RequestLoanPage(WebDriver driver) {
        super(driver);
    }

    public RequestLoanPage openPage() {
        open("/requestloan.htm");
        return this;
    }

    public void apply(String amount, String downPayment, long fromAccountId) {
        type(AMOUNT, amount);
        type(DOWN_PAYMENT, downPayment);
        selectByVisibleTextWhenLoaded(FROM_ACCOUNT, String.valueOf(fromAccountId));
        click(APPLY_BUTTON);
    }

    public String loanStatus() {
        return filledText(LOAN_STATUS);
    }
}
