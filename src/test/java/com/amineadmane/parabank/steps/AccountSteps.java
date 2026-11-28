package com.amineadmane.parabank.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.amineadmane.parabank.context.TestContext;
import com.amineadmane.parabank.model.Account;
import com.amineadmane.parabank.pages.AccountsOverviewPage;
import com.amineadmane.parabank.pages.OpenAccountPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class AccountSteps {

    private final TestContext context;
    private AccountsOverviewPage overviewPage;
    private OpenAccountPage openAccountPage;

    public AccountSteps(TestContext context) {
        this.context = context;
    }

    @When("I open the accounts overview")
    public void iOpenTheAccountsOverview() {
        overviewPage = new AccountsOverviewPage(context.driver()).openPage();
    }

    @Then("my main account is listed with the balance returned by the API")
    public void mainAccountMatchesApi() {
        long main = context.account("main");
        assertThat(overviewPage.balanceOf(main))
                .as("UI balance vs API balance")
                .isEqualByComparingTo(context.api().balanceOf(main));
    }

    @When("I open a new {string} account funded from my main account")
    public void iOpenANewAccount(String type) {
        openAccountPage = new OpenAccountPage(context.driver()).openPage();
        openAccountPage.openAccount(type, context.account("main"));
    }

    @Then("the new account exists in the back-end with type {string}")
    public void theNewAccountExistsInTheBackEnd(String type) {
        long newId = openAccountPage.newAccountId();
        context.accounts.put("new", newId);
        Account account = context.api().getAccount(newId);
        assertThat(account.type()).isEqualTo(type);
        assertThat(account.customerId()).isEqualTo(context.customer.id());
    }

    @Then("the new account is listed in my accounts overview")
    public void theNewAccountIsListed() {
        overviewPage = new AccountsOverviewPage(context.driver()).openPage();
        assertThat(overviewPage.listsAccount(context.account("new"))).isTrue();
    }
}
