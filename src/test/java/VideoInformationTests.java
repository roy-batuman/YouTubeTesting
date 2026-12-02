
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

public class VideoInformationTests {

    WebDriver driver;
    WebDriverWait wait;
    WebDriverWait quickWait;

    String videoURL =
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ";

    String expectedTitle =
            "Rick Astley - Never Gonna Give You Up";

    By videoTitle = By.cssSelector("ytd-watch-metadata h1");
    By expandButton = By.cssSelector("ytd-watch-metadata #expand");
    By collapseButton = By.cssSelector("ytd-watch-metadata #collapse");

    By shareButton = By.xpath(
            "//ytd-watch-metadata//button[@aria-label='Share']");

    By shareLink = By.id("share-url");

    @BeforeClass
    public void setup() {

        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // Allow additional time for initial webpage loading.
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Use shorter waits for popup interactions.
        quickWait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    @BeforeMethod
    public void openVideo() {

        driver.get(videoURL);

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                videoTitle));
    }

    // Close YouTube's Share popup using the Escape key.
    public void closeShareDialog() {

        Actions actions = new Actions(driver);

        actions.sendKeys(Keys.ESCAPE).perform();

        quickWait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        shareLink));
    }

    // TC16: Verify that the correct video title is displayed.
    @Test(priority = 1)
    public void testVideoTitle() throws InterruptedException {

        System.out.println("\nTC16: Testing video title.");

        Thread.sleep(2000);

        WebElement title = driver.findElement(videoTitle);

        Actions actions = new Actions(driver);

        actions.scrollToElement(title).perform();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                videoTitle, expectedTitle));

        Thread.sleep(2000);

        String actualTitle = driver.findElement(videoTitle).getText();

        Assert.assertTrue(actualTitle.contains(expectedTitle),
                "The displayed video title is incorrect.");

        Assert.assertTrue(driver.getTitle().contains(expectedTitle),
                "The browser page title is incorrect.");

        System.out.println("Expected title: " + expectedTitle);
        System.out.println("Actual title: " + actualTitle);

        Thread.sleep(2000);

        System.out.println("TC16 PASSED: Video title verified.");
    }

    // TC17: Verify that the video description can be expanded.
    @Test(priority = 2)
    public void testExpandDescription() throws InterruptedException {

        System.out.println("\nTC17: Testing description expansion.");

        WebElement expand = wait.until(
                ExpectedConditions.elementToBeClickable(expandButton));

        Actions actions = new Actions(driver);

        actions.scrollToElement(expand).perform();

        Thread.sleep(2000);

        expand.click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                collapseButton));

        Thread.sleep(2000);

        Assert.assertTrue(
                driver.findElement(collapseButton).isDisplayed(),
                "The video description was not expanded.");

        System.out.println("Video description expanded.");

        Thread.sleep(2000);

        System.out.println("TC17 PASSED: Description expanded successfully.");
    }

    // TC18: Verify that an expanded description can be collapsed.
    @Test(priority = 3)
    public void testCollapseDescription() throws InterruptedException {

        System.out.println("\nTC18: Testing description collapse.");

        WebElement expand = wait.until(
                ExpectedConditions.elementToBeClickable(expandButton));

        Actions actions = new Actions(driver);

        actions.scrollToElement(expand).perform();

        Thread.sleep(2000);

        expand.click();

        WebElement collapse = wait.until(
                ExpectedConditions.elementToBeClickable(collapseButton));

        Assert.assertTrue(collapse.isDisplayed(),
                "The description was not expanded.");

        System.out.println("Video description expanded.");

        actions.scrollToElement(collapse).perform();

        Thread.sleep(2000);

        collapse.click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                expandButton));

        Thread.sleep(2000);

        Assert.assertTrue(
                driver.findElement(expandButton).isDisplayed(),
                "The description did not return to its collapsed state.");

        Assert.assertTrue(
                wait.until(ExpectedConditions.invisibilityOfElementLocated(
                        collapseButton)),
                "The collapse button is still visible.");

        System.out.println("Video description collapsed.");

        System.out.println("TC18 PASSED: Description collapsed successfully.");
    }

    // TC19: Verify that the Share dialog opens and closes.
    @Test(priority = 4)
    public void testShareDialog() throws InterruptedException {

        System.out.println("\nTC19: Testing Share dialog.");

        WebElement share = quickWait.until(
                ExpectedConditions.elementToBeClickable(shareButton));

        Actions actions = new Actions(driver);

        actions.scrollToElement(share).perform();

        Thread.sleep(2000);

        share.click();

        WebElement link = quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(shareLink));

        System.out.println("Share dialog opened.");

        Thread.sleep(2000);

        Assert.assertTrue(link.isDisplayed(),
                "The Share dialog did not open.");

        closeShareDialog();

        Thread.sleep(2000);

        Assert.assertTrue(
                quickWait.until(
                        ExpectedConditions.invisibilityOfElementLocated(
                                shareLink)),
                "The Share dialog did not close.");

        System.out.println("Share dialog closed.");

        System.out.println("TC19 PASSED: Share dialog opened and closed successfully.");
    }

    // TC20: Verify that the generated share link matches the video.
    @Test(priority = 5)
    public void testShareLink() throws InterruptedException {

        System.out.println("\nTC20: Testing generated share link.");

        WebElement share = quickWait.until(
                ExpectedConditions.elementToBeClickable(shareButton));

        Actions actions = new Actions(driver);

        actions.scrollToElement(share).perform();

        Thread.sleep(2000);

        share.click();

        WebElement link = quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(shareLink));

        Thread.sleep(2000);

        // YouTube stores the generated URL in the input's current value.
        String actualLink = link.getAttribute("value");

        String expectedLink =
                "https://youtu.be/dQw4w9WgXcQ";

        // YouTube may add tracking parameters to the share URL.
        Assert.assertTrue(
                actualLink.equals(expectedLink)
                        || actualLink.startsWith(expectedLink + "?"),
                "The generated share link is incorrect.");

        System.out.println("Expected link: " + expectedLink);
        System.out.println("Actual link: " + actualLink);

        closeShareDialog();

        Thread.sleep(2000);

        System.out.println("Share dialog closed.");

        System.out.println("TC20 PASSED: Share link verified successfully.");
    }

    @AfterClass
    public void teardown() {

        driver.quit();
    }
}
