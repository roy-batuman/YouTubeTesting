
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

public class SearchTests {

    WebDriver driver;
    WebDriverWait wait;

    By searchBox = By.name("search_query");
    By searchButton = By.cssSelector("button[aria-label='Search']");
    By videoTitles = By.cssSelector("ytd-video-renderer a#video-title");

    @BeforeClass
    public void setup() {

        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // YouTube loads elements dynamically, so explicit waits
        // are used to prevent interacting with unloaded elements.
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @BeforeMethod
    public void openYouTube() throws InterruptedException {

        driver.get("https://www.youtube.com/");

        wait.until(ExpectedConditions.elementToBeClickable(searchBox));

        // Display the homepage before testing.
        Thread.sleep(2000);
    }

    // Enter a search query and display the search results.
    public void search(String query) throws InterruptedException {

        WebElement searchInput = driver.findElement(searchBox);

        searchInput.clear();
        searchInput.sendKeys(query);

        // Display the entered search query.
        Thread.sleep(2000);

        WebElement button = wait.until(
                ExpectedConditions.elementToBeClickable(searchButton));

        button.click();

        // Wait for YouTube to navigate to the search results page.
        wait.until(ExpectedConditions.urlContains("/results"));
    }

    // TC01: Verify searching with a valid keyword.
    @Test(priority = 1)
    public void testValidSearch() throws InterruptedException {

        System.out.println("\nTC01: Testing valid keyword search.");

        search("Software Testing");

        wait.until(ExpectedConditions.visibilityOfElementLocated(videoTitles));

        List<WebElement> results = driver.findElements(videoTitles);

        Assert.assertTrue(results.size() > 0,
                "No video results were displayed.");

        System.out.println("Search keyword: Software Testing");
        System.out.println("Video results found: " + results.size());
        System.out.println("TC01 PASSED: Valid keyword search successful.");

        // Display the verified search results.
        Thread.sleep(2000);
    }

    // TC02: Verify searching for a specific video.
    @Test(priority = 2)
    public void testSpecificVideoSearch() throws InterruptedException {

        System.out.println("\nTC02: Testing specific video search.");

        search("Never Gonna Give You Up");

        wait.until(ExpectedConditions.visibilityOfElementLocated(videoTitles));

        List<WebElement> results = driver.findElements(videoTitles);

        boolean videoFound = false;

        for (WebElement result : results) {

            String title = result.getText();

            if (title.toLowerCase().contains("never gonna give you up")) {

                videoFound = true;

                System.out.println("Video found: " + title);

                break;
            }
        }

        Assert.assertTrue(videoFound,
                "The requested video was not found.");

        System.out.println("TC02 PASSED: Specific video search successful.");

        // Display the verified video results.
        Thread.sleep(2000);
    }

    // TC03: Verify searching for a specific channel.
    @Test(priority = 3)
    public void testChannelSearch() throws InterruptedException {

        System.out.println("\nTC03: Testing channel search.");

        search("NASA");

        // Channel results use a different HTML element than video results.
        By channelNames = By.cssSelector("ytd-channel-renderer #channel-title");

        wait.until(ExpectedConditions.visibilityOfElementLocated(channelNames));

        List<WebElement> channels = driver.findElements(channelNames);

        boolean channelFound = false;

        for (WebElement channel : channels) {

            String name = channel.getText();

            if (name.equalsIgnoreCase("NASA")) {

                channelFound = true;

                System.out.println("Channel found: " + name);

                break;
            }
        }

        Assert.assertTrue(channelFound,
                "The NASA channel was not found.");

        System.out.println("TC03 PASSED: Channel search successful.");

        // Display the verified channel results.
        Thread.sleep(2000);
    }

    // TC04: Verify that an empty search does not navigate to results.
    @Test(priority = 4)
    public void testBlankSearch() throws InterruptedException {

        System.out.println("\nTC04: Testing blank search.");

        String originalURL = driver.getCurrentUrl();

        WebElement searchInput = driver.findElement(searchBox);

        searchInput.clear();
        searchInput.click();

        // Display the empty search box.
        Thread.sleep(2000);

        WebElement button = wait.until(
                ExpectedConditions.elementToBeClickable(searchButton));

        button.click();

        // Observe whether the blank search causes navigation.
        Thread.sleep(2000);

        String currentURL = driver.getCurrentUrl();

        Assert.assertEquals(currentURL, originalURL,
                "A blank search caused unexpected navigation.");

        System.out.println("Search input: Empty");
        System.out.println("Original URL: " + originalURL);
        System.out.println("Current URL: " + currentURL);
        System.out.println("TC04 PASSED: Blank search handled successfully.");
    }

    // TC05: Verify searching with special characters.
    @Test(priority = 5)
    public void testSpecialCharacterSearch() throws InterruptedException {

        System.out.println("\nTC05: Testing special character search.");

        String query = "!@#$%^&*";

        search(query);

        String currentURL = driver.getCurrentUrl();

        WebElement searchInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(searchBox));

        String actualQuery = searchInput.getAttribute("value");

        Assert.assertTrue(currentURL.contains("/results"),
                "The search results page was not opened.");

        Assert.assertEquals(actualQuery, query,
                "The special character query was not preserved.");

        System.out.println("Search input: " + query);
        System.out.println("Displayed input: " + actualQuery);
        System.out.println("TC05 PASSED: Special character search handled successfully.");

        // Display the verified special character search results.
        Thread.sleep(2000);
    }

    @AfterClass
    public void teardown() {

        driver.quit();
    }
}
