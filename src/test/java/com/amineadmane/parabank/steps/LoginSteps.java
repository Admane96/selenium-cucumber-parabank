package com.amineadmane.parabank.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.amineadmane.parabank.context.TestContext;
import com.amineadmane.parabank.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class LoginSteps {

    /** Placeholder used in Examples tables to mean "the username of the scenario's customer". */
    private static final String MY_USERNAME = "<mine>";

    private final TestContext context;
    private LoginPage loginPage;

    public LoginSteps(TestContext context) {
        this.context = context;
    }

    @Given("I am on the home page")
    public void iAmOnTheHomePage() {
        loginPage = new LoginPage(context.driver()).openHome();
    }

    @When("I log in with my username and password")
    public void iLogInWithMyCredentials() {
        loginPage.login(context.user.username(), context.user.password());
    }

    @When("I log in with username {string} and password {string}")
    public void iLogInWith(String username, String password) {
        String actualUsername = MY_USERNAME.equals(username) ? context.user.username() : username;
        loginPage.login(actualUsername, password);
    }

    @Then("I see the {string} page")
    public void iSeeThePage(String title) {
        loginPage.waitForTitle(title);
    }

    @Then("I see the login error {string}")
    public void iSeeTheLoginError(String error) {
        assertThat(loginPage.errorMessage()).isEqualTo(error);
        assertThat(loginPage.isLoggedIn()).isFalse();
    }

    @When("I log out")
    public void iLogOut() {
        loginPage.logout();
    }

    @Then("I see the login form again")
    public void iSeeTheLoginFormAgain() {
        assertThat(loginPage.isLoginFormDisplayed()).isTrue();
        assertThat(loginPage.isLoggedIn()).isFalse();
    }
}
