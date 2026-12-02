
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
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

public class VideoSettingsTests {

    WebDriver driver;
    WebDriverWait wait;
    WebDriverWait quickWait;
    JavascriptExecutor js;

    String videoURL =
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ";

    By video = By.cssSelector("video.html5-main-video");
    By player = By.id("movie_player");
    By advertisement = By.cssSelector("#movie_player.ad-showing");
    By settingsButton = By.cssSelector(".ytp-settings-button");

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

    // Wait for advertisements to finish or skip them when possible.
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

    // Focus the player before using YouTube keyboard shortcuts.
    public void pressKey(CharSequence key) {

        dismissPromotion();

        WebElement videoPlayer = driver.findElement(player);

        js.executeScript("arguments[0].focus();", videoPlayer);

        Actions actions = new Actions(driver);

        actions.sendKeys(key).perform();
    }

    // Move the mouse over the video to reveal the player controls.
    public void openSettings() {

        dismissPromotion();

        Actions actions = new Actions(driver);

        actions.moveToElement(driver.findElement(video)).perform();

        WebElement button = wait.until(
                ExpectedConditions.elementToBeClickable(settingsButton));

        button.click();
    }

    // Open a specific option in YouTube's settings menu.
    public void openMenu(String menuName) {

        openSettings();

        clickMenu(menuName);
    }

    public void clickMenu(String menuName) {

        By menu = By.xpath(
                "//div[contains(@class,'ytp-menuitem-label') " +
                        "and normalize-space()='" + menuName + "']");

        WebElement option = wait.until(
                ExpectedConditions.elementToBeClickable(menu));

        option.click();
    }

    // Close the settings menu if it is currently open.
    public void closeSettings() {

        By settingsPanel = By.cssSelector(".ytp-settings-menu");

        for (WebElement panel : driver.findElements(settingsPanel)) {

            if (panel.isDisplayed()) {

                driver.findElement(settingsButton).click();

                break;
            }
        }
    }

    // YouTube's updated playback speed menu uses preset buttons
    // instead of the traditional menu item labels.
    public void selectSpeed(String speed) {

        By speedButton = By.xpath(
                "//*[@id='movie_player']" +
                        "//*[contains(@class,'ytp-settings-menu')]" +
                        "//*[normalize-space(text())='" + speed + "']");

        WebElement option = wait.until(
                ExpectedConditions.elementToBeClickable(speedButton));

        option.click();
    }

    // Select a quality option from the displayed quality menu.
    public void selectOption(String optionName) {

        By option = By.xpath(
                "//div[contains(@class,'ytp-menuitem-label') " +
                        "and normalize-space()='" + optionName + "']");

        WebElement menuOption = wait.until(
                ExpectedConditions.elementToBeClickable(option));

        menuOption.click();
    }

