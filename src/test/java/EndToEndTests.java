
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class EndToEndTests {

    WebDriver driver;
    WebDriverWait wait;
    WebDriverWait quickWait;

    String homeURL = "https://www.youtube.com/";

    String videoURL =
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ";

    String videoTitle =
            "Rick Astley - Never Gonna Give You Up";

    By searchBox = By.name("search_query");

    By videoResult = By.cssSelector(
            "a#video-title[href*='dQw4w9WgXcQ']");

    By channelResult = By.cssSelector(
            "ytd-channel-renderer a[href='/@NASA'], " +
                    "ytd-channel-renderer a[href='https://www.youtube.com/@NASA'], " +
                    "a[href='/@NASA'], " +
                    "a[href='https://www.youtube.com/@NASA']");

    By watchTitle = By.cssSelector(
            "ytd-watch-metadata h1");

    By videoPlayer = By.cssSelector(
            "video.html5-main-video");

    By player = By.id("movie_player");

    By advertisement = By.cssSelector(
            "#movie_player.ad-showing");

    By settingsButton = By.cssSelector(
            "#movie_player .ytp-settings-button");

    By shareButton = By.xpath(
            "//ytd-watch-metadata//button[@aria-label='Share']");

    By shareURL = By.id("share-url");

    By homeLogo = By.cssSelector(
            "ytd-masthead a#logo");

    // Start a fresh browser for every test.
    @BeforeMethod
    public void setup() {

        driver = new ChromeDriver();
        driver.manage().window().maximize();

        wait = new WebDriverWait(
                driver, Duration.ofSeconds(20));

        quickWait = new WebDriverWait(
                driver, Duration.ofSeconds(5));
    }

    // Open YouTube Home only when required.
    public void openHome() {

        driver.get(homeURL);

        wait.until(ExpectedConditions.elementToBeClickable(
                searchBox));
    }

    // Wait for a visible and enabled matching element.
    // YouTube may contain multiple matching elements.
    public WebElement findVisibleElement(By locator) {

        return wait.until(d -> {

            List<WebElement> elements =
                    driver.findElements(locator);

            for (WebElement element : elements) {

                try {

                    if (element.isDisplayed() &&
                            element.isEnabled()) {

                        return element;
                    }

                } catch (StaleElementReferenceException e) {

                    // Retry if YouTube updates the element.
                }
            }

            return null;
        });
    }

    // Search using YouTube's search field.
    public void searchYouTube(String keyword) {

        WebElement search = wait.until(
                ExpectedConditions.elementToBeClickable(
                        searchBox));

        search.clear();
        search.sendKeys(keyword);
        search.sendKeys(Keys.ENTER);

        wait.until(ExpectedConditions.urlContains(
                "results?search_query="));

        System.out.println("Search keyword: " + keyword);
    }

    // Open the expected video from the search results.
    public void openSearchResultVideo() {

        WebElement result =
                findVisibleElement(videoResult);

        result.click();

        wait.until(ExpectedConditions.urlContains(
                "watch?v=dQw4w9WgXcQ"));

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                watchTitle));

        System.out.println("Selected video opened.");
    }

    // Verify that the correct video was opened.
    public void verifyVideoTitle() {

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                watchTitle, videoTitle));

        String actualTitle =
                driver.findElement(watchTitle).getText();

        Assert.assertTrue(actualTitle.contains(videoTitle),
                "The expected video was not opened.");

        System.out.println("Expected title: " + videoTitle);
        System.out.println("Actual title: " + actualTitle);
    }

    // Read the current HTML5 video playback time.
    public double getPlaybackTime() {

        WebElement video = driver.findElement(videoPlayer);

        JavascriptExecutor js = (JavascriptExecutor) driver;

        Number time = (Number) js.executeScript(
                "return arguments[0].currentTime;", video);

        return time.doubleValue();
    }

    // Read the actual HTML5 video playback speed.
    public double getPlaybackSpeed() {

        WebElement video = driver.findElement(videoPlayer);

        JavascriptExecutor js = (JavascriptExecutor) driver;

        Number speed = (Number) js.executeScript(
                "return arguments[0].playbackRate;", video);

        return speed.doubleValue();
    }

    // Wait for advertisements to finish or skip them
    // when YouTube provides a Skip button.
    public void waitForAdvertisement() {

        long startTime = System.currentTimeMillis();

        System.out.println("Checking advertisement and video readiness.");

        JavascriptExecutor js = (JavascriptExecutor) driver;

        WebDriverWait adWait = new WebDriverWait(
                driver, Duration.ofSeconds(90));

        adWait.until(d -> {

            for (WebElement skip : driver.findElements(
                    By.cssSelector(".ytp-skip-ad-button, " +
                            ".ytp-ad-skip-button-modern"))) {

                try {

                    if (skip.isDisplayed() && skip.isEnabled()) {

                        skip.click();

                        System.out.println("Advertisement skipped.");

                        break;
                    }

                } catch (WebDriverException e) {

                    // Retry if the advertisement changes.
                }
            }

            try {

                return driver.findElements(advertisement).isEmpty()
                        && Boolean.TRUE.equals(js.executeScript(
                        "return arguments[0].readyState >= 2;",
                        driver.findElement(videoPlayer)));

            } catch (org.openqa.selenium.NoSuchElementException |
                     StaleElementReferenceException e) {

                return false;
            }
        });

        double elapsed =
                (System.currentTimeMillis() - startTime) / 1000.0;

        System.out.println("Advertisement and readiness wait: "
                + elapsed + " seconds.");
    }

    // Dismiss YouTube promotions that may block controls.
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

    // Check whether the video is paused.
    public boolean isPaused() {

        JavascriptExecutor js = (JavascriptExecutor) driver;

        return (Boolean) js.executeScript(
                "return arguments[0].paused;",
                driver.findElement(videoPlayer));
    }

    // Focus the player before using keyboard shortcuts.
    public void pressKey(CharSequence key) {

        dismissPromotion();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        WebElement video = driver.findElement(player);

        js.executeScript("arguments[0].focus();", video);

        Actions actions = new Actions(driver);

        actions.sendKeys(key).perform();
    }

    // Wait for actual video playback instead of advertisement playback.
    public void waitForPlayback() {

        wait.until(ExpectedConditions.presenceOfElementLocated(
                videoPlayer));

        dismissPromotion();

        waitForAdvertisement();

        dismissPromotion();

        // YouTube may not automatically start playback.
        if (isPaused()) {

            pressKey("k");
        }

        wait.until(ExpectedConditions.jsReturnsValue(
                "var video = document.querySelector(" +
                        "'video.html5-main-video');" +
                        "return video && !video.paused && " +
                        "video.readyState >= 2 ? true : null;"));

        verifyContent();

        System.out.println("Video playback started.");
    }

    // Reveal and open YouTube's player settings.
    public void openSettings() {

        wait.until(d -> {

            dismissPromotion();

            try {

                WebElement video =
                        driver.findElement(videoPlayer);

                Actions actions = new Actions(driver);

                actions.moveToElement(video)
                        .moveByOffset(5, 0)
                        .perform();

                List<WebElement> buttons =
                        driver.findElements(settingsButton);

                for (WebElement button : buttons) {

                    if (button.isDisplayed() &&
                            button.isEnabled()) {

                        button.click();

                        System.out.println("Settings button clicked.");

                        return true;
                    }
                }

            } catch (StaleElementReferenceException |
                     org.openqa.selenium.ElementNotInteractableException |
                     org.openqa.selenium.NoSuchElementException e) {

                // Retry if YouTube updates its controls.
            }

            return false;
        });

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#movie_player .ytp-settings-menu")));

        System.out.println("Settings menu opened.");
    }

    // Open a specific option in YouTube's settings menu.
    public void openMenu(String menuName) {

        openSettings();

        clickMenu(menuName);
    }

    public void clickMenu(String menuName) {

        By menu = By.xpath(
                "//*[@id='movie_player']" +
                        "//div[contains(@class,'ytp-menuitem-label') " +
                        "and normalize-space()='" + menuName + "']");

        WebElement option = wait.until(
                ExpectedConditions.elementToBeClickable(menu));

        option.click();
    }

    // Select a playback speed using YouTube's preset buttons.
    public void selectSpeed(String speed) {

        By speedButton = By.xpath(
                "//*[@id='movie_player']" +
                        "//*[contains(@class,'ytp-settings-menu')]" +
                        "//*[normalize-space(text())='" + speed + "']");

        WebElement option = wait.until(
                ExpectedConditions.elementToBeClickable(speedButton));

        option.click();
    }

    // Close the settings menu if it is currently open.
    public void closeSettings() {

        By settingsPanel = By.cssSelector(
                "#movie_player .ytp-settings-menu");

        for (WebElement panel : driver.findElements(settingsPanel)) {

            if (panel.isDisplayed()) {

                WebElement button =
                        findVisibleElement(settingsButton);

                button.click();

                break;
            }
        }

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                settingsPanel));
    }

    // Ensure the test is checking the video, not an advertisement.
    public void verifyContent() {

        Assert.assertTrue(
                driver.findElements(advertisement).isEmpty(),
                "An advertisement interrupted the test.");
    }

    // TC36: Verify searching, opening and playing a video.
    @Test(priority = 1)
    public void testSearchAndWatch() throws InterruptedException {

        System.out.println("\nTC36: Testing search and watch workflow.");

        openHome();

        Thread.sleep(2000);

        searchYouTube("Never Gonna Give You Up");

        findVisibleElement(videoResult);

        Thread.sleep(2000);

        openSearchResultVideo();

        verifyVideoTitle();

        waitForPlayback();

        double initialTime = getPlaybackTime();

        Thread.sleep(2000);

        double currentTime = getPlaybackTime();

        verifyContent();

        Assert.assertTrue(currentTime > initialTime,
                "The video playback did not progress.");

        System.out.println("Initial playback time: " + initialTime);
        System.out.println("Current playback time: " + currentTime);

        System.out.println("TC36 PASSED: Search and watch workflow successful.");
    }

    // TC37: Verify searching for and opening a channel.
    @Test(priority = 2)
    public void testSearchAndOpenChannel() throws InterruptedException {

        System.out.println("\nTC37: Testing search and channel workflow.");

        openHome();

        Thread.sleep(2000);

        searchYouTube("NASA");

        WebElement channel;

        try {

            channel = findVisibleElement(channelResult);

        } catch (org.openqa.selenium.TimeoutException e) {

            // YouTube search results may vary.
            // Use a more specific search if necessary.
            System.out.println("NASA channel not found in initial results.");
            System.out.println("Searching using the NASA channel handle.");

            searchYouTube("@NASA");

            channel = findVisibleElement(channelResult);
        }

        Thread.sleep(2000);

        channel.click();

        wait.until(ExpectedConditions.urlContains("@NASA"));

        By channelName = By.xpath(
                "//yt-dynamic-text-view-model//span" +
                        "[normalize-space()='NASA']");

        WebElement name = findVisibleElement(channelName);

        Assert.assertEquals(name.getText().trim(), "NASA",
                "The expected NASA channel was not opened.");

        Assert.assertTrue(
                driver.getCurrentUrl().contains("@NASA"),
                "The channel URL is incorrect.");

        System.out.println("Channel name: " + name.getText());
        System.out.println("Channel URL: " + driver.getCurrentUrl());

        Thread.sleep(2000);

        System.out.println("TC37 PASSED: Search and channel workflow successful.");
    }

    // TC38: Verify opening a video and changing playback speed.
    @Test(priority = 3)
    public void testWatchAndChangeSettings()
            throws InterruptedException {

        System.out.println("\nTC38: Testing watch and settings workflow.");

        long startTime = System.currentTimeMillis();

        driver.get(videoURL);

        verifyVideoTitle();

        waitForPlayback();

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

        double elapsed =
                (System.currentTimeMillis() - startTime) / 1000.0;

        System.out.println("TC38 workflow duration: "
                + elapsed + " seconds.");

        System.out.println("TC38 PASSED: Watch and settings workflow successful.");
    }

    // TC39: Verify opening a video and generating a share link.
    @Test(priority = 4)
    public void testWatchAndShare() throws InterruptedException {

        System.out.println("\nTC39: Testing watch and share workflow.");

        driver.get(videoURL);

        verifyVideoTitle();

        dismissPromotion();

        WebElement share = findVisibleElement(shareButton);

        Actions actions = new Actions(driver);

        actions.scrollToElement(share).perform();

        Thread.sleep(2000);

        share.click();

        WebElement link = quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(shareURL));

        System.out.println("Share dialog opened.");

        Thread.sleep(2000);

        String actualLink = link.getAttribute("value");

        String expectedLink = "https://youtu.be/dQw4w9WgXcQ";

        Assert.assertTrue(
                actualLink != null &&
                        (actualLink.equals(expectedLink) ||
                                actualLink.startsWith(expectedLink + "?")),
                "The generated share link is incorrect.");

        System.out.println("Expected share URL: " + expectedLink);
        System.out.println("Actual share URL: " + actualLink);

        Assert.assertTrue(link.isDisplayed(),
                "The generated share link is not displayed.");

        Thread.sleep(2000);

        // Browser cleanup is handled by the existing @AfterMethod.
        System.out.println("TC39 PASSED: Watch and share workflow successful.");
    }

    // TC40: Verify searching, watching and returning Home.
    @Test(priority = 5)
    public void testCompleteNavigationWorkflow()
            throws InterruptedException {

        System.out.println("\nTC40: Testing complete navigation workflow.");

        openHome();

        Thread.sleep(2000);

        searchYouTube("Never Gonna Give You Up");

        openSearchResultVideo();

        verifyVideoTitle();

        waitForPlayback();

        String watchURL = driver.getCurrentUrl();

        Assert.assertTrue(watchURL.contains("watch?v=dQw4w9WgXcQ"),
                "The expected video watch page was not opened.");

        System.out.println("Video URL: " + watchURL);

        double initialTime = getPlaybackTime();

        Thread.sleep(2000);

        double currentTime = getPlaybackTime();

        verifyContent();

        Assert.assertTrue(currentTime > initialTime,
                "The video playback did not progress.");

        System.out.println("Video playback verified.");

        WebElement home = findVisibleElement(homeLogo);

        home.click();

        wait.until(ExpectedConditions.urlToBe(homeURL));

        String actualURL = driver.getCurrentUrl();

        Assert.assertEquals(actualURL, homeURL,
                "The browser did not return to YouTube Home.");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                searchBox));

        Assert.assertTrue(
                driver.findElement(searchBox).isDisplayed(),
                "The Home page search box was not displayed.");

        System.out.println("Expected final URL: " + homeURL);
        System.out.println("Actual final URL: " + actualURL);

        Thread.sleep(2000);

        System.out.println("TC40 PASSED: Complete navigation workflow successful.");
    }

    // Close the browser after each test, even if it fails.
    @AfterMethod(alwaysRun = true)
    public void teardown() {

        if (driver != null) {

            driver.quit();

            driver = null;
        }
    }
}
