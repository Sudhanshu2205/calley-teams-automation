package com.calley.pompages;

import com.calley.BaseClass;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * AgentPage — Page Object for the Add Agent section.
 */
public class AgentPage extends BaseClass {

    // ------------------------------------------------------------------ locators
    private final By addAgentButton  = By.xpath("//button[contains(text(),'Add Agent') or contains(@id,'addAgent') or contains(text(),'Add')]");
    private final By agentNameField  = By.id("txtAgentName");
    private final By agentEmailField = By.id("txtAgentEmail");
    private final By agentPhoneField = By.id("txtAgentPhone");
    private final By saveAgentButton = By.id("btnSaveAgent");

    // Success indicators
    private final By successMessage  = By.xpath(
            "//*[contains(text(),'added') or contains(text(),'success') or contains(text(),'successfully') or contains(@class,'success')]");

    // ------------------------------------------------------------------ constructor
    private final WebDriver localDriver;

    public AgentPage(WebDriver driver) {
        this.localDriver = driver;
    }

    // ------------------------------------------------------------------ actions

    /** Clicks the Add Agent button. */
    public void clickAddAgent() {
        getWait().until(ExpectedConditions.elementToBeClickable(addAgentButton)).click();
    }

    /** Fills in agent details. */
    public void fillAgentDetails(String name, String email, String phone) {
        getWait().until(ExpectedConditions.visibilityOfElementLocated(agentNameField));

        localDriver.findElement(agentNameField).clear();
        localDriver.findElement(agentNameField).sendKeys(name);

        localDriver.findElement(agentEmailField).clear();
        localDriver.findElement(agentEmailField).sendKeys(email);

        localDriver.findElement(agentPhoneField).clear();
        localDriver.findElement(agentPhoneField).sendKeys(phone);
    }

    /** Clicks Save. */
    public void saveAgent() {
        getWait().until(ExpectedConditions.elementToBeClickable(saveAgentButton)).click();
    }

    /** Full flow to add an agent. */
    public void addAgent(String name, String email, String phone) {
        clickAddAgent();
        fillAgentDetails(name, email, phone);
        saveAgent();
    }

    // ------------------------------------------------------------------ validations

    /** @return true if success toast is displayed. */
    public boolean isAgentAddedSuccessfully() {
        try {
            return getWait().until(
                    ExpectedConditions.visibilityOfElementLocated(successMessage))
                    .isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** @return true if agent name exists in list table. */
    public boolean isAgentInList(String agentName) {
        try {
            By agentRow = By.xpath("//table//td[contains(text(),'" + agentName + "')]");
            return getWait().until(
                    ExpectedConditions.visibilityOfElementLocated(agentRow))
                    .isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
