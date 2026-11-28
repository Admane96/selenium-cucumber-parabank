package com.amineadmane.parabank.api;

import static io.restassured.RestAssured.given;

import com.amineadmane.parabank.config.Config;
import com.amineadmane.parabank.data.User;
import com.amineadmane.parabank.model.Account;
import com.amineadmane.parabank.model.Customer;
import com.amineadmane.parabank.model.LoanResponse;
import com.amineadmane.parabank.model.Transaction;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Client for the ParaBank REST API (/services/bank).
 * Used by API tests, and by UI scenarios to prepare test data and verify the back-end.
 * Every request and response is attached to the Allure report.
 */
public class ParaBankApi {

    public static final int CHECKING = 0;
    public static final int SAVINGS = 1;

    private final RequestSpecification spec = new RequestSpecBuilder()
            .setBaseUri(Config.baseUrl() + "/services/bank")
            .setAccept(ContentType.JSON)
            .addFilter(new AllureRestAssured())
            .build();

    /** Raw access for tests that need to assert on status codes and headers. */
    public RequestSpecification request() {
        return given().spec(spec);
    }

    private static volatile boolean localDatabaseInitialized = false;

    /**
     * A ParaBank freshly started in Docker has an empty database: it must be initialised once,
     * like the "Initialize" button of its admin page. This is only done on a local environment
     * (localhost) so the shared public demo is never reset.
     */
    private static synchronized void initializeLocalDatabaseOnce() {
        if (localDatabaseInitialized || !Config.baseUrl().contains("localhost")) {
            return;
        }
        Response response = given()
                .baseUri(Config.baseUrl() + "/services/bank")
                .post("/initializeDB");
        System.out.println("[setup] ParaBank initializeDB -> HTTP " + response.statusCode());
        localDatabaseInitialized = true;
    }

    /**
     * ParaBank has no REST endpoint to register a customer: the test data setup
     * submits the same HTML form a user would, over HTTP. Much faster than through the UI.
     * Like a browser, it first opens the form to get a session cookie, then posts it.
     */
    public void register(User user) {
        initializeLocalDatabaseOnce();

        Response form = given().baseUri(Config.baseUrl()).get("/register.htm");
        Response response = given()
                .baseUri(Config.baseUrl())
                .cookies(form.getCookies())
                .contentType(ContentType.URLENC)
                .formParams(Map.ofEntries(
                        Map.entry("customer.firstName", user.firstName()),
                        Map.entry("customer.lastName", user.lastName()),
                        Map.entry("customer.address.street", user.street()),
                        Map.entry("customer.address.city", user.city()),
                        Map.entry("customer.address.state", user.state()),
                        Map.entry("customer.address.zipCode", user.zipCode()),
                        Map.entry("customer.phoneNumber", user.phone()),
                        Map.entry("customer.ssn", user.ssn()),
                        Map.entry("customer.username", user.username()),
                        Map.entry("customer.password", user.password()),
                        Map.entry("repeatedPassword", user.password())))
                .post("/register.htm");
        String body = response.asString();
        if (response.statusCode() != 200 || !body.contains("created successfully")) {
            String snippet = body.replaceAll("(?s)<script.*?</script>", "")
                    .replaceAll("<[^>]+>", " ")
                    .replaceAll("\\s+", " ")
                    .trim();
            throw new IllegalStateException("Test data setup failed: could not register " + user.username()
                    + " (HTTP " + response.statusCode() + "). Page text: "
                    + snippet.substring(0, Math.min(400, snippet.length())));
        }
    }

    public Response loginResponse(String username, String password) {
        return request().get("/login/{username}/{password}", username, password);
    }

    public Customer login(String username, String password) {
        return loginResponse(username, password).then().statusCode(200).extract().as(Customer.class);
    }

    public Customer getCustomer(long customerId) {
        return request().get("/customers/{id}", customerId).then().statusCode(200).extract().as(Customer.class);
    }

    public List<Account> getAccounts(long customerId) {
        Account[] accounts = request().get("/customers/{id}/accounts", customerId)
                .then().statusCode(200).extract().as(Account[].class);
        return Arrays.asList(accounts);
    }

    public Account getAccount(long accountId) {
        return request().get("/accounts/{id}", accountId).then().statusCode(200).extract().as(Account.class);
    }

    public BigDecimal balanceOf(long accountId) {
        return getAccount(accountId).balance();
    }

    public List<Transaction> getTransactions(long accountId) {
        Transaction[] transactions = request().get("/accounts/{id}/transactions", accountId)
                .then().statusCode(200).extract().as(Transaction[].class);
        return Arrays.asList(transactions);
    }

    public Account createAccount(long customerId, int type, long fromAccountId) {
        return request()
                .queryParam("customerId", customerId)
                .queryParam("newAccountType", type)
                .queryParam("fromAccountId", fromAccountId)
                .post("/createAccount")
                .then().statusCode(200).extract().as(Account.class);
    }

    public Response transfer(long fromAccountId, long toAccountId, BigDecimal amount) {
        return request()
                .queryParam("fromAccountId", fromAccountId)
                .queryParam("toAccountId", toAccountId)
                .queryParam("amount", amount)
                .post("/transfer");
    }

    public LoanResponse requestLoan(long customerId, BigDecimal amount, BigDecimal downPayment, long fromAccountId) {
        return request()
                .queryParam("customerId", customerId)
                .queryParam("amount", amount)
                .queryParam("downPayment", downPayment)
                .queryParam("fromAccountId", fromAccountId)
                .post("/requestLoan")
                .then().statusCode(200).extract().as(LoanResponse.class);
    }

    public Response payBill(long fromAccountId, BigDecimal amount, String payeeName, long payeeAccount) {
        Map<String, Object> payee = Map.of(
                "name", payeeName,
                "address", Map.of("street", "1 Utility Road", "city", "Springfield", "state", "IL", "zipCode", "62701"),
                "phoneNumber", "5550001111",
                "accountNumber", payeeAccount);
        return request()
                .contentType(ContentType.JSON)
                .queryParam("accountId", fromAccountId)
                .queryParam("amount", amount)
                .body(payee)
                .post("/billpay");
    }
}