    // Read the quality value displayed beside Quality
    // in the main settings menu.
    public String getSelectedQuality() {

        By qualityValue = By.xpath(
                "//div[contains(@class,'ytp-menuitem')]" +
                        "[div[contains(@class,'ytp-menuitem-label') " +
                        "and normalize-space()='Quality']]" +
                        "//div[contains(@class,'ytp-menuitem-content')]");

        WebElement selected = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        qualityValue));

        // Wait until YouTube displays a nonempty quality value.
        wait.until(d ->
                !d.findElement(qualityValue).getText().trim().isEmpty());

        return driver.findElement(qualityValue).getText().trim();
    }

    // Read HTML5 video properties to verify actual player behavior.
    public boolean isPaused() {

        return (Boolean) js.executeScript(
                "return arguments[0].paused;",
                driver.findElement(video));
    }

    public double getPlaybackSpeed() {

        return ((Number) js.executeScript(
                "return arguments[0].playbackRate;",
                driver.findElement(video))).doubleValue();
    }

    public double getVolume() {

        return ((Number) js.executeScript(
                "return arguments[0].volume;",
                driver.findElement(video))).doubleValue();
    }

    public boolean isMuted() {

        return (Boolean) js.executeScript(
                "return arguments[0].muted;",
                driver.findElement(video));
    }

    // Check whether the browser has entered video fullscreen mode.
    public boolean isFullscreen() {

        return (Boolean) js.executeScript(
                "return document.fullscreenElement !== null;");
    }

    // YouTube adds the theater attribute when theater mode is active.
    public boolean isTheaterMode() {

        return !driver.findElements(
                By.cssSelector("ytd-watch-flexy[theater]")).isEmpty();
    }

    // Ensure the test is checking the video rather than an advertisement.
    public void verifyContent() {

        Assert.assertTrue(
                driver.findElements(advertisement).isEmpty(),
                "An advertisement interrupted the test.");
    }

    // TC11: Verify changing and restoring playback speed.
    @Test(priority = 1)
    public void testPlaybackSpeed() throws InterruptedException {

        System.out.println("\nTC11: Testing playback speed.");

        openMenu("Playback speed");

        // Establish normal playback speed before testing.
        if (getPlaybackSpeed() != 1.0) {

            selectSpeed("1.0");

            wait.until(d -> getPlaybackSpeed() == 1.0);
        }

        double originalSpeed = getPlaybackSpeed();

        System.out.println("Original speed: " + originalSpeed);

        Thread.sleep(2000);

        selectSpeed("1.5");

        wait.until(d -> getPlaybackSpeed() == 1.5);

        Thread.sleep(2000);

        Assert.assertEquals(getPlaybackSpeed(), 1.5, 0.01,
                "Playback speed did not change.");

        System.out.println("Changed speed: " + getPlaybackSpeed());

        selectSpeed("1.0");

        wait.until(d -> getPlaybackSpeed() == originalSpeed);

        Thread.sleep(2000);

        Assert.assertEquals(getPlaybackSpeed(), originalSpeed, 0.01,
                "Playback speed was not restored.");

        System.out.println("Restored speed: " + getPlaybackSpeed());

        closeSettings();

        verifyContent();

        System.out.println("TC11 PASSED: Playback speed changed successfully.");
    }

    // TC12: Verify changing and restoring video quality.
    @Test(priority = 2)
    public void testVideoQuality() throws InterruptedException {

        System.out.println("\nTC12: Testing video quality.");

        openSettings();

        String originalQuality = getSelectedQuality();

        System.out.println("Original quality: " + originalQuality);

        Thread.sleep(2000);

        String targetQuality = "480p";

        if (originalQuality.contains("480p")
                && !originalQuality.contains("Auto")) {

            targetQuality = "360p";
        }

        clickMenu("Quality");

        selectOption(targetQuality);

        // Reopen the main settings menu to verify the new quality.
        closeSettings();

        openSettings();

        String expectedQuality = targetQuality;

        wait.until(d ->
                getSelectedQuality().contains(expectedQuality)
                        && !getSelectedQuality().contains("Auto"));

        Thread.sleep(2000);

        String changedQuality = getSelectedQuality();

        Assert.assertTrue(changedQuality.contains(targetQuality),
                "Video quality did not change.");

        Assert.assertFalse(changedQuality.contains("Auto"),
                "Manual quality was not selected.");

        System.out.println("Changed quality: " + changedQuality);

        clickMenu("Quality");

        if (originalQuality.contains("Auto")) {

            By autoOption = By.xpath(
                    "//div[contains(@class,'ytp-menuitem-label') " +
                            "and contains(normalize-space(),'Auto')]");

            WebElement option = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            autoOption));

            // Auto may be below the visible portion of the quality menu.
            js.executeScript(
                    "arguments[0].scrollIntoView({block:'nearest'});",
                    option);

            wait.until(ExpectedConditions.elementToBeClickable(
                    autoOption)).click();

        } else {

            selectOption(originalQuality);
        }

        closeSettings();

        openSettings();

        wait.until(d -> {

            String quality = getSelectedQuality();

            if (originalQuality.contains("Auto")) {

                return quality.contains("Auto");
            }

            return quality.equals(originalQuality);
        });

        Thread.sleep(2000);

        String restoredQuality = getSelectedQuality();

        if (originalQuality.contains("Auto")) {

            Assert.assertTrue(restoredQuality.contains("Auto"),
                    "Automatic quality was not restored.");

        } else {

            Assert.assertEquals(restoredQuality, originalQuality,
                    "Original quality was not restored.");
        }

        System.out.println("Restored quality: " + restoredQuality);

        closeSettings();

        verifyContent();

        System.out.println("TC12 PASSED: Video quality changed successfully.");
    }

    // TC13: Verify decreasing and restoring video volume.
    @Test(priority = 3)
    public void testVolumeAdjustment() throws InterruptedException {

        System.out.println("\nTC13: Testing volume adjustment.");

        if (isMuted()) {

            pressKey("m");

            quickWait.until(d -> !isMuted());
        }

        // Ensure there is enough volume to demonstrate a decrease.
        while (getVolume() < 0.5) {

            double previousVolume = getVolume();

            pressKey(Keys.ARROW_UP);

            quickWait.until(d -> getVolume() > previousVolume);
        }

        double originalVolume = getVolume();

        Thread.sleep(2000);

        for (int i = 0; i < 4; i++) {

            pressKey(Keys.ARROW_DOWN);
        }

        quickWait.until(d -> getVolume() < originalVolume);

        Thread.sleep(2000);

        double changedVolume = getVolume();

        Assert.assertTrue(changedVolume < originalVolume,
                "Video volume did not decrease.");

        System.out.println("Original volume: " +
                Math.round(originalVolume * 100) + "%");

        System.out.println("Changed volume: " +
                Math.round(changedVolume * 100) + "%");

        for (int i = 0; i < 4; i++) {

            pressKey(Keys.ARROW_UP);
        }

        quickWait.until(d ->
                Math.abs(getVolume() - originalVolume) <= 0.01);

        Thread.sleep(2000);

        Assert.assertEquals(getVolume(), originalVolume, 0.01,
                "Original volume was not restored.");

        System.out.println("Restored volume: " +
                Math.round(getVolume() * 100) + "%");

        verifyContent();

        System.out.println("TC13 PASSED: Volume adjustment successful.");
    }

    // TC14: Verify entering and exiting fullscreen mode.
    @Test(priority = 4)
    public void testFullscreen() throws InterruptedException {

        System.out.println("\nTC14: Testing fullscreen mode.");

        Assert.assertFalse(isFullscreen(),
                "The video is already in fullscreen mode.");

        Thread.sleep(2000);

        pressKey("f");

        wait.until(d -> isFullscreen());

        System.out.println("Fullscreen enabled.");

        Thread.sleep(2000);

        Assert.assertTrue(isFullscreen(),
                "Fullscreen mode was not enabled.");

        pressKey("f");

        wait.until(d -> !isFullscreen());

        System.out.println("Fullscreen disabled.");

        Thread.sleep(2000);

        Assert.assertFalse(isFullscreen(),
                "Fullscreen mode was not disabled.");

        verifyContent();

        System.out.println("TC14 PASSED: Fullscreen mode successful.");
    }

    // TC15: Verify entering and exiting theater mode.
    @Test(priority = 5)
    public void testTheaterMode() throws InterruptedException {

        System.out.println("\nTC15: Testing theater mode.");

        // Ensure the video starts in the default viewing mode.
        if (isTheaterMode()) {

            pressKey("t");

            wait.until(d -> !isTheaterMode());
        }

        Thread.sleep(2000);

        pressKey("t");

        wait.until(d -> isTheaterMode());

        System.out.println("Theater mode enabled.");

        Thread.sleep(2000);

        Assert.assertTrue(isTheaterMode(),
                "Theater mode was not enabled.");

        pressKey("t");

        wait.until(d -> !isTheaterMode());

        System.out.println("Theater mode disabled.");

        Thread.sleep(2000);

        Assert.assertFalse(isTheaterMode(),
                "Theater mode was not disabled.");

        verifyContent();

        System.out.println("TC15 PASSED: Theater mode successful.");
    }

    @AfterClass(alwaysRun = true)
    public void teardown() {

        if (driver != null) {

            driver.quit();
        }
    }
}
