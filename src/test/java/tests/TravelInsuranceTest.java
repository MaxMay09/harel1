package tests;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

public class TravelInsuranceTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setup() {
        driver = new FirefoxDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
        wait = new WebDriverWait(driver, 15);
    }

    @Test
    public void testTravelInsurancePurchaseFlow() throws InterruptedException {

        driver.get("https://digital.harel-group.co.il/travel-policy");


        WebElement firstPurchaseBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@class='MuiButtonBase-root MuiButton-root jss34 jss13 MuiButton-contained jss12 MuiButton-containedPrimary']")
        ));
        firstPurchaseBtn.click();


        WebElement continentBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@id='destination-3']")
        ));
        continentBtn.click();


        WebElement nextBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@role='button']")
        ));
        nextBtn.click();

        LocalDate today = LocalDate.now();
        LocalDate departureDate = today.plusDays(7);
        LocalDate returnDate = departureDate.plusDays(30);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        WebElement departureField = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[@id='travel_start_date']")
        ));
        departureField.sendKeys(departureDate.format(formatter));

        WebElement returnField = driver.findElement(
                By.xpath("//input[@id='travel_end_date']")
        );
        returnField.sendKeys(returnDate.format(formatter));
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 700);"); // scrolls down 500px


        long expectedDays = java.time.temporal.ChronoUnit.DAYS.between(departureDate, returnDate);

        Thread.sleep(4000);
        WebElement totalDaysElement = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//span[@class='jss219']")
        ));

        String daysText = totalDaysElement.getText().replaceAll("[^0-9]", "");
        int actualDays = Integer.parseInt(daysText);
        System.out.println(actualDays);
        Assert.assertEquals(actualDays, 31, "Days count mismatch!");
        Thread.sleep(5000);


        WebElement nextToPassenger = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@id='nextButton']")
        ));
        nextToPassenger.click();


        boolean isPassengerPage = wait.until(ExpectedConditions.urlContains("travelers"));
        Assert.assertTrue(isPassengerPage, "Passenger details page did not open!");
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}

