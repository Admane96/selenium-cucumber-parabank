package com.amineadmane.parabank.pages;

import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class AccountsOverviewPage extends BasePage {

    private static final By ACCOUNT_ROWS = By.cssSelector("#accountTable tbody tr");

    public AccountsOverviewPage(WebDriver driver) {
        super(driver);
    }

    public AccountsOverviewPage openPage() {
        open("/overview.htm");
        return this;
    }

    /** Waits for the AJAX table to contain the account, then returns its displayed balance. */
    public BigDecimal balanceOf(long accountId) {
        By link = By.linkText(String.valueOf(accountId));
        visible(link);
        for (WebElement row : driver.findElements(ACCOUNT_ROWS)) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (!cells.isEmpty() && cells.get(0).getText().trim().equals(String.valueOf(accountId))) {
                return parseMoney(cells.get(1).getText());
            }
        }
        throw new IllegalStateException("Account " + accountId + " not found in the overview table");
    }

    public boolean listsAccount(long accountId) {
        visible(By.linkText(String.valueOf(accountId)));
        return true;
    }

    /** "$1,234.50" or "-$10.00" -> BigDecimal. */
    public static BigDecimal parseMoney(String text) {
        String cleaned = text.replace("$", "").replace(",", "").trim();
        return new BigDecimal(cleaned);
    }
}
