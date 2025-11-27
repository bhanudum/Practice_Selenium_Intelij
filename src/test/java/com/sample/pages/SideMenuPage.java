package com.sample.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class SideMenuPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Broaden locator: any element under nav/aside that has visible text
    private final By menuItems = By.xpath(
            "//nav//*[normalize-space(text())!=''] | //aside//*[normalize-space(text())!='']"
    );

    // Fallback locator to wait for a known menu label
    private final By adminLabel = By.xpath("//*[translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='admin']");

    public SideMenuPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        try {
            // wait for either menu items or the admin label to appear
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.presenceOfAllElementsLocatedBy(menuItems),
                    ExpectedConditions.presenceOfElementLocated(adminLabel)
            ));
        } catch (TimeoutException e) {
            System.out.println("WARN: Timed out waiting for side menu; will attempt to collect whatever is present.");
        }
    }

    private String normalize(String s) {
        return s == null ? "" : s.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    public List<String> getVisibleMenuTexts() {
        List<String> texts = new ArrayList<>();
        List<WebElement> els = driver.findElements(menuItems);
        for (WebElement el : els) {
            try {
                if (el.isDisplayed()) {
                    String t = el.getText();
                    if (t != null && !t.trim().isEmpty()) {
                        texts.add(normalize(t));
                    }
                }
            } catch (Exception ignored) {
                // continue with other elements
            }
        }
        // deduplicate while keeping order
        Set<String> dedup = new LinkedHashSet<>(texts);
        List<String> result = new ArrayList<>(dedup);
        System.out.println("DEBUG: Side menu items found: " + result);
        return result;
    }

    private boolean isLabelPresentAnywhere(String label) {
        // Build case-insensitive equality XPath for the normalized label
        String lower = label.trim().toLowerCase(Locale.ROOT);
        String eqXpath = "//*[translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='" + lower + "']";
        String placeholderXpath = "//*[translate(normalize-space(@placeholder), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='" + lower + "']";
        String ariaXpath = "//*[translate(normalize-space(@aria-label), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='" + lower + "']";
        String titleXpath = "//*[translate(normalize-space(@title), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='" + lower + "']";
        String altXpath = "//*[translate(normalize-space(@alt), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='" + lower + "']";
        String containsXpath = "//*[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '" + lower + "')]";
        // try equality on text
        try {
            List<WebElement> els = driver.findElements(By.xpath(eqXpath));
            for (WebElement el : els) {
                try {
                    if (el.isDisplayed() && normalize(el.getText()).equals(lower)) {
                        return true;
                    }
                } catch (Exception ignored) {}
            }
            // try placeholder, aria-label, title, alt
            els = driver.findElements(By.xpath(placeholderXpath));
            for (WebElement el : els) {
                try {
                    if (el.isDisplayed()) { return true; }
                } catch (Exception ignored) {}
            }
            els = driver.findElements(By.xpath(ariaXpath));
            for (WebElement el : els) {
                try {
                    if (el.isDisplayed()) { return true; }
                } catch (Exception ignored) {}
            }
            els = driver.findElements(By.xpath(titleXpath));
            for (WebElement el : els) {
                try {
                    if (el.isDisplayed()) { return true; }
                } catch (Exception ignored) {}
            }
            els = driver.findElements(By.xpath(altXpath));
            for (WebElement el : els) {
                try {
                    if (el.isDisplayed()) { return true; }
                } catch (Exception ignored) {}
            }
            // try contains fallback as last resort
            els = driver.findElements(By.xpath(containsXpath));
            for (WebElement el : els) {
                try {
                    if (el.isDisplayed()) { return true; }
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            // ignore and return false
        }
        return false;
    }

    public List<String> findMissingItems(List<String> expectedItems) {
        List<String> missing = new ArrayList<>();
        // debug actual collection
        List<String> actual = getVisibleMenuTexts();
        for (String exp : expectedItems) {
            String n = normalize(exp);
            boolean foundInCollected = actual.stream().anyMatch(a -> a.equals(n));
            boolean foundAnywhere = false;
            if (!foundInCollected) {
                // try a global search for the label in case menu markup doesn't live under nav/aside
                foundAnywhere = isLabelPresentAnywhere(exp);
            }
            if (!(foundInCollected || foundAnywhere)) {
                missing.add(exp);
            }
        }
        return missing;
    }
}
