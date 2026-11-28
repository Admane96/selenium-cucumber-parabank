package com.amineadmane.parabank.apitests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;

import com.amineadmane.parabank.api.ParaBankApi;
import com.amineadmane.parabank.data.User;
import com.amineadmane.parabank.data.UserFactory;
import com.amineadmane.parabank.model.Account;
import com.amineadmane.parabank.model.Customer;
import com.amineadmane.parabank.model.LoanResponse;
import com.amineadmane.parabank.model.Transaction;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import java.math.BigDecimal;
import java.util.List;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * REST API tests with REST Assured + TestNG.
 * One customer is created for the class; each test that changes money creates its own accounts,
 * so tests stay independent of each other.
 */
@Epic("ParaBank REST API")
public class ParaBankApiTest {

    private final ParaBankApi api = new ParaBankApi();
    private User user;
    private Customer customer;
    private long mainAccount;

    @BeforeClass(alwaysRun = true)
    public void createCustomer() {
        user = UserFactory.newUser();
        api.register(user);
        customer = api.login(user.username(), user.password());
        mainAccount = api.getAccounts(customer.id()).get(0).id();
    }

    @Test(groups = {"api", "smoke"}, description = "API-01 Login with valid credentials returns the customer")
    @Feature("Authentication")
    public void loginWithValidCredentials() {
        api.loginResponse(user.username(), user.password())
                .then()
                .statusCode(200)
                .contentType(containsString("json"))
                .body("id", notNullValue())
                .body("firstName", org.hamcrest.Matchers.equalTo(user.firstName()))
                .body("address.city", org.hamcrest.Matchers.equalTo(user.city()));
    }

    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return new Object[][] {
            {"wrong password", "__mine__", "WrongPassword1"},
            {"unknown user", "no.such.user.qa", "AnyPassword1"},
        };
    }

    @Test(groups = "api", dataProvider = "invalidLogins", description = "API-02 Login is refused with invalid credentials")
    @Feature("Authentication")
    public void loginWithInvalidCredentials(String caseName, String username, String password) {
        String actualUsername = "__mine__".equals(username) ? user.username() : username;
        api.loginResponse(actualUsername, password)
                .then()
                .statusCode(greaterThanOrEqualTo(400))
                .body(containsString("Invalid username and/or password"));
    }

    @Test(groups = "api", description = "API-03 Customer details match the registration data")
    @Feature("Customers")
    public void getCustomerDetails() {
        Customer details = api.getCustomer(customer.id());
        assertThat(details.firstName()).isEqualTo(user.firstName());
        assertThat(details.lastName()).isEqualTo(user.lastName());
        assertThat(details.address().street()).isEqualTo(user.street());
        assertThat(details.phoneNumber()).isEqualTo(user.phone());
        assertThat(details.ssn()).isEqualTo(user.ssn());
    }

    @Test(groups = {"api", "smoke"}, description = "API-04 A new customer owns one checking account with a positive balance")
    @Feature("Accounts")
    public void newCustomerHasOneCheckingAccount() {
        List<Account> accounts = api.getAccounts(customer.id());
        assertThat(accounts).isNotEmpty();
        Account first = accounts.get(0);
        assertThat(first.customerId()).isEqualTo(customer.id());
        assertThat(first.type()).isEqualTo("CHECKING");
        assertThat(first.balance()).isPositive();
    }

    @DataProvider(name = "accountTypes")
    public Object[][] accountTypes() {
        return new Object[][] {{ParaBankApi.CHECKING, "CHECKING"}, {ParaBankApi.SAVINGS, "SAVINGS"}};
    }

    @Test(groups = "api", dataProvider = "accountTypes", description = "API-05 Open a new checking or savings account")
    @Feature("Accounts")
    public void openNewAccount(int typeCode, String expectedType) {
        Account created = api.createAccount(customer.id(), typeCode, mainAccount);
        assertThat(created.type()).isEqualTo(expectedType);
        assertThat(created.customerId()).isEqualTo(customer.id());
        assertThat(api.getAccounts(customer.id())).extracting(Account::id).contains(created.id());
    }

    @Test(groups = {"api", "smoke"}, description = "API-06 Transfer moves the exact amount and is recorded on both accounts")
    @Feature("Transfers")
    @Description("Balances are read before and after; both transactions must appear in the account histories.")
    public void transferFunds() {
        long from = api.createAccount(customer.id(), ParaBankApi.CHECKING, mainAccount).id();
        long to = api.createAccount(customer.id(), ParaBankApi.SAVINGS, mainAccount).id();
        BigDecimal amount = new BigDecimal("25.50");
        BigDecimal fromBefore = api.balanceOf(from);
        BigDecimal toBefore = api.balanceOf(to);

        api.transfer(from, to, amount)
                .then()
                .statusCode(200)
                .body(containsString("Successfully transferred"));

        assertThat(api.balanceOf(from)).isEqualByComparingTo(fromBefore.subtract(amount));
        assertThat(api.balanceOf(to)).isEqualByComparingTo(toBefore.add(amount));

        List<Transaction> sent = api.getTransactions(from);
        assertThat(sent).anySatisfy(t -> {
            assertThat(t.description()).isEqualTo("Funds Transfer Sent");
            assertThat(t.type()).isEqualTo("Debit");
            assertThat(t.amount()).isEqualByComparingTo(amount);
        });
        List<Transaction> received = api.getTransactions(to);
        assertThat(received).anySatisfy(t -> {
            assertThat(t.description()).isEqualTo("Funds Transfer Received");
            assertThat(t.type()).isEqualTo("Credit");
            assertThat(t.amount()).isEqualByComparingTo(amount);
        });
    }

    @Test(groups = "api", description = "API-07 Bill payment debits the account")
    @Feature("Bill pay")
    public void payBill() {
        long from = api.createAccount(customer.id(), ParaBankApi.CHECKING, mainAccount).id();
        BigDecimal before = api.balanceOf(from);
        BigDecimal amount = new BigDecimal("12.34");

        Response response = api.payBill(from, amount, "City Gas", 98765L);

        response.then()
                .statusCode(200)
                .body("payeeName", org.hamcrest.Matchers.equalTo("City Gas"))
                .body("accountId", org.hamcrest.Matchers.equalTo((int) from));
        assertThat(api.balanceOf(from)).isEqualByComparingTo(before.subtract(amount));
    }

    @Test(groups = "api", description = "API-08 A loan with an affordable down payment is approved and creates a loan account")
    @Feature("Loans")
    public void loanApproved() {
        LoanResponse loan = api.requestLoan(customer.id(), new BigDecimal("200"), new BigDecimal("50"), mainAccount);
        assertThat(loan.approved()).isTrue();
        assertThat(loan.accountId()).isNotNull();
        assertThat(api.getAccount(loan.accountId()).type()).isEqualTo("LOAN");
    }

    @Test(groups = "api", description = "API-09 A loan is denied when the down payment exceeds the available funds")
    @Feature("Loans")
    public void loanDenied() {
        LoanResponse loan = api.requestLoan(customer.id(), new BigDecimal("5000"), new BigDecimal("1000000"), mainAccount);
        assertThat(loan.approved()).isFalse();
        assertThat(loan.message()).isNotBlank();
    }

    @Test(groups = "api", description = "API-10 An unknown account returns an error, not a 200")
    @Feature("Accounts")
    public void unknownAccountReturnsError() {
        api.request()
                .get("/accounts/{id}", 999_999_999L)
                .then()
                .statusCode(greaterThanOrEqualTo(400))
                .body(containsString("Could not find account"));
    }
}
