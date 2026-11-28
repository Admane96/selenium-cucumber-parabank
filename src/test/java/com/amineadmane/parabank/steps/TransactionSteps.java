package com.amineadmane.parabank.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.amineadmane.parabank.context.TestContext;
import com.amineadmane.parabank.pages.BillPayPage;
import com.amineadmane.parabank.pages.RequestLoanPage;
import com.amineadmane.parabank.pages.TransferPage;
import com.amineadmane.parabank.pages.UpdateProfilePage;
import com.amineadmane.parabank.model.Customer;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.util.Map;

/** Money movements and profile: transfer, bill pay, loan, contact information. */
public class TransactionSteps {

    private final TestContext context;
    private final CommonSteps common;
    private TransferPage transferPage;
    private BillPayPage billPayPage;
    private RequestLoanPage loanPage;

    public TransactionSteps(TestContext context, CommonSteps common) {
        this.context = context;
        this.common = common;
    }

    // ---------- Transfer ----------

    @When("I transfer ${bigdecimal} from my {string} account to my {string} account")
    public void iTransfer(BigDecimal amount, String from, String to) {
        common.rememberBalances();
        transferPage = new TransferPage(context.driver()).openPage();
        transferPage.transfer(amount, context.account(from), context.account(to));
    }

    @Then("the confirmation shows ${bigdecimal} from {string} to {string}")
    public void theConfirmationShows(BigDecimal amount, String from, String to) {
        assertThat(transferPage.amountResult()).isEqualTo("$" + amount.setScale(2).toPlainString());
        assertThat(transferPage.fromAccountResult()).isEqualTo(String.valueOf(context.account(from)));
        assertThat(transferPage.toAccountResult()).isEqualTo(String.valueOf(context.account(to)));
    }

    @Then("the {string} account history contains a {string} of ${bigdecimal}")
    public void theHistoryContains(String name, String description, BigDecimal amount) {
        assertThat(context.api().getTransactions(context.account(name)))
                .anySatisfy(t -> {
                    assertThat(t.description()).isEqualTo(description);
                    assertThat(t.amount()).isEqualByComparingTo(amount);
                });
    }

    // ---------- Bill pay ----------

    @When("I pay a bill from my {string} account with:")
    public void iPayABill(String from, Map<String, String> payee) {
        common.rememberBalances();
        billPayPage = new BillPayPage(context.driver()).openPage();
        billPayPage.fill(payee, context.account(from));
        billPayPage.send();
    }

    @Then("the payment confirmation shows payee {string} and amount {string}")
    public void thePaymentConfirmationShows(String payeeName, String amount) {
        assertThat(billPayPage.payeeNameResult()).isEqualTo(payeeName);
        assertThat(billPayPage.amountResult()).isEqualTo(amount);
    }

    @Then("I see the bill pay error {string}")
    public void iSeeTheBillPayError(String error) {
        assertThat(billPayPage.accountMismatchError()).isEqualTo(error);
    }

    // ---------- Loan ----------

    @When("I request a loan of {int} with a down payment of {int} from my {string} account")
    public void iRequestALoan(int amount, int downPayment, String from) {
        loanPage = new RequestLoanPage(context.driver()).openPage();
        loanPage.apply(String.valueOf(amount), String.valueOf(downPayment), context.account(from));
    }

    @Then("the loan status is {string}")
    public void theLoanStatusIs(String status) {
        assertThat(loanPage.loanStatus()).isEqualTo(status);
    }

    // ---------- Profile ----------

    @When("I update my contact information to:")
    public void iUpdateMyContactInformation(Map<String, String> data) {
        new UpdateProfilePage(context.driver()).openPage()
                .update(data.get("street"), data.get("city"), data.get("phone"));
    }

    @Then("my profile in the back-end has street {string}, city {string} and phone {string}")
    public void myProfileInTheBackEnd(String street, String city, String phone) {
        Customer customer = context.api().getCustomer(context.customer.id());
        assertThat(customer.address().street()).isEqualTo(street);
        assertThat(customer.address().city()).isEqualTo(city);
        assertThat(customer.phoneNumber()).isEqualTo(phone);
    }
}
