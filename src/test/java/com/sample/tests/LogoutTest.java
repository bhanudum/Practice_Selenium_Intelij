package com.sample.tests;

import com.sample.pages.LoginPage;
import com.sample.pages.TopBarPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LogoutTest {
    private WebDriver driver;
    private LoginPage loginPage;

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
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
    public void shouldLogoutSuccessfully() {
        loginPage.open("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
        loginPage.setUsername("Admin");
        loginPage.setPassword("admin123");
        loginPage.clickLogin();

        // small pause to let topbar render
        try { Thread.sleep(6000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        TopBarPage topbar = new TopBarPage(driver);
        topbar.logout();

        // Wait for login page: look for username input or login button
        org.openqa.selenium.support.ui.WebDriverWait shortWait = new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(10));
        boolean backOnLogin = false;
        try {
            shortWait.until(org.openqa.selenium.support.ui.ExpectedConditions.or(
                    org.openqa.selenium.support.ui.ExpectedConditions.presenceOfElementLocated(org.openqa.selenium.By.cssSelector("input[name='username'], input[type='text']")),
                    org.openqa.selenium.support.ui.ExpectedConditions.presenceOfElementLocated(org.openqa.selenium.By.cssSelector("button[type='submit'], input[type='submit']"))
            ));
            backOnLogin = true;
        } catch (Exception e) {
            backOnLogin = driver.getCurrentUrl().contains("/auth/login");
        }

        Assert.assertTrue(backOnLogin, "Expected to be back on login page after logout");
    }
}
