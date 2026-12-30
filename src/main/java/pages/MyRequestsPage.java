package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.ArrayList;
import java.util.List;

@PageUrl("/citizen/requests")
public class MyRequestsPage extends CitizenRequestsPage {

    private static final By EXPORT_BUTTON = By.xpath(
            "//*[@data-testid='cs-citizen-requests-grid']//button[@aria-label='Export' or normalize-space(.)='Export']");
    private static final By DOWNLOAD_AS_CSV = By.xpath(
            "//*[@role='menuitem'][normalize-space(.)='Download as CSV']");
    private static final By COLUMN_HEADERS = By.xpath(
            "//*[@data-testid='cs-citizen-requests-grid']//*[@role='columnheader']");
    private static final By COLUMN_HEADER_TITLE = By.xpath(".//*[contains(@class,'MuiDataGrid-columnHeaderTitle')]");
    private static final By REQUEST_ID_CELLS = By.xpath(
            "//*[@data-testid='cs-citizen-requests-grid']//*[@role='row'][@data-id]//*[@data-field='code']");

    public MyRequestsPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void downloadCsv() {
        wait.until(ExpectedConditions.elementToBeClickable(EXPORT_BUTTON)).click();
        wait.until(ExpectedConditions.elementToBeClickable(DOWNLOAD_AS_CSV)).click();
    }

    public List<String> getTableHeaders() {
        wait.until(ExpectedConditions.presenceOfElementLocated(COLUMN_HEADERS));
        List<String> headers = new ArrayList<>();
        for (WebElement header : driver.findElements(COLUMN_HEADERS)) {
            headers.add(header.findElement(COLUMN_HEADER_TITLE).getText().trim());
        }
        return headers;
    }

    public List<String> getRequestIds() {
        wait.until(ExpectedConditions.presenceOfElementLocated(REQUEST_ID_CELLS));
        List<String> requestIds = new ArrayList<>();
        for (WebElement cell : driver.findElements(REQUEST_ID_CELLS)) {
            requestIds.add(cell.getText().trim());
        }
        return requestIds;
    }
}
