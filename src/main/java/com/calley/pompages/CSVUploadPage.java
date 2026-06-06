package com.calley.pompages;

import com.calley.BaseClass;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.io.File;

/**
 * CSVUploadPage — Page Object for Call List > Power Import.
 */
public class CSVUploadPage extends BaseClass {

    // ------------------------------------------------------------------ locators
    private final By listNameField   = By.id("txtListName");
    private final By agentDropdown   = By.id("ddlAgent");
    private final By fileUploadInput = By.xpath("//input[@type='file']");
    private final By uploadButton    = By.id("btnUpload");

    // Field mapping locators
    private final By phoneColumnMap  = By.id("ddlPhoneColumn");
    private final By nameColumnMap   = By.id("ddlNameColumn");
    private final By importButton    = By.id("btnImport");

    // Success feedback locators
    private final By successMessage  = By.xpath(
            "//*[contains(text(),'imported') or contains(text(),'success') or contains(text(),'successfully') or contains(@class,'success')]");

    // ------------------------------------------------------------------ constructor
    private final WebDriver localDriver;

    public CSVUploadPage(WebDriver driver) {
        this.localDriver = driver;
    }

    // ------------------------------------------------------------------ actions

    public void enterListName(String listName) {
        getWait().until(ExpectedConditions.visibilityOfElementLocated(listNameField));
        localDriver.findElement(listNameField).clear();
        localDriver.findElement(listNameField).sendKeys(listName);
    }

    public void selectAgent(String agentName) {
        WebElement dropdown = getWait().until(
                ExpectedConditions.elementToBeClickable(agentDropdown));
        new Select(dropdown).selectByVisibleText(agentName);
    }

    /** Uploads the file via file input element (supports absolute mapping). */
    public void uploadCSVFile(String relativePath) {
        File csvFile = new File(relativePath).getAbsoluteFile();
        if (!csvFile.exists()) {
            throw new RuntimeException("CSV file not found at: " + csvFile.getAbsolutePath());
        }
        
        // Find input element, making it visible if hidden
        WebElement fileInput = localDriver.findElement(fileUploadInput);
        ((JavascriptExecutor) localDriver).executeScript(
                "arguments[0].style.display='block'; arguments[0].style.visibility='visible';",
                fileInput);
        
        fileInput.sendKeys(csvFile.getAbsolutePath());
        
        // Wait for upload button to be clickable and trigger upload if present
        try {
            WebElement btn = localDriver.findElement(uploadButton);
            if (btn.isDisplayed()) {
                btn.click();
            }
        } catch (Exception e) {
            System.out.println("[INFO] Upload button click not required or handled dynamically.");
        }
    }

    /** Maps Phone and Name column mappings. */
    public void mapFields(String phoneColumn, String nameColumn) {
        try {
            getWait().until(ExpectedConditions.visibilityOfElementLocated(phoneColumnMap));

            new Select(localDriver.findElement(phoneColumnMap))
                    .selectByVisibleText(phoneColumn);

            new Select(localDriver.findElement(nameColumnMap))
                    .selectByVisibleText(nameColumn);
        } catch (Exception e) {
            System.out.println("[INFO] Field mapping dropdowns not found or skipped: " + e.getMessage());
        }
    }

    public void clickImport() {
        getWait().until(ExpectedConditions.elementToBeClickable(importButton)).click();
    }

    /** Full import list process. */
    public void uploadList(String listName, String agentName, String csvPath,
                           String phoneColumn, String nameColumn) {
        enterListName(listName);
        selectAgent(agentName);
        uploadCSVFile(csvPath);
        mapFields(phoneColumn, nameColumn);
        clickImport();
    }

    // ------------------------------------------------------------------ validations

    /** @return true if upload list succeeds. */
    public boolean isImportSuccessful() {
        try {
            return getWait().until(
                    ExpectedConditions.visibilityOfElementLocated(successMessage))
                    .isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
