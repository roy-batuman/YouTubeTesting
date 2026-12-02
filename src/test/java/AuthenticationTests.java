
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

public class AuthenticationTests {

    WebDriver driver;
    WebDriverWait wait;
    WebDriverWait quickWait;

    String videoURL =
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ";

    String channelURL =
            "https://www.youtube.com/@NASA";

    By signInButton = By.cssSelector(
            "ytd-masthead a[href*='accounts.google.com']");

    By emailField = By.id("identifierId");

    By nextButton = By.cssSelector(
            "#identifierNext button");

    By emptyEmailError = By.xpath(
            "//*[normalize-space()='Enter an email or phone number']");

    By invalidEmailError = By.xpath(
            "//*[normalize-space()='Enter a valid email or phone number']");

    By likeButton = By.cssSelector(
            "like-button-view-model button");

    By subscribeButton = By.xpath(
            "//button[@aria-label='Subscribe']");

    By signInPrompt = By.xpath(
            "//ytd-popup-container//a[contains(@href,'accounts.google.com')]");

    By likePrompt = By.xpath(
            "//*[normalize-space()='Like this video?']");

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

        driver.get("https://www.youtube.com/");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.name("search_query")));
    }

    // Open Google's sign-in page through YouTube.
    public void openSignInPage() {

        WebElement signIn = quickWait.until(
                ExpectedConditions.elementToBeClickable(
                        signInButton));

        signIn.click();

        wait.until(ExpectedConditions.urlContains(
                "accounts.google.com"));

        quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        emailField));
    }

    // Close YouTube's sign-in prompt using Escape.
    public void closeSignInPrompt() {

        Actions actions = new Actions(driver);

        actions.sendKeys(Keys.ESCAPE).perform();

        quickWait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        signInPrompt));
    }

    // YouTube may contain multiple instances of the Like button.
    // Find the button that is actually visible and enabled.
    public WebElement findVisibleLikeButton() {

        quickWait.until(
                ExpectedConditions.presenceOfElementLocated(
                        likeButton));

        List<WebElement> buttons =
                driver.findElements(likeButton);

        System.out.println("Like buttons found: " + buttons.size());

        for (WebElement button : buttons) {

            if (button.isDisplayed() && button.isEnabled()) {

                System.out.println("Visible Like button found.");

                return button;
            }
        }

        Assert.fail("No visible Like button was found.");

        return null;
    }

    // TC26: Verify navigation to the Google sign-in page.
    @Test(priority = 1)
    public void testSignInNavigation() throws InterruptedException {

        System.out.println("\nTC26: Testing sign-in navigation.");

        Thread.sleep(2000);

        openSignInPage();

        Thread.sleep(2000);

        String actualURL = driver.getCurrentUrl();

        Assert.assertTrue(
                actualURL.contains("accounts.google.com"),
                "The Google sign-in page was not opened.");

        Assert.assertTrue(
                driver.findElement(emailField).isDisplayed(),
                "The email input field was not displayed.");

        System.out.println("Google sign-in page opened.");
        System.out.println("Email field displayed.");

        Thread.sleep(2000);

        System.out.println("TC26 PASSED: Sign-in navigation successful.");
    }

    // TC27: Verify that an empty email field is rejected.
    @Test(priority = 2)
    public void testEmptyEmail() throws InterruptedException {

        System.out.println("\nTC27: Testing empty email field.");

        openSignInPage();

        WebElement email = driver.findElement(emailField);

        email.clear();

        Thread.sleep(2000);

        Assert.assertEquals(email.getAttribute("value"), "",
                "The email field is not empty.");

        WebElement next = quickWait.until(
                ExpectedConditions.elementToBeClickable(nextButton));

        next.click();

        System.out.println("Next button clicked.");

        WebElement error = quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        emptyEmailError));

        Thread.sleep(2000);

        String errorMessage = error.getText().trim();

        Assert.assertEquals(errorMessage,
                "Enter an email or phone number",
                "The expected empty email error was not displayed.");

        Assert.assertTrue(
                driver.findElement(emailField).isDisplayed(),
                "The sign-in page unexpectedly advanced.");

        System.out.println("Email input: Empty");
        System.out.println("Error message: " + errorMessage);

        Thread.sleep(2000);

        System.out.println("TC27 PASSED: Empty email rejected successfully.");
    }

    // TC28: Verify that an invalid email format is rejected.
    @Test(priority = 3)
    public void testInvalidEmail() throws InterruptedException {

        System.out.println("\nTC28: Testing invalid email format.");

        openSignInPage();

        WebElement email = driver.findElement(emailField);

        email.clear();

        Thread.sleep(2000);

        email.sendKeys("invalid@@example.com");

        Thread.sleep(2000);

        WebElement next = quickWait.until(
                ExpectedConditions.elementToBeClickable(nextButton));

        next.click();

        System.out.println("Next button clicked.");

        WebElement error = quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        invalidEmailError));

        String errorMessage = error.getText().trim();

        Assert.assertEquals(errorMessage,
                "Enter a valid email or phone number",
                "The expected invalid email error was not displayed.");

        Assert.assertTrue(
                driver.findElement(emailField).isDisplayed(),
                "The sign-in page unexpectedly advanced.");

        System.out.println("Email input: invalid@@example.com");
        System.out.println("Error message: " + errorMessage);

        Thread.sleep(2000);

        System.out.println("TC28 PASSED: Invalid email rejected successfully.");
    }

    // TC29: Verify that liking a video requires signing in.
    @Test(priority = 4)
    public void testSignedOutLike() throws InterruptedException {

        System.out.println("\nTC29: Testing signed-out video like.");

        driver.get(videoURL);

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("ytd-watch-metadata h1")));

        WebElement like = findVisibleLikeButton();

        Actions actions = new Actions(driver);

        actions.scrollToElement(like).perform();

        Thread.sleep(2000);

        like.click();

        System.out.println("Like button clicked.");

        WebElement prompt = quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        likePrompt));

        Thread.sleep(2000);

        Assert.assertTrue(prompt.isDisplayed(),
                "The sign-in prompt was not displayed.");

        Assert.assertEquals(prompt.getText().trim(),
                "Like this video?",
                "The expected Like prompt was not displayed.");

        System.out.println("Sign-in prompt displayed.");
        System.out.println("Prompt title: " + prompt.getText());

        actions.sendKeys(Keys.ESCAPE).perform();

        quickWait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        likePrompt));

        Thread.sleep(2000);

        like = findVisibleLikeButton();

        Assert.assertEquals(
                like.getAttribute("aria-pressed"),
                "false",
                "The video was liked while signed out.");

        System.out.println("Sign-in prompt closed.");
        System.out.println("Video remains unliked.");

        System.out.println("TC29 PASSED: Signed-out like restricted successfully.");
    }

    // TC30: Verify that subscribing requires signing in.
    @Test(priority = 5)
    public void testSignedOutSubscribe() throws InterruptedException {

        System.out.println("\nTC30: Testing signed-out subscription.");

        driver.get(channelURL);

        WebElement subscribe = wait.until(
                ExpectedConditions.elementToBeClickable(
                        subscribeButton));

        Actions actions = new Actions(driver);

        actions.scrollToElement(subscribe).perform();

        Thread.sleep(2000);

        subscribe.click();

        WebElement prompt = quickWait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        signInPrompt));

        Thread.sleep(2000);

        Assert.assertTrue(prompt.isDisplayed(),
                "The sign-in prompt was not displayed.");

        System.out.println("Sign-in prompt displayed.");

        closeSignInPrompt();

        Thread.sleep(2000);

        Assert.assertTrue(
                driver.findElement(subscribeButton).isDisplayed(),
                "The Subscribe button is no longer displayed.");

        System.out.println("Sign-in prompt closed.");
        System.out.println("Channel remains unsubscribed.");

        System.out.println("TC30 PASSED: Signed-out subscription restricted successfully.");
    }

    @AfterClass
    public void teardown() {

        driver.quit();
    }
}
