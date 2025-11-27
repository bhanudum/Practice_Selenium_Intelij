package com.sample.tests;

import com.sample.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginTest {
    private WebDriver driver;
    private LoginPage loginPage;

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver(); // Selenium Manager resolves driver binary
        driver.manage().window().maximize();
        loginPage = new LoginPage(driver);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void shouldLoginWithValidCredentials() {
        loginPage.open("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
        loginPage.setUsername("Admin");
        loginPage.setPassword("admin123");

        loginPage.clickLogin();
        // Optionally add explicit wait/assertion here for a dashboard element or URL change
        try {
            Thread.sleep(6000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
