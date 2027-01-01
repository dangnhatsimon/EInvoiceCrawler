package org.nhatdang;

import com.google.genai.types.Part;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.Keys;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

public class EInvoiceCrawler {

    private static final Logger logger = LogManager.getLogger(EInvoiceCrawler.class);
    private static final String FORMATTER = "dd/MM/yyyy";

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);

        // Let java.time handle the calendar math safely
        LocalDate today = LocalDate.now();
        LocalDate oneMonthAgo = today.minusMonths(1);

        System.out.print("Enter download path (or press Enter for D:\\HoaDonDienTu\\): ");
        String inputDownloadPath = scanner.nextLine();
        String downloadFilePath = inputDownloadPath.trim().isEmpty() ? "D:\\HoaDonDienTu\\" : inputDownloadPath;

        System.out.print("Enter invoice generation end date (DD/MM/YYYY) (or press Enter for current date): ");
        String inputEndDate = scanner.nextLine().trim();
        LocalDate endDate = inputEndDate.isEmpty() ? today : CommonUtils.GetValidatedDate(inputEndDate, FORMATTER);

        System.out.print("Enter invoice generation start date (DD/MM/YYYY) (or press Enter for 1 month ago): ");
        String inputStartDate = scanner.nextLine().trim();
        LocalDate startDate = inputStartDate.isEmpty() ? oneMonthAgo : CommonUtils.GetValidatedDate(inputStartDate, FORMATTER);

        scanner.close();

        Files.createDirectories(Paths.get(downloadFilePath));

        Map<String, Object> chromePrefs = new HashMap<>();
        chromePrefs.put("download.default_directory", downloadFilePath);
        chromePrefs.put("download.prompt_for_download", false);
        chromePrefs.put("safebrowsing.enabled", true);

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", chromePrefs);

        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        Properties properties = new Properties();

        try {
            FileInputStream fis = new FileInputStream("src/main/resources/config.properties");
            properties.load(fis);
            String url = properties.getProperty("web.url");
            String username = properties.getProperty("web.username");
            String password = properties.getProperty("web.password");
            String token = properties.getProperty("gemini.token");

            driver.manage().window().maximize();
            driver.get(url);
            logger.info("Go to Portal...");

            Actions action = new Actions(driver);

            // Escape the pop-up content window
            action.sendKeys(Keys.ESCAPE).perform();
            logger.info("Escape pop-up content window");

            // Click login button
            WebElement initialLoginBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("(//span[contains(text(), 'Đăng nhập')])[1]")));
            initialLoginBtn.click();
            logger.info("Click login button");

            // Fill Login Credentials
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@id='username']")));
            driver.findElement(By.xpath("//input[@id='username']")).sendKeys(username);
            driver.findElement(By.xpath("//input[@id='password']")).sendKeys(password);
            logger.info("Fill Login Credentials");

            GeminiService geminiService = new GeminiService(token);

            String textPrompt = "Get all character from Image. Output contains only characters";
            Part textPart = geminiService.TextBuilder(textPrompt);

            WebElement captchaImage = driver.findElement(By.xpath("(//img[@alt='captcha'])[2]"));
            String captchaImageSrc = captchaImage.getAttribute("src");
            ImageHandler imageHandler = new ImageHandler();
            byte[] bytesCaptchaImage = imageHandler.GetImageFromURI(captchaImageSrc);
            Part imagePart = geminiService.BytesBuilder(bytesCaptchaImage, "image/jpg");

            String captchaString = geminiService.GetResult("gemini-3.5-flash", List.of(textPart, imagePart));
            logger.info("Get characters from captcha image by gemini: {}.", captchaString);
            Thread.sleep(2000);

            driver.findElement(By.xpath("(//input[@id='cvalue'])[2]")).sendKeys(captchaString);

            action.sendKeys(Keys.ENTER).perform();
            logger.info("Login successful");

            // Click search drop down menu
            WebElement searchMenu = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Tra cứu']")));
            searchMenu.click();
            logger.info("Click search drop down menu");

            // Click search invoice button
            WebElement searchInvoiceButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(), 'Tra cứu hóa đơn')]")));
            searchInvoiceButton.click();
            logger.info("Click search invoice button");

            // Click purchase invoice tab
            WebElement purchaseInvoiceTab = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@role='tab']/span[text()='Tra cứu hóa đơn điện tử mua vào']")));
            purchaseInvoiceTab.click();
            logger.info("Click purchase invoice tab");

            // Click invoice status to be All
            InvoiceInfoPicker invoiceInfo = new InvoiceInfoPicker(driver, wait);
            invoiceInfo.ClickInvoiceSearchInfo("(//div[@id='tthai'])[2]", "(//ul[@role='listbox'])[2]/li[@role='option']", "Tất cả");

            HashMap<String, String> invoiceResultSearchOptionsMap = new HashMap<>();
            invoiceResultSearchOptionsMap.put("Đã cấp mã hóa đơn", "InvoiceCodeProvided");
            invoiceResultSearchOptionsMap.put("Cục Thuế đã nhận không mã", "NoCodeReceived");
            invoiceResultSearchOptionsMap.put("Cục Thuế đã nhận hóa đơn có mã khởi tạo từ máy tính tiền", "InvoiceCodeGeneratedFromMachine");

            // Select invoice generated date
            CalendarPicker calendarPicker = new CalendarPicker(driver, wait);
            FileHandler fileHandler = new FileHandler();
            LocalDate currentStart = startDate;
            while (!currentStart.isAfter(endDate)) {
                LocalDate endOfMonth = currentStart.with(TemporalAdjusters.lastDayOfMonth());
                LocalDate currentEnd = endOfMonth.isBefore(endDate) ? endOfMonth : endDate;

                calendarPicker.ClickCalendarDate("(//span[@id='tngay'])[2]/div/input", 1, currentStart.getMonthValue(), currentStart.getYear());
                calendarPicker.ClickCalendarDate("(//span[@id='dngay'])[2]/div/input", currentEnd.getDayOfMonth(), currentEnd.getMonthValue(), currentEnd.getYear());

                for (Map.Entry<String, String> entry : invoiceResultSearchOptionsMap.entrySet()) {
                    // Select invoice result search type tab
                    if (Objects.equals(entry.getKey(), "Cục Thuế đã nhận hóa đơn có mã khởi tạo từ máy tính tiền")){
                        WebElement invoiceResultSearchTab = driver.findElement(By.xpath("(//div[@role='tab'])[6]"));
                        invoiceResultSearchTab.click();
                    }
                    else {
                        WebElement invoiceResultSearchTab = driver.findElement(By.xpath("(//div[@role='tab'])[5]"));
                        invoiceResultSearchTab.click();
                    }

                    // Select invoice result search
                    invoiceInfo.ClickInvoiceSearchInfo("(//div[@id='ttxly'])[2]", "(//ul[@role='listbox'])[1]/li[@role='option']", entry.getKey());

                    // Click Search button
                    WebElement searchButton = driver.findElement(By.xpath("(//button[@type='submit'])[2]"));
                    searchButton.click();

                    // Click download button to download invoice
                    WebElement downloadButton = driver.findElement(By.xpath("//*[name()='g' and @id='icon_ketxuat']/parent::*/parent::*/parent::button"));
                    downloadButton.click();

                    // Move downloaded file
//                    String targetDir = Paths.get(downloadFilePath, option).toString();
//                    fileHandler.MoveFileByExtension(downloadFilePath, targetDir, ".xlsx");
                }

                currentStart = currentEnd.plusDays(1);
            }

        } catch (Exception e) {
            logger.error("Automation execution interrupted due to an exception:", e);
        } finally {
            logger.info("Browser session completed.");
            driver.quit();
        }
    }
}