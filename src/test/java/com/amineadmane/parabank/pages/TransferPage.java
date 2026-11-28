package com.amineadmane.parabank.pages;

import java.math.BigDecimal;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class TransferPage extends BasePage {

    private static final By AMOUNT = By.id("amount");
    private static final By FROM_ACCOUNT = By.id("fromAccountId");
    private static final By TO_ACCOUNT = By.id("toAccountId");
    private static final By TRANSFER_BUTTON = By.cssSelector("input[value='Transfer']");
    private static final By AMOUNT_RESULT = By.id("amountResult");
    private static final By FROM_RESULT = By.id("fromAccountIdResult");
    private static final By TO_RESULT = By.id("toAccountIdResult");

    public TransferPage(WebDriver driver) {
        super(driver);
    }

    public TransferPage openPage() {
        open("/transfer.htm");
        return this;
    }

    public void transfer(BigDecimal amount, long fromAccountId, long toAccountId) {
        selectByVisibleTextWhenLoaded(FROM_ACCOUNT, String.valueOf(fromAccountId));
        selectByVisibleTextWhenLoaded(TO_ACCOUNT, String.valueOf(toAccountId));
        type(AMOUNT, amount.toPlainString());
        click(TRANSFER_BUTTON);
    }

    public String amountResult() {
        return filledText(AMOUNT_RESULT);
    }

    public String fromAccountResult() {
        return filledText(FROM_RESULT);
    }

    public String toAccountResult() {
        return filledText(TO_RESULT);
    }
}
