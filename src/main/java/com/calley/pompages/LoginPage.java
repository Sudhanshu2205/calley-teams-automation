package com.calley.pompages;

import com.calley.BaseClass;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * LoginPage — Page Object for https://app.getcalley.com/Login.aspx
 *
 * Updated with verified locators from the live login page.
 */
public class LoginPage extends BaseClass {

    // ------------------------------------------------------------------ locators
    private final By emailField    = By.id("txtEmailId");
    private final By passwordField = By.id("txtPassword");
    private final By loginButton   = By.id("btnLogIn");

    // Post-login indicator — welcome message or dashboard element
    private final By dashboardIndicator = By.xpath(
            "//*[contains(@class,'user-name') or contains(@class,'welcome') or contains(text(),'Dashboard')]");

    // Error message shown on bad credentials
    private final By errorMessage = By.id("Label1");

    // ------------------------------------------------------------------ constructor
    private final WebDriver localDriver;

    public LoginPage(WebDriver driver) {
        this.localDriver = driver;
    }

    // ------------------------------------------------------------------ actions

    /** Navigates to the login URL. */
    public void navigateTo() {
        localDriver.get(getProperty("loginUrl"));
    }

    /** Enters credentials and clicks login. */
    public void login(String email, String password) {
        getWait().until(ExpectedConditions.visibilityOfElementLocated(emailField));

        localDriver.findElement(emailField).clear();
        localDriver.findElement(emailField).sendKeys(email);

        localDriver.findElement(passwordField).clear();
        localDriver.findElement(passwordField).sendKeys(password);

        getWait().until(ExpectedConditions.elementToBeClickable(loginButton)).click();
    }

    /** Convenience: navigate + login in one call using properties. */
    public void loginWithStoredCredentials() {
        navigateTo();
        login(getProperty("login.email"), getProperty("login.password"));
    }

    // ------------------------------------------------------------------ validations

    /** @return true if the post-login dashboard element is visible. */
    public boolean isLoginSuccessful() {
        try {
            return getWait().until(
                    ExpectedConditions.visibilityOfElementLocated(dashboardIndicator))
                    .isDisplayed();
        } catch (Exception e) {
            // Fallback: check if the URL contains dashboard keywords
            return localDriver.getCurrentUrl().toLowerCase().contains("dashboard") || 
                   localDriver.getCurrentUrl().toLowerCase().contains("main");
        }
    }

    /** @return the current page URL (useful for URL-based login assertions). */
    public String getCurrentUrl() {
        return localDriver.getCurrentUrl();
    }

    /** @return error message text if login fails. */
    public String getErrorText() {
        try {
            return localDriver.findElement(errorMessage).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }
}
