package com.amineadmane.parabank.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.amineadmane.parabank.api.ParaBankApi;
import com.amineadmane.parabank.context.TestContext;
import com.amineadmane.parabank.data.UserFactory;
import com.amineadmane.parabank.model.Account;
import com.amineadmane.parabank.pages.AccountsOverviewPage;
import com.amineadmane.parabank.pages.LoginPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import java.math.BigDecimal;
import java.util.List;

/** Steps shared by several features: test data setup, login, confirmations, balance checks. */
public class CommonSteps {

    private final TestContext context;

    public CommonSteps(TestContext context) {
        this.context = context;
    }

    /** Creates a unique customer through HTTP (fast) and remembers its first account as "main". */
    @Given("a customer already exists")
    public void aCustomerAlreadyExists() {
        context.user = UserFactory.newUser();
        context.api().register(context.user);
        context.customer = context.api().login(context.user.username(), context.user.password());
        List<Account> accounts = context.api().getAccounts(context.customer.id());
        assertThat(accounts).as("a new customer gets one account").isNotEmpty();
        context.accounts.put("main", accounts.get(0).id());
    }

    @Given("I am logged in as a new customer")
    public void iAmLoggedInAsANewCustomer() {
        aCustomerAlreadyExists();
        LoginPage loginPage = new LoginPage(context.driver()).openHome();
        loginPage.login(context.user.username(), context.user.password());
        new AccountsOverviewPage(context.driver()).waitForTitle("Accounts Overview");
    }

    @Given("I have a second account named {string}")
    public void iHaveASecondAccountNamed(String name) {
        Account account = context.api().createAccount(context.customer.id(), ParaBankApi.SAVINGS, context.account("main"));
        context.accounts.put(name, account.id());
        rememberBalances();
    }

    @Then("I see the confirmation {string}")
    public void iSeeTheConfirmation(String title) {
        new AccountsOverviewPage(context.driver()).waitForTitle(title);
    }

    @Then("I am logged in")
    public void iAmLoggedIn() {
        assertThat(new LoginPage(context.driver()).isLoggedIn()).as("'Log Out' link is visible").isTrue();
    }

    @Then("the {string} account balance decreased by ${bigdecimal}")
    public void balanceDecreasedBy(String name, BigDecimal amount) {
        long id = context.account(name);
        assertThat(context.api().balanceOf(id))
                .as("balance of %s account (#%d)", name, id)
                .isEqualByComparingTo(context.balancesBefore.get(id).subtract(amount));
    }

    @Then("the {string} account balance increased by ${bigdecimal}")
    public void balanceIncreasedBy(String name, BigDecimal amount) {
        long id = context.account(name);
        assertThat(context.api().balanceOf(id))
                .as("balance of %s account (#%d)", name, id)
                .isEqualByComparingTo(context.balancesBefore.get(id).add(amount));
    }

    @And("the {string} account balance is unchanged")
    public void balanceIsUnchanged(String name) {
        long id = context.account(name);
        assertThat(context.api().balanceOf(id)).isEqualByComparingTo(context.balancesBefore.get(id));
    }

    /** Stores the current balance of every known account, to compare after an action. */
    public void rememberBalances() {
        context.accounts.values().forEach(id -> context.balancesBefore.put(id, context.api().balanceOf(id)));
    }
}
