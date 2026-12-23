package pages;

import components.Header;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.ArrayList;
import java.util.List;

public class RequestDetailPage extends Header {

    private static final By DETAIL_PAGE = By.xpath("//*[@data-testid='cs-request-detail-page']");
    private static final By TITLE = By.xpath("//*[@data-testid='cs-request-detail-main']//h5");
    private static final By REQUEST_ID = By.xpath(
            "//*[@data-testid='cs-request-detail-main']//p[starts-with(normalize-space(.), 'Request ID:')]");
    private static final By CHIPS = By.xpath(
            "//*[@data-testid='cs-request-detail-main']//*[contains(@class,'MuiChip-label')]");
    private static final By ADD_COMMENT_BUTTON = By.xpath("//*[@data-testid='cs-request-comment-button']");
    private static final By COMMENT_INPUT = By.xpath("//*[@data-testid='cs-comment-content']//textarea");
    private static final By COMMENT_SUBMIT_BUTTON = By.xpath("//*[@data-testid='cs-comment-submit']");
    private static final String COMMENT_XPATH =
            "//*[@data-testid='cs-comments-list']//*[starts-with(@data-testid,'cs-comment-content-')]";
    private static final By COMMENTS = By.xpath(COMMENT_XPATH);

    public RequestDetailPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public String title() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(TITLE)).getText();
    }

    public String requestId() {
        String requestIdText = wait.until(ExpectedConditions.visibilityOfElementLocated(REQUEST_ID)).getText();
        return requestIdText.replace("Request ID:", "").trim();
    }

    public String priority() {
        return getChipValue(0);
    }

    public String status() {
        return getChipValue(1);
    }

    private String getChipValue(int index) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(CHIPS));
        return driver.findElements(CHIPS).get(index).getText();
    }

    public RequestDetailPage addComment(String text) {
        wait.until(ExpectedConditions.elementToBeClickable(ADD_COMMENT_BUTTON)).click();

        WebElement commentInput = wait.until(ExpectedConditions.visibilityOfElementLocated(COMMENT_INPUT));
        commentInput.sendKeys(text);

        wait.until(ExpectedConditions.elementToBeClickable(COMMENT_SUBMIT_BUTTON)).click();

        By addedComment = By.xpath(COMMENT_XPATH + "[.='" + text + "']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(addedComment));

        return this;
    }

    public List<String> comments() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(DETAIL_PAGE));

        List<String> comments = new ArrayList<>();
        for (WebElement comment : driver.findElements(COMMENTS)) {
            comments.add(comment.getText());
        }
        return comments;
    }

    public boolean isAttachmentDisplayed(String fileName) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(DETAIL_PAGE));

        By attachment = By.xpath("//*[.='Attachments']/following::*[text()='" + fileName + "']");
        return !driver.findElements(attachment).isEmpty()
                && driver.findElement(attachment).isDisplayed();
    }
}
