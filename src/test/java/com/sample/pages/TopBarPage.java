package com.sample.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

public class TopBarPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public TopBarPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /**
     * Clicks the profile/name area (top-right) and then clicks the Logout entry.
     * Uses a few fallback locators to be robust across theme/markup variations.
     */
    public void logout() {
        // candidate locators for the profile/name dropdown
        List<By> profileLocators = Arrays.asList(
                By.cssSelector(".oxd-userdropdown-name"),
                By.cssSelector(".oxd-userdropdown") ,
                By.xpath("//header//button[.//p or .//span or .//img]"),
                By.xpath("//div[contains(@class,'user-dropdown') or contains(@class,'oxd-topbar-body-nav')]//button")
        );

        boolean opened = false;
        for (By loc : profileLocators) {
            try {
                List<WebElement> els = driver.findElements(loc);
                for (WebElement el : els) {
                    try {
                        if (el.isDisplayed()) {
                            wait.until(ExpectedConditions.elementToBeClickable(el));
                            el.click();
                            opened = true;
                            break;
                        }
                    } catch (Exception ignored) {}
                }
            } catch (Exception ignored) {}
            if (opened) break;
        }

        // If we didn't open the dropdown, try clicking by clickable area top-right
        if (!opened) {
            try {
                By fallback = By.xpath("//header//div[contains(@class,'oxd-topbar') or contains(@class,'topbar')]//button[1]");
                WebElement fb = driver.findElement(fallback);
                wait.until(ExpectedConditions.elementToBeClickable(fb));
                fb.click();
                opened = true;
            } catch (Exception ignored) {
                // continue to attempt logout search anyway
            }
        }

        // Now wait for the Logout element by text (case-insensitive) and click
        String logoutXpathEq = "//*[translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='logout']";
        String logoutXpathContains = "//*[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'logout')]";

        By[] logoutLocators = new By[] { By.xpath(logoutXpathEq), By.xpath(logoutXpathContains), By.xpath("//a[normalize-space()='Logout']"), By.xpath("//button[normalize-space()='Logout']") };

        // Wait up to 10s for any logout locator to be clickable
        for (By loc : logoutLocators) {
            try {
                wait.until(ExpectedConditions.elementToBeClickable(loc));
                WebElement logoutEl = driver.findElement(loc);
                if (logoutEl.isDisplayed()) {
                    // wait 3 seconds before clicking logout to give the UI a moment after dropdown opens
                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                    logoutEl.click();
                    return;
                }
            } catch (Exception ignored) {
                // try next locator
            }
        }

        // Final attempt: search and click without explicit wait
        for (By loc : logoutLocators) {
            try {
                List<WebElement> els = driver.findElements(loc);
                for (WebElement el : els) {
                    try {
                        if (el.isDisplayed()) {
                            // wait 3 seconds before clicking logout as a final precaution
                            try {
                                Thread.sleep(3000);
                            } catch (InterruptedException ie) {
                                Thread.currentThread().interrupt();
                            }
                            el.click();
                            return;
                        }
                    } catch (Exception ignored) {}
                }
            } catch (Exception ignored) {}
        }

        // If we reach here, logout element wasn't found or clickable; throw to fail fast
        throw new IllegalStateException("Logout button not found in topbar dropdown");
    }
}
