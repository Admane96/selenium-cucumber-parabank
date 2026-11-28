package com.amineadmane.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class UpdateProfilePage extends BasePage {

    private static final By FIRST_NAME = By.id("customer.firstName");
    private static final By STREET = By.id("customer.address.street");
    private static final By CITY = By.id("customer.address.city");
    private static final By PHONE = By.id("customer.phoneNumber");
    private static final By UPDATE_BUTTON = By.cssSelector("input[value='Update Profile']");

    public UpdateProfilePage(WebDriver driver) {
        super(driver);
    }

    public UpdateProfilePage openPage() {
        open("/updateprofile.htm");
        // The form is pre-filled with AJAX: wait until the first name is loaded before editing.
        wait.until(d -> !d.findElement(FIRST_NAME).getDomProperty("value").isBlank());
        return this;
    }

    public void update(String street, String city, String phone) {
        type(STREET, street);
        type(CITY, city);
        type(PHONE, phone);
        click(UPDATE_BUTTON);
    }
}
