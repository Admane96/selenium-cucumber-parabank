package com.amineadmane.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The login form is in the left panel of the home page. */
public class LoginPage extends BasePage {

    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("input[value='Log In']");
    private static final By ERROR = By.cssSelector("#rightPanel .error");
    private static final By REGISTER_LINK = By.linkText("Register");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage openHome() {
        open("/index.htm");
        return this;
    }

    public void login(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
    }

    public String errorMessage() {
        return textOf(ERROR);
    }

    public boolean isLoginFormDisplayed() {
        return isDisplayed(LOGIN_BUTTON);
    }

    public void goToRegister() {
        click(REGISTER_LINK);
    }
}
