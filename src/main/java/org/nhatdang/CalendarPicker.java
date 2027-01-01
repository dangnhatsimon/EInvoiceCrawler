package org.nhatdang;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CalendarPicker {
    WebDriver driver;
    WebDriverWait wait;
    private static final Logger logger = LogManager.getLogger(CalendarPicker.class);

    public CalendarPicker(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void ClickCalendarPicker(String pickerXPath){
        WebElement calendar = this.wait.until(ExpectedConditions.elementToBeClickable(By.xpath(pickerXPath)));
        calendar.click();
        logger.info("Calendar picker clicked");
    }

    public Integer GetCalendarMonth(){
        WebElement calendarMonth = this.wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@class='ant-calendar-month-select']")));
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(calendarMonth.getText());
        while (matcher.find()){
            logger.info("Found month: {}", Integer.parseInt(matcher.group()));
            return Integer.parseInt(matcher.group());
        }
        logger.error("Could not extract month from calendar");
        return null;
    }

    public Integer GetCalendarYear(){
        WebElement calendarYear = this.wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@class='ant-calendar-year-select']")));
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(calendarYear.getText());
        while (matcher.find()){
            logger.info("Found year: {}", Integer.parseInt(matcher.group()));
            return Integer.parseInt(matcher.group());
        }
        logger.error("Could not extract year from calendar");
        return null;
    }

    public void ClickCalendarMonthYear(int targetMonth, int targetYear){
        while (true){
            Integer calendarMonth = this.GetCalendarMonth();
            Integer calendarYear = this.GetCalendarYear();
            logger.info("Calendar month: {}, year: {}", calendarMonth, calendarYear);

            if (calendarMonth == null || calendarYear == null) {
                throw new IllegalStateException("Failed to read current month or year from the calendar.");
            }

            if (calendarMonth == targetMonth && calendarYear == targetYear){
                logger.info("Calendar target month and year reached");
                break;
            }
            if (calendarYear < targetYear){
                WebElement nextYear = this.wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@class='ant-calendar-next-year-btn']")));
                nextYear.click();
            }
            else if (calendarYear > targetYear) {
                WebElement previousYear = this.wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@class='ant-calendar-prev-year-btn']")));
                previousYear.click();
            }
            else{
                if (calendarMonth < targetMonth){
                    WebElement nextMonth = this.wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@class='ant-calendar-next-month-btn']")));
                    nextMonth.click();
                }
                else if (calendarMonth > targetMonth) {
                    WebElement previousMonth = this.wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@class='ant-calendar-prev-month-btn']")));
                    previousMonth.click();
                }
            }
        }
    }

    public void ClickCalendarDay(int targetDay) {
        List<WebElement> calendarDays = this.driver.findElements(By.xpath("//div[@class='ant-calendar-body']//tbody//tr//td/div"));
        for (WebElement calendarDay: calendarDays) {
            if (calendarDay.getText().trim().equals(String.valueOf(targetDay))){
                calendarDay.click();
                logger.info("Clicked on day: {}", calendarDay);
                break;
            }
        }
    }

    public void ClickCalendarDate(String pickerXPath, int targetDay, int targetMonth, int targetYear) {
        this.ClickCalendarPicker(pickerXPath);
        this.ClickCalendarMonthYear(targetMonth, targetYear);
        this.ClickCalendarDay(targetDay);
    }
}
