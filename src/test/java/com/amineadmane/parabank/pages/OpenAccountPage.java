package com.amineadmane.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class OpenAccountPage extends BasePage {

    private static final By TYPE = By.id("type");
    private static final By FROM_ACCOUNT = By.id("fromAccountId");
    private static final By OPEN_BUTTON = By.cssSelector("input[value='Open New Account']");
    private static final By NEW_ACCOUNT_ID = By.id("newAccountId");

    public OpenAccountPage(WebDriver driver) {
        super(driver);
    }

    public OpenAccountPage openPage() {
        open("/openaccount.htm");
        return this;
    }

    /** @param type "CHECKING" or "SAVINGS" */
    public void openAccount(String type, long fromAccountId) {
        selectByVisibleTextWhenLoaded(TYPE, type.toUpperCase());
        selectByVisibleTextWhenLoaded(FROM_ACCOUNT, String.valueOf(fromAccountId));
        click(OPEN_BUTTON);
    }

    public long newAccountId() {
        return Long.parseLong(filledText(NEW_ACCOUNT_ID));
    }
}
