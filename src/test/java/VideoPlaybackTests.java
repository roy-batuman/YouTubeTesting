
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;

public class VideoPlaybackTests {

    WebDriver driver;
    WebDriverWait wait;
    WebDriverWait quickWait;
    JavascriptExecutor js;

    String videoURL =
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ";

    By video = By.cssSelector("video.html5-main-video");
    By player = By.id("movie_player");
    By advertisement = By.cssSelector("#movie_player.ad-showing");

    @BeforeClass
    public void setup() {

        driver = new ChromeDriver();
        driver.manage().window().maximize();

        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        quickWait = new WebDriverWait(driver, Duration.ofSeconds(5));

        js = (JavascriptExecutor) driver;
    }

    @BeforeMethod(alwaysRun = true)
    public void openVideo() {

        driver.get(videoURL);

        wait.until(ExpectedConditions.presenceOfElementLocated(video));

        dismissPromotion();
        waitForAdvertisement();
        dismissPromotion();

        // YouTube may not automatically start playback.
        if (isPaused()) {
            pressKey("k");
        }

        wait.until(d -> !isPaused());
    }

    // YouTube may display advertisements before the actual video.
    // Wait for them to finish or click the Skip button when available.
    public void waitForAdvertisement() {

        WebDriverWait adWait =
                new WebDriverWait(driver, Duration.ofSeconds(90));

        adWait.until(d -> {

            for (WebElement skip : driver.findElements(
                    By.cssSelector(".ytp-skip-ad-button, " +
                            ".ytp-ad-skip-button-modern"))) {

                if (skip.isDisplayed() && skip.isEnabled()) {

                    try {
                        skip.click();
                    } catch (WebDriverException e) {
                        // Retry if the advertisement changes.
                    }

                    break;
                }
            }

            return driver.findElements(advertisement).isEmpty()
                    && Boolean.TRUE.equals(js.executeScript(
                    "return arguments[0].readyState >= 2;",
                    driver.findElement(video)));
        });
    }

    // Dismiss YouTube promotions that may block player controls.
    public void dismissPromotion() {

        By dismissButton = By.cssSelector(
                "yt-mealbar-promo-renderer #dismiss-button, " +
                        "yt-mealbar-promo-renderer button[aria-label='Dismiss'], " +
                        "yt-mealbar-promo-renderer button[aria-label='Close']");

        for (WebElement button : driver.findElements(dismissButton)) {

            try {

                if (button.isDisplayed() && button.isEnabled()) {

                    button.click();

                    System.out.println("Promotion dismissed.");

                    break;
                }

            } catch (WebDriverException e) {
                // Continue if the promotion disappears.
            }
        }
    }

    // Use YouTube keyboard shortcuts because promotional pop-ups
    // can interfere with clicking the video player buttons.
    public void pressKey(String key) {

        dismissPromotion();

        WebElement videoPlayer = driver.findElement(player);

        // Focus the player so keyboard input reaches the video.
        js.executeScript("arguments[0].focus();", videoPlayer);

        Actions actions = new Actions(driver);

        actions.sendKeys(key).perform();
    }

    // Read the HTML5 video state to verify pause and resume.
    public boolean isPaused() {

        return (Boolean) js.executeScript(
                "return arguments[0].paused;",
                driver.findElement(video));
    }

    // Read the HTML5 video state to verify mute and unmute.
    public boolean isMuted() {

        return (Boolean) js.executeScript(
                "return arguments[0].muted;",
                driver.findElement(video));
    }

    // Read the playback timestamp to verify playback and seeking.
    public double getCurrentTime() {

        return ((Number) js.executeScript(
                "return arguments[0].currentTime;",
                driver.findElement(video))).doubleValue();
    }

    // Ensure the test is checking the actual video, not an advertisement.
    public void verifyContent() {

        Assert.assertTrue(
                driver.findElements(advertisement).isEmpty(),
                "An advertisement interrupted the test.");
    }

