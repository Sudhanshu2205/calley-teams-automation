package com.calley.pompages;

import com.calley.BaseClass;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * DashboardPage — handles post-login navigation.
 *
 * Acts as the central navigation hub.
 */
public class DashboardPage extends BaseClass {

    // ------------------------------------------------------------------ locators
    private final By teamNavLink      = By.xpath("//a[contains(text(),'Team') or contains(text(),'Agent') or contains(@href,'agent')]");
    private final By agentsNavLink    = By.xpath("//a[contains(@href,'agent') or contains(text(),'Agent')]");
    private final By callListNavLink  = By.xpath("//a[contains(text(),'Call List') or contains(text(),'List') or contains(@href,'calllist')]");
    private final By powerImportLink  = By.xpath("//a[contains(@href,'import') or contains(text(),'Power Import') or contains(text(),'Import')]");

    // Logged-in user indicator
    private final By userGreeting     = By.xpath("//*[contains(@class,'user-name') or contains(@class,'welcome') or contains(text(),'Dashboard')]");

    // ------------------------------------------------------------------ constructor
    private final WebDriver localDriver;

    public DashboardPage(WebDriver driver) {
        this.localDriver = driver;
    }

    // ------------------------------------------------------------------ actions

    /** Navigate to the Team/Agents page. */
    public void goToAgents() {
        try {
            // Hover/Click on main "Team" if hierarchical, or click directly
            getWait().until(ExpectedConditions.elementToBeClickable(teamNavLink)).click();
        } catch (Exception e) {
            getWait().until(ExpectedConditions.elementToBeClickable(agentsNavLink)).click();
        }
    }

    /** Navigates to Call List, then Power Import. */
    public void goToPowerImport() {
        getWait().until(ExpectedConditions.elementToBeClickable(callListNavLink)).click();
        getWait().until(ExpectedConditions.elementToBeClickable(powerImportLink)).click();
    }

    // ------------------------------------------------------------------ validations

    /** @return true if the dashboard user greeting is loaded. */
    public boolean isDashboardLoaded() {
        try {
            return getWait().until(
                    ExpectedConditions.visibilityOfElementLocated(userGreeting))
                    .isDisplayed();
        } catch (Exception e) {
            return localDriver.getCurrentUrl().toLowerCase().contains("dashboard") || 
                   localDriver.getCurrentUrl().toLowerCase().contains("main");
        }
    }
}
