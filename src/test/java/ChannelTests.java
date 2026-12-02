
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class ChannelTests {

    WebDriver driver;
    WebDriverWait wait;
    WebDriverWait quickWait;

    String channelURL = "https://www.youtube.com/@NASA";

    By channelName = By.cssSelector(
            "yt-page-header-renderer h1");

    By descriptionButton = By.cssSelector(
            "yt-description-preview-view-model");

    By channelDescription = By.id("description-container");

    By videosTab = By.xpath(
            "//*[@role='tab' and normalize-space(.)='Videos']");

    By playlistsTab = By.xpath(
            "//*[@role='tab' and normalize-space(.)='Playlists']");

    By shortsTab = By.xpath(
            "//*[@role='tab' and normalize-space(.)='Shorts']");

    @BeforeClass
    public void setup() {

        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // Allow additional time for initial webpage loading.
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Use shorter waits for ordinary webpage interactions.
        quickWait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    @BeforeMethod
    public void openYouTube() {

        driver.get("https://www.youtube.com/");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.name("search_query")));
    }

    // Open the NASA channel before testing its features.
    public void openChannel() {

        driver.get(channelURL);

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                channelName));
    }

    // TC21: Verify navigation to the NASA channel.
    @Test(priority = 1)
    public void testOpenChannel() throws InterruptedException {

        System.out.println("\nTC21: Testing channel navigation.");

        Thread.sleep(2000);

        openChannel();

        Thread.sleep(2000);

        String actualName = driver.findElement(channelName).getText();

        String actualURL = driver.getCurrentUrl();

        Assert.assertEquals(actualName, "NASA",
                "The incorrect channel was displayed.");

        Assert.assertTrue(actualURL.contains("/@NASA"),
                "The incorrect channel URL was opened.");

        System.out.println("Expected channel: NASA");
        System.out.println("Actual channel: " + actualName);
        System.out.println("Channel URL: " + actualURL);

        Thread.sleep(2000);

        System.out.println("TC21 PASSED: Channel opened successfully.");
    }

    // TC22: Verify that the channel description can be viewed.
    @Test(priority = 2)
    public void testChannelDescription() throws InterruptedException {

        System.out.println("\nTC22: Testing channel description.");

        openChannel();

        WebElement description = quickWait.until(
                ExpectedConditions.elementToBeClickable(
                        descriptionButton));

        Thread.sleep(2000);

        description.click();

        WebElement about = quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        channelDescription));

        Thread.sleep(2000);

        String descriptionText = about.getText();

        Assert.assertTrue(descriptionText.trim().length() > 0,
                "The channel description is empty.");

        System.out.println("Channel description: " + descriptionText);

        // Close the channel information popup using Escape.
        Actions actions = new Actions(driver);

        actions.sendKeys(Keys.ESCAPE).perform();

        quickWait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        channelDescription));

        Thread.sleep(2000);

        System.out.println("Channel information closed.");

        System.out.println("TC22 PASSED: Channel description verified.");
    }

    // TC23: Verify navigation to the channel's Videos tab.
    @Test(priority = 3)
    public void testVideosTab() throws InterruptedException {

        System.out.println("\nTC23: Testing channel Videos tab.");

        openChannel();

        WebElement videos = quickWait.until(
                ExpectedConditions.elementToBeClickable(videosTab));

        Thread.sleep(2000);

        videos.click();

        quickWait.until(ExpectedConditions.urlContains("/videos"));

        By videoItems = By.cssSelector(
                "ytd-rich-grid-renderer ytd-rich-item-renderer");

        quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        videoItems));

        Thread.sleep(2000);

        List<WebElement> results = driver.findElements(videoItems);

        Assert.assertTrue(driver.getCurrentUrl().contains("/videos"),
                "The Videos tab was not opened.");

        Assert.assertTrue(results.size() > 0,
                "No channel videos were displayed.");

        System.out.println("Current URL: " + driver.getCurrentUrl());
        System.out.println("Video items found: " + results.size());

        Thread.sleep(2000);

        System.out.println("TC23 PASSED: Videos tab opened successfully.");
    }

    // TC24: Verify navigation to the channel's Playlists tab.
    @Test(priority = 4)
    public void testPlaylistsTab() throws InterruptedException {

        System.out.println("\nTC24: Testing channel Playlists tab.");

        openChannel();

        WebElement playlists = quickWait.until(
                ExpectedConditions.elementToBeClickable(playlistsTab));

        Thread.sleep(2000);

        playlists.click();

        quickWait.until(ExpectedConditions.urlContains("/playlists"));

        By playlistItems = By.cssSelector(
                "ytd-grid-playlist-renderer, yt-lockup-view-model");

        quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        playlistItems));

        Thread.sleep(2000);

        List<WebElement> results = driver.findElements(playlistItems);

        Assert.assertTrue(
                driver.getCurrentUrl().contains("/playlists"),
                "The Playlists tab was not opened.");

        Assert.assertTrue(results.size() > 0,
                "No channel playlists were displayed.");

        System.out.println("Current URL: " + driver.getCurrentUrl());
        System.out.println("Playlist items found: " + results.size());

        Thread.sleep(2000);

        System.out.println("TC24 PASSED: Playlists tab opened successfully.");
    }

    // TC25: Verify navigation to the channel's Shorts tab.
    @Test(priority = 5)
    public void testShortsTab() throws InterruptedException {

        System.out.println("\nTC25: Testing channel Shorts tab.");

        openChannel();

        WebElement shorts = quickWait.until(
                ExpectedConditions.elementToBeClickable(shortsTab));

        Thread.sleep(2000);

        shorts.click();

        quickWait.until(ExpectedConditions.urlContains("/shorts"));

        By shortsItems = By.cssSelector(
                "ytd-rich-grid-renderer a[href^='/shorts/']");

        quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        shortsItems));

        Thread.sleep(2000);

        List<WebElement> results = driver.findElements(shortsItems);

        Assert.assertTrue(driver.getCurrentUrl().contains("/shorts"),
                "The Shorts tab was not opened.");

        Assert.assertTrue(results.size() > 0,
                "No channel Shorts were displayed.");

        System.out.println("Current URL: " + driver.getCurrentUrl());
        System.out.println("Shorts links found: " + results.size());

        Thread.sleep(2000);

        System.out.println("TC25 PASSED: Shorts tab opened successfully.");
    }

    @AfterClass
    public void teardown() {

        driver.quit();
    }
}