    // TC06: Verify that the video plays successfully.
    @Test(priority = 1)
    public void testVideoPlayback() throws InterruptedException {

        System.out.println("\nTC06: Testing video playback.");

        Thread.sleep(2000);

        double startTime = getCurrentTime();

        Thread.sleep(2000);

        double endTime = getCurrentTime();

        Assert.assertFalse(isPaused(),
                "The video is not playing.");

        Assert.assertTrue(endTime > startTime,
                "The playback timestamp did not advance.");

        System.out.println("Starting time: " + startTime);
        System.out.println("Current time: " + endTime);

        Thread.sleep(2000);

        verifyContent();

        System.out.println("TC06 PASSED: Video playback successful.");
    }

    // TC07: Verify that the video can be paused.
    @Test(priority = 2)
    public void testPauseVideo() throws InterruptedException {

        System.out.println("\nTC07: Testing video pause.");

        Thread.sleep(2000);

        pressKey("k");

        quickWait.until(d -> isPaused());

        double pausedTime = getCurrentTime();

        System.out.println("Video paused.");

        Thread.sleep(2000);

        Assert.assertTrue(isPaused(),
                "The video did not pause.");

        Assert.assertEquals(getCurrentTime(), pausedTime, 0.2,
                "Playback continued while paused.");

        Thread.sleep(2000);

        Assert.assertTrue(isPaused(),
                "The video did not remain paused.");

        Assert.assertEquals(getCurrentTime(), pausedTime, 0.2,
                "The timestamp changed while paused.");

        verifyContent();

        System.out.println("TC07 PASSED: Video paused successfully.");
    }

    // TC08: Verify that a paused video can resume playback.
    @Test(priority = 3)
    public void testResumeVideo() throws InterruptedException {

        System.out.println("\nTC08: Testing video resume.");

        Thread.sleep(2000);

        pressKey("k");

        quickWait.until(d -> isPaused());

        System.out.println("Video paused.");

        Thread.sleep(2000);

        double pausedTime = getCurrentTime();

        pressKey("k");

        quickWait.until(d -> !isPaused());

        System.out.println("Video resumed.");

        Thread.sleep(2000);

        Assert.assertFalse(isPaused(),
                "The video did not resume.");

        Assert.assertTrue(getCurrentTime() > pausedTime,
                "The playback timestamp did not advance.");

        verifyContent();

        System.out.println("TC08 PASSED: Video resumed successfully.");
    }

    // TC09: Verify that the video can skip forward 10 seconds.
    @Test(priority = 4)
    public void testSeekVideo() throws InterruptedException {

        System.out.println("\nTC09: Testing video seek.");

        Thread.sleep(2000);

        // Pause playback to measure the exact 10-second jump
        // without normal playback affecting the timestamp.
        pressKey("k");

        quickWait.until(d -> isPaused());

        double originalTime = getCurrentTime();

        pressKey("l");

        // Wait for YouTube to finish seeking to the new timestamp.
        quickWait.until(d ->
                Math.abs(getCurrentTime() - (originalTime + 10)) <= 1.0);

        double newTime = getCurrentTime();

        Assert.assertEquals(newTime, originalTime + 10, 1.0,
                "The video did not skip forward correctly.");

        System.out.println("Original time: " + originalTime);
        System.out.println("New time: " + newTime);
        System.out.println("Skipped forward 10 seconds.");

        Thread.sleep(2000);

        pressKey("k");

        quickWait.until(d -> !isPaused());

        Thread.sleep(2000);

        verifyContent();

        System.out.println("TC09 PASSED: Video seek successful.");
    }

    // TC10: Verify that the video can be muted and unmuted.
    @Test(priority = 5)
    public void testMuteAndUnmute() throws InterruptedException {

        System.out.println("\nTC10: Testing mute and unmute.");

        // Ensure the video starts with audio enabled.
        if (isMuted()) {

            pressKey("m");

            quickWait.until(d -> !isMuted());
        }

        Thread.sleep(2000);

        pressKey("m");

        quickWait.until(d -> isMuted());

        System.out.println("Video muted.");

        Thread.sleep(2000);

        Assert.assertTrue(isMuted(),
                "The video was not muted.");

        pressKey("m");

        quickWait.until(d -> !isMuted());

        System.out.println("Video unmuted.");

        Thread.sleep(2000);

        Assert.assertFalse(isMuted(),
                "The video was not unmuted.");

        verifyContent();

        System.out.println("TC10 PASSED: Mute and unmute successful.");
    }

    @AfterClass(alwaysRun = true)
    public void teardown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
