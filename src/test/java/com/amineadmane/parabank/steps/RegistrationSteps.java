package com.amineadmane.parabank.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.amineadmane.parabank.context.TestContext;
import com.amineadmane.parabank.data.User;
import com.amineadmane.parabank.data.UserFactory;
import com.amineadmane.parabank.model.Customer;
import com.amineadmane.parabank.pages.RegisterPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class RegistrationSteps {

    private final TestContext context;
    private RegisterPage registerPage;

    public RegistrationSteps(TestContext context) {
        this.context = context;
    }

    @Given("I am on the registration page")
    public void iAmOnTheRegistrationPage() {
        registerPage = new RegisterPage(context.driver()).openPage();
    }

    @When("I register with valid personal information")
    public void iRegisterWithValidInformation() {
        context.user = UserFactory.newUser();
        registerPage.fill(context.user, context.user.password());
        registerPage.submit();
    }

    @When("I register with a confirmation password that does not match")
    public void iRegisterWithMismatchedPasswords() {
        User user = UserFactory.newUser();
        registerPage.fill(user, user.password() + "-different");
        registerPage.submit();
    }

    @When("I register again with the same username")
    public void iRegisterAgainWithTheSameUsername() {
        User sameUsername = new User("Other", "Person", "1 Other Street", "Springfield", "IL", "62701",
                "5550000000", "123456789", context.user.username(), "AnotherPass1");
        registerPage.fill(sameUsername, sameUsername.password());
        registerPage.submit();
    }

    @When("I submit the registration form without filling it")
    public void iSubmitTheEmptyForm() {
        registerPage.submit();
    }

    @Then("I see a welcome message with my username")
    public void iSeeAWelcomeMessage() {
        registerPage.waitForTitle("Welcome " + context.user.username());
        assertThat(registerPage.successText()).contains("Your account was created successfully");
    }

    @Then("my customer profile is stored with the information I entered")
    public void myProfileIsStored() {
        Customer customer = context.api().login(context.user.username(), context.user.password());
        assertThat(customer.firstName()).isEqualTo(context.user.firstName());
        assertThat(customer.lastName()).isEqualTo(context.user.lastName());
        assertThat(customer.address().street()).isEqualTo(context.user.street());
        assertThat(customer.address().city()).isEqualTo(context.user.city());
        assertThat(customer.phoneNumber()).isEqualTo(context.user.phone());
    }

    @Then("the field {string} shows the error {string}")
    public void theFieldShowsTheError(String fieldId, String message) {
        assertThat(registerPage.errorFor(fieldId)).isEqualTo(message);
    }
}
