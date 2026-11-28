package com.amineadmane.parabank.pages;

import com.amineadmane.parabank.config.Config;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Common helpers for all page objects.
 * Every interaction waits explicitly for the element: ParaBank loads a lot of data with AJAX.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    private static final By LOGOUT_LINK = By.linkText("Log Out");
    private static final By PAGE_TITLE = By.cssSelector("#rightPanel h1.title");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.timeoutSeconds()));
    }

    protected void open(String path) {
        driver.get(Config.baseUrl() + path);
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String text) {
        WebElement element = visible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String textOf(By locator) {
        return visible(locator).getText().trim();
    }

    protected boolean isDisplayed(By locator) {
        return !driver.findElements(locator).isEmpty() && driver.findElement(locator).isDisplayed();
    }

    /** Waits until an AJAX-filled dropdown contains the wanted option, then selects it. */
    protected void selectByVisibleTextWhenLoaded(By locator, String text) {
        wait.until(d -> {
            Select select = new Select(d.findElement(locator));
            return select.getOptions().stream().anyMatch(o -> o.getText().trim().equals(text));
        });
        new Select(driver.findElement(locator)).selectByVisibleText(text);
    }

    protected void selectByValue(By locator, String value) {
        new Select(visible(locator)).selectByValue(value);
    }

    /**
     * ParaBank pages hold several titles (form and result) and show only one at a time:
     * this waits for a VISIBLE title containing the expected text.
     */
    public void waitForTitle(String expected) {
        wait.withMessage("visible page title containing '" + expected + "'")
                .until(d -> d.findElements(PAGE_TITLE).stream()
                        .anyMatch(e -> e.isDisplayed() && e.getText().contains(expected)));
    }

    /** Waits until the element is visible AND filled (results are injected by AJAX after display). */
    protected String filledText(By locator) {
        return wait.withMessage("non-empty text in " + locator)
                .until(d -> {
                    WebElement element = d.findElement(locator);
                    String text = element.getText().trim();
                    return element.isDisplayed() && !text.isEmpty() ? text : null;
                });
    }

    /** Returns the first visible, non-empty error message inside the given container. */
    protected String visibleErrorIn(By container) {
        return wait.withMessage("visible error message in " + container)
                .until(d -> d.findElement(container).findElements(By.cssSelector(".error")).stream()
                        .filter(e -> e.isDisplayed() && !e.getText().isBlank())
                        .map(e -> e.getText().trim())
                        .findFirst()
                        .orElse(null));
    }

    public boolean isLoggedIn() {
        return isDisplayed(LOGOUT_LINK);
    }

    public void logout() {
        click(LOGOUT_LINK);
    }
}
