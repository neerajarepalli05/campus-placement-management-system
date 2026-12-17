package com.neeraj.placement;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.*;
import java.time.Duration;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PlacementUiTest extends AbstractTestNGSpringContextTests {
    @LocalServerPort int port;
    WebDriver driver;

    @BeforeMethod
    public void open() {
        driver = new ChromeDriver(new ChromeOptions().addArguments("--headless=new"));
    }

    @AfterMethod(alwaysRun = true)
    public void close() { if (driver != null) driver.quit(); }

    @Test
    public void rejectsWrongPassword() {
        login("student@demo.com", "wrong-password");
        waitForMessage("Wrong email or password");
    }

    @Test
    public void studentAppliesOnceOnly() {
        login("student@demo.com", "test-student-pass");
        await().until(ExpectedConditions.elementToBeClickable(By.className("apply"))).click();
        waitForMessage("Application submitted");
        driver.findElement(By.className("apply")).click();
        waitForMessage("Already applied");
    }

    @Test
    public void officerSeesDashboard() {
        login("officer@demo.com", "test-officer-pass");
        await().until(ExpectedConditions.visibilityOfElementLocated(By.id("driveForm")));
    }

    private void login(String email, String password) {
        driver.get("http://localhost:" + port + "/index.html");
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login")).click();
    }

    private WebDriverWait await() { return new WebDriverWait(driver, Duration.ofSeconds(5)); }

    private void waitForMessage(String text) {
        await().until(ExpectedConditions.textToBe(By.id("message"), text));
    }
}
