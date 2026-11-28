package com.amineadmane.parabank.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Runs every Cucumber scenario as a TestNG test.
 * Scenarios run in parallel (thread count: -Dthreads, default 2).
 * Filter by tag with: mvn test -Dcucumber.filter.tags="@smoke"
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = "com.amineadmane.parabank.steps",
        plugin = {
            "pretty",
            "summary",
            "html:target/cucumber-report/index.html",
            "json:target/cucumber-report/cucumber.json",
            "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        })
public class CucumberTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
