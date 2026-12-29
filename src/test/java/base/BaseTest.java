package base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import components.Header;
import models.NewRequestData;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.CitizenRequestsPage;
import pages.LoginPage;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(ScreenshotOnFailureExtension.class)
public abstract class BaseTest {
    protected static final String BASE_URL = "http://localhost:5173";

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeEach
    void setUp() {
        driver = createChromeDriver();
        driver.manage().window().setSize(new Dimension(1920, 1080));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected ChromeDriver createChromeDriver() {
        return new ChromeDriver(createChromeOptions());
    }

    protected ChromeOptions createChromeOptions() {
        final Map<String, Object> chromePrefs = new HashMap<>();
        chromePrefs.put("credentials_enable_service", false);
        chromePrefs.put("profile.password_manager_enabled", false);
        chromePrefs.put("profile.password_manager_leak_detection", false);

        final ChromeOptions chromeOptions = new ChromeOptions();
        chromeOptions.setExperimentalOption("prefs", chromePrefs);
//        chromeOptions.addArguments("--headless=new");
        return chromeOptions;
    }

    protected CitizenRequestsPage submitRequest(NewRequestData data) {
        return submitRequest(new LoginPage(driver, wait).loginWithCitizenRole(), data);
    }

    protected CitizenRequestsPage submitRequest(Header header, NewRequestData data) {
        header.clickOnNewRequestButton()
                .fillInBasicInformation(data.title(), data.description(), data.category(), data.priority().label())
                .fillInLocationDetails(data.streetAddress(), data.city(), data.postalCode(), data.locationDescription())
                .fillInContactInformation(data.email(), data.phone())
                .fillInAdditionalDetails()
                .reviewAndSubmit();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[@data-testid='cs-citizen-requests-grid']"
                        + "//*[@role='row'][@data-id]//*[@data-field='title'][.='" + data.title() + "']")));

        return new CitizenRequestsPage(driver, wait).clickOnMyRequestsButton();
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}