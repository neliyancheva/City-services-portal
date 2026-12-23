package pages;

import models.NewRequestForm;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Path;

public class NewRequestPage extends FormPage<NewRequestForm> {

    private static final By REQUEST_TITLE_FIELD = By.xpath("//input[@name='title']");
    private static final By DESCRIPTION_FIELD = By.xpath("//*[@data-testid='cs-new-request-description']//*[@aria-invalid='false']");
    private static final By NEXT_BUTTON = By.xpath("//button[@data-testid='cs-new-request-wizard-next']");
    private static final By STREET_ADDRESS_FIELD = By.xpath("//*[@data-testid='cs-new-request-street-address']//input[@aria-invalid='false']");
    private static final By CITY_FIELD = By.xpath("//input[@name='city']");
    private static final By POSTAL_CODE_FIELD = By.xpath("//input[@name='postalCode']");
    private static final By LOCATION_DESCRIPTION_FIELD = By.xpath("//input[@name='locationText']");
    private static final By CATEGORY_BUTTON = By.xpath("//*[@id='mui-component-select-category']");
    private static final By EMAIL_FIELD = By.xpath("//input[@name='email']");
    private static final By PHONE_FIELD = By.xpath("//input[@name='phone']");
    private static final By CHECKBOX_FIELD = By.xpath("//*[text()='I agree to the terms and conditions']");
    private static final By SUBMIT_REQUEST_BUTTON = By.xpath("//button[@data-testid='cs-new-request-wizard-submit']");
    private static final By ATTACHMENT_INPUT = By.xpath("//input[@type='file']");
    private static final By FORM_ERROR = By.xpath("//*[@role='alert']");

    private static final String DEFAULT_DESCRIPTION = "Automated test request submitted through the city services portal for road maintenance";
    private static final String DEFAULT_STREET_ADDRESS = "Slivnitsa 13";
    private static final String DEFAULT_CITY = "Varna";
    private static final String DEFAULT_POSTAL_CODE = "9000";
    private static final String DEFAULT_LOCATION_DESCRIPTION = "Traffic light above the road near Varna mall";
    private static final String DEFAULT_EMAIL = "nelly.yanch@gmail.com";
    private static final String DEFAULT_PHONE = "0885796059";
    private static final String DEFAULT_CATEGORY = "roads-and-infrastructure";
    private static final String DEFAULT_PRIORITY = "High";

    public NewRequestPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public NewRequestPage fillInBasicInformation(String title, String description) {
        return fillInBasicInformation(title, description, DEFAULT_CATEGORY, DEFAULT_PRIORITY);
    }

    public NewRequestPage fillInBasicInformation(String title, String description, String category, String priority) {
        input(REQUEST_TITLE_FIELD, title);
        input(DESCRIPTION_FIELD, description);
        click(CATEGORY_BUTTON);
        click(categoryOption(category));
        wait.until(ExpectedConditions.numberOfElementsToBe(By.xpath("//*[@id='menu-category']"), 0));
        click(priorityOption(priority));
        click(NEXT_BUTTON);
        wait.until(ExpectedConditions.visibilityOfElementLocated(STREET_ADDRESS_FIELD));
        return this;
    }

    public NewRequestPage fillInLocationDetails(String streetAddress, String city, String postalCode, String locationDescription) {
        input(STREET_ADDRESS_FIELD, streetAddress);
        input(CITY_FIELD, city);
        input(POSTAL_CODE_FIELD, postalCode);
        input(LOCATION_DESCRIPTION_FIELD, locationDescription);
        click(NEXT_BUTTON);
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL_FIELD));
        return this;
    }

    public NewRequestPage fillInContactInformation(String email, String phone) {
        input(EMAIL_FIELD, email);
        input(PHONE_FIELD, phone);
        click(NEXT_BUTTON);
        wait.until(ExpectedConditions.visibilityOfElementLocated(CHECKBOX_FIELD));
        return this;
    }

    public NewRequestPage fillInAdditionalDetails() {
        WebElement checkbox = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//input[@type='checkbox']")));
        if (!checkbox.isSelected()) {
            click(CHECKBOX_FIELD);
        }
        click(NEXT_BUTTON);
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMIT_REQUEST_BUTTON));
        return this;
    }

    public NewRequestPage uploadAttachment(String filePath) {
        WebElement fileInput = wait.until(ExpectedConditions.presenceOfElementLocated(ATTACHMENT_INPUT));
        fileInput.sendKeys(filePath);

        String fileName = Path.of(filePath).getFileName().toString();
        By uploadedFile = By.xpath("//*[text()='" + fileName + "']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(uploadedFile));
        return this;
    }

    public NewRequestPage reviewAndSubmit() {
        click(SUBMIT_REQUEST_BUTTON);
        return this;
    }

    public boolean isErrorDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(FORM_ERROR)).isDisplayed();
    }

    public boolean isSubmitButtonDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMIT_REQUEST_BUTTON)).isDisplayed();
    }

    @Override
    public void fillForm(NewRequestForm data) {
        fillInBasicInformation(data.title(), DEFAULT_DESCRIPTION, data.category(), data.priority());
        fillInLocationDetails(DEFAULT_STREET_ADDRESS, DEFAULT_CITY, DEFAULT_POSTAL_CODE, DEFAULT_LOCATION_DESCRIPTION);
        fillInContactInformation(DEFAULT_EMAIL, DEFAULT_PHONE);
        fillInAdditionalDetails();
    }

    @Override
    public void submitForm() {
        reviewAndSubmit();
    }

    private By categoryOption(String category) {
        return By.xpath("//*[@data-value='" + category + "']");
    }

    private By priorityOption(String priority) {
        return By.xpath("//*[@data-testid='cs-new-request-priority']//label[.//span[text()='" + priority + "']]");
    }

    private void input(By locator, String text) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        field.sendKeys(Keys.CONTROL, "a", Keys.BACK_SPACE);
        field.sendKeys(text);
    }

    private void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }
}