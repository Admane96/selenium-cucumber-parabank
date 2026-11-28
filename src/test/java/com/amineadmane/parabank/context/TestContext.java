package com.amineadmane.parabank.context;

import com.amineadmane.parabank.api.ParaBankApi;
import com.amineadmane.parabank.data.User;
import com.amineadmane.parabank.model.Customer;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.openqa.selenium.WebDriver;

/**
 * State shared between the step definition classes of ONE scenario.
 * PicoContainer creates a fresh instance for every scenario and injects it
 * into each step class constructor, so scenarios are fully isolated, even in parallel.
 */
public class TestContext {

    private WebDriver driver;
    private final ParaBankApi api = new ParaBankApi();

    /** The customer used by the scenario. */
    public User user;
    public Customer customer;

    /** Named accounts ("main", "savings"...) and balances remembered before an action. */
    public final Map<String, Long> accounts = new HashMap<>();
    public final Map<Long, BigDecimal> balancesBefore = new HashMap<>();

    public WebDriver driver() {
        if (driver == null) {
            throw new IllegalStateException("WebDriver not started: the scenario needs the @ui tag");
        }
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public boolean hasDriver() {
        return driver != null;
    }

    public ParaBankApi api() {
        return api;
    }

    public long account(String name) {
        Long id = accounts.get(name);
        if (id == null) {
            throw new IllegalStateException("No account named '" + name + "' in this scenario. Known: " + accounts.keySet());
        }
        return id;
    }
}
