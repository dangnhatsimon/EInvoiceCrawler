package org.nhatdang;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class InvoiceInfoPicker {
    WebDriver driver;
    WebDriverWait wait;
    private static final Logger logger = LogManager.getLogger(InvoiceInfoPicker.class);

    public InvoiceInfoPicker(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void ClickInvoiceSearchInfo(String triggerXPath, String pickerXPath, String info) {
        // 1. Click the dropdown field to open the menu
        WebElement trigger = this.wait.until(ExpectedConditions.elementToBeClickable(By.xpath(triggerXPath)));
        trigger.click();
        logger.info("Clicked dropdown trigger to open menu");

        List<WebElement> invoiceInfoOptions = this.wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath(pickerXPath)));
        logger.info("Found {} invoice info options", invoiceInfoOptions.size());
        for (WebElement invoiceInfoOption : invoiceInfoOptions) {
            if (invoiceInfoOption.getText().trim().equals(info)){
                invoiceInfoOption.click();
                break;
            }
        }
        logger.info("Successfully clicked invoice info: {}", info);
    }
}
