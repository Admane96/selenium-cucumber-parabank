package com.amineadmane.parabank.steps;

import com.amineadmane.parabank.api.ParaBankApi;
import com.amineadmane.parabank.context.TestContext;
import com.amineadmane.parabank.driver.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public class Hooks {

    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    /**
     * Runs once, before any scenario: a ParaBank freshly started in Docker must have its
     * database initialised BEFORE scenarios run in parallel (only on localhost).
     */
    @BeforeAll
    public static void prepareEnvironment() {
        ParaBankApi.initializeLocalDatabaseOnce();
    }

    /** A browser is started only for UI scenarios: API-only steps stay fast. */
    @Before(value = "@ui", order = 0)
    public void startBrowser() {
        context.setDriver(DriverFactory.create());
    }

    /** On failure, a screenshot and the page URL are attached to the Cucumber and Allure reports. */
    @After(order = 1)
    public void captureEvidence(Scenario scenario) {
        if (scenario.isFailed() && context.hasDriver()) {
            byte[] png = ((TakesScreenshot) context.driver()).getScreenshotAs(OutputType.BYTES);
            scenario.attach(png, "image/png", "Screenshot at failure");
            scenario.log("URL at failure: " + context.driver().getCurrentUrl());
        }
    }

    @After(order = 0)
    public void closeBrowser() {
        if (context.hasDriver()) {
            context.driver().quit();
        }
    }
}
