package com.calley.pompages;

import com.calley.BaseClass;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/**
 * RegistrationPage — Page Object for https://app.getcalley.com/registration.aspx
 *
 * Fully updated with live page locators. Handles the single Name field, WhatsApp number,
 * terms checkbox, and self-heals when plan dropdown is absent.
 */
public class RegistrationPage extends BaseClass {

    // ------------------------------------------------------------------ locators
    private final By nameField       = By.id("txtName");
    private final By emailField      = By.id("txtEmail");
    private final By phoneField      = By.id("txt_mobile");
    private final By passwordField   = By.id("txtPassword");
    private final By checkboxTerms   = By.id("checkbox-signup");
    private final By submitButton    = By.id("btnSignUp");
    private final By planDropdown    = By.id("ddlPlan");

    // Success/error indicators
    private final By successMessage  = By.xpath(
            "//*[contains(text(),'successfully') or contains(text(),'registered') or contains(text(),'Check your email') or contains(@class,'success')]");

    // ------------------------------------------------------------------ constructor
    private final WebDriver localDriver;

    public RegistrationPage(WebDriver driver) {
        this.localDriver = driver;
    }

    // ------------------------------------------------------------------ actions

    /** Opens the registration URL. */
    public void navigateTo() {
        localDriver.get(getProperty("registrationUrl"));
    }

    /** Fills in the registration form with supplied values. */
    public void fillRegistrationForm(String fullName, String email, String phone, String password) {
        getWait().until(ExpectedConditions.visibilityOfElementLocated(nameField));

        localDriver.findElement(nameField).clear();
        localDriver.findElement(nameField).sendKeys(fullName);

        localDriver.findElement(emailField).clear();
        localDriver.findElement(emailField).sendKeys(email);

        localDriver.findElement(phoneField).clear();
        localDriver.findElement(phoneField).sendKeys(phone);

        localDriver.findElement(passwordField).clear();
        localDriver.findElement(passwordField).sendKeys(password);
    }

    /** Selects a plan from the plan dropdown. (Self-healing if absent) */
    public void selectPlan(String planName) {
        try {
            WebElement dropdown = localDriver.findElement(planDropdown);
            if (dropdown.isDisplayed()) {
                Select select = new Select(dropdown);
                select.selectByVisibleText(planName);
                System.out.println("[POM] Selected plan: " + planName);
            }
        } catch (Exception e) {
            System.out.println("[INFO] Plan dropdown (ddlPlan) is not present on the live registration page — skipping plan selection.");
        }
    }

    /** Clicks the terms and conditions checkbox. */
    public void acceptTerms() {
        try {
            WebElement checkbox = localDriver.findElement(checkboxTerms);
            if (!checkbox.isSelected()) {
                checkbox.click();
            }
        } catch (Exception e) {
            // Fallback: use JavaScript click if covered
            try {
                WebElement label = localDriver.findElement(By.xpath("//label[@for='checkbox-signup']"));
                label.click();
            } catch (Exception ex) {
                System.err.println("[WARNING] Could not click Terms checkbox: " + ex.getMessage());
            }
        }
    }

    /** Clicks the submit / sign-up button. */
    public void submitForm() {
        getWait().until(ExpectedConditions.elementToBeClickable(submitButton)).click();
    }

    /**
     * Full registration flow in one call.
     */
    public void registerUser(String fullName, String email, String phone, String password, String plan) {
        navigateTo();
        fillRegistrationForm(fullName, email, phone, password);
        selectPlan(plan);
        acceptTerms();
        submitForm();
    }

    // ------------------------------------------------------------------ validations

    /** @return true if a success message is visible after submission. */
    public boolean isRegistrationSuccessful() {
        try {
            WebElement msg = getWait().until(
                    ExpectedConditions.visibilityOfElementLocated(successMessage));
            return msg.isDisplayed();
        } catch (Exception e) {
            // Alternatively, check if the URL changed to a success/welcome page
            return localDriver.getCurrentUrl().toLowerCase().contains("success") || 
                   localDriver.getCurrentUrl().toLowerCase().contains("thankyou");
        }
    }

    /** @return the text of the success/error message (for assertion messages). */
    public String getConfirmationText() {
        try {
            return getWait().until(
                    ExpectedConditions.visibilityOfElementLocated(successMessage))
                    .getText().trim();
        } catch (Exception e) {
            return "";
        }
    }
}
