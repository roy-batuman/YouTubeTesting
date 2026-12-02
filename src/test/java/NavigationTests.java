import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class NavigationTests {

    WebDriver driver;
    WebDriverWait wait;
    WebDriverWait quickWait;

    String homeURL = "https://www.youtube.com/";

    By searchBox = By.name("search_query");

    By homeButton = By.cssSelector(
            "a[title='Home']");

    By shortsButton = By.cssSelector(
            "a[title='Shorts']");

    By historyButton = By.cssSelector(
            "a[title='History']");

    By menuButton = By.cssSelector(
            "ytd-masthead #guide-button button");

    By expandedSidebar = By.cssSelector(
            "ytd-guide-renderer");

    By collapsedSidebar = By.cssSelector(
            "ytd-mini-guide-renderer");

    @BeforeClass
    public void setup() {

        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // Allow additional time for initial webpage loading.
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Use shorter waits for ordinary interactions.
        quickWait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    @BeforeMethod
    public void openYouTube() {

        driver.get(homeURL);

        wait.until(ExpectedConditions.elementToBeClickable(
                searchBox));
    }

    // YouTube contains duplicate navigation elements for
    // expanded and collapsed sidebar layouts.
    // Locate the visible element before clicking.
    public WebElement findVisibleElement(By locator) {

        quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(locator));

        List<WebElement> elements = driver.findElements(locator);

        for (WebElement element : elements) {

            if (element.isDisplayed() && element.isEnabled()) {

                return element;
            }
        }

        Assert.fail("No visible element found: " + locator);

        return null;
    }

    // TC31: Verify navigation to the YouTube Home page.
    @Test(priority = 1)
    public void testHomeNavigation() throws InterruptedException {

        System.out.println("\nTC31: Testing Home navigation.");

        driver.get("https://www.youtube.com/@NASA");

        wait.until(ExpectedConditions.urlContains("@NASA"));

        WebElement home = findVisibleElement(homeButton);

        Thread.sleep(2000);

        home.click();

        wait.until(ExpectedConditions.urlToBe(homeURL));

        Thread.sleep(2000);

        String actualURL = driver.getCurrentUrl();

        Assert.assertEquals(actualURL, homeURL,
                "The YouTube Home page was not opened.");

        Assert.assertTrue(
                driver.findElement(searchBox).isDisplayed(),
                "The Home page search box was not displayed.");

        System.out.println("Expected URL: " + homeURL);
        System.out.println("Actual URL: " + actualURL);

        Thread.sleep(2000);

        System.out.println("TC31 PASSED: Home navigation successful.");
    }

    // TC32: Verify navigation to the YouTube Shorts page.
    @Test(priority = 2)
    public void testShortsNavigation() throws InterruptedException {

        System.out.println("\nTC32: Testing Shorts navigation.");

        WebElement shorts = findVisibleElement(shortsButton);

        Thread.sleep(2000);

        shorts.click();

        wait.until(ExpectedConditions.urlContains("/shorts"));

        Thread.sleep(2000);

        String actualURL = driver.getCurrentUrl();

        Assert.assertTrue(actualURL.contains("/shorts"),
                "The YouTube Shorts page was not opened.");

        System.out.println("Current URL: " + actualURL);
        System.out.println("Shorts page opened.");

        Thread.sleep(2000);

        System.out.println("TC32 PASSED: Shorts navigation successful.");
    }

    // TC33: Verify expanding and collapsing the sidebar.
    @Test(priority = 3)
    public void testSidebarToggle() throws InterruptedException {

        System.out.println("\nTC33: Testing sidebar toggle.");

        WebElement menu = quickWait.until(
                ExpectedConditions.elementToBeClickable(menuButton));

        // YouTube may remember the sidebar's previous state.
        // Ensure the sidebar is expanded before testing.
        if (!driver.findElements(collapsedSidebar).isEmpty()) {

            WebElement miniGuide =
                    driver.findElement(collapsedSidebar);

            if (miniGuide.isDisplayed()) {

                menu.click();
            }
        }

        quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        expandedSidebar));

        System.out.println("Sidebar initially expanded.");

        Thread.sleep(2000);

        menu.click();

        quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        collapsedSidebar));

        Assert.assertTrue(
                driver.findElement(collapsedSidebar).isDisplayed(),
                "The sidebar did not collapse.");

        System.out.println("Sidebar collapsed.");

        Thread.sleep(2000);

        menu.click();

        quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        expandedSidebar));

        quickWait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        collapsedSidebar));

        Assert.assertTrue(
                driver.findElement(expandedSidebar).isDisplayed(),
                "The sidebar did not expand.");

        System.out.println("Sidebar expanded.");

        Thread.sleep(2000);

        System.out.println("TC33 PASSED: Sidebar toggle successful.");
    }

    // TC34: Verify History access while signed out.
    @Test(priority = 4)
    public void testSignedOutHistory() throws InterruptedException {

        System.out.println("\nTC34: Testing signed-out History access.");

        WebElement history = findVisibleElement(historyButton);

        Thread.sleep(2000);

        history.click();

        wait.until(ExpectedConditions.urlContains("/feed/history"));

        Thread.sleep(2000);

        String actualURL = driver.getCurrentUrl();

        Assert.assertTrue(actualURL.contains("/feed/history"),
                "The History page was not opened.");

        // Verify that YouTube displays a sign-in option
        // within the History page content.
        By historySignIn = By.xpath(
                "//ytd-browse//a[contains(@href,'accounts.google.com')]");

        WebElement signIn = findVisibleElement(historySignIn);

        Assert.assertTrue(signIn.isDisplayed(),
                "The History sign-in option was not displayed.");

        System.out.println("Current URL: " + actualURL);
        System.out.println("History page opened.");
        System.out.println("Sign-in option displayed.");

        Thread.sleep(2000);

        System.out.println("TC34 PASSED: Signed-out History access verified.");
    }

    // TC35: Verify browser back navigation.
    @Test(priority = 5)
    public void testBackNavigation() throws InterruptedException {

        System.out.println("\nTC35: Testing browser back navigation.");

        String originalURL = driver.getCurrentUrl();

        WebElement shorts = findVisibleElement(shortsButton);

        Thread.sleep(2000);

        shorts.click();

        wait.until(ExpectedConditions.urlContains("/shorts"));

        String changedURL = driver.getCurrentUrl();

        Assert.assertNotEquals(changedURL, originalURL,
                "The browser did not navigate to another page.");

        System.out.println("Original URL: " + originalURL);
        System.out.println("Navigated URL: " + changedURL);

        Thread.sleep(2000);

        driver.navigate().back();

        wait.until(ExpectedConditions.urlToBe(originalURL));

        String restoredURL = driver.getCurrentUrl();

        Assert.assertEquals(restoredURL, originalURL,
                "The browser did not return to the original page.");

        System.out.println("Restored URL: " + restoredURL);

        Thread.sleep(2000);

        System.out.println("TC35 PASSED: Browser back navigation successful.");
    }

    @AfterClass
    public void teardown() {

        driver.quit();
    }
}