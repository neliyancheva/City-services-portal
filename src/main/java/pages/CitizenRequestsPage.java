package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import components.Header;
import models.RequestRow;

import java.util.ArrayList;
import java.util.List;

public class CitizenRequestsPage extends Header {

    private static final By TITLE = By.xpath("//*[@data-rowindex='0']//*[@data-field='title']");
    private static final By PRIORITY = By.xpath("//*[@data-rowindex='0']//*[@data-field='priority']");
    private static final By STATUS = By.xpath("//*[@data-rowindex='0']//*[@data-field='status']");
    private static final By PRIORITY_FILTER = By.xpath(
            "//*[@data-testid='cs-requests-priority-filter']//*[@role='combobox']");
    private static final By GRID_TITLE_CELLS = By.xpath(
            "//*[@data-testid='cs-citizen-requests-grid']//*[@role='row'][@data-id]//*[@data-field='title']");
    private static final By ROW_PRIORITIES = By.xpath(
            "//*[@data-testid='cs-citizen-requests-grid']//*[@role='row'][@data-id]"
                    + "//*[@data-field='title']/following-sibling::*[@data-field='priority']");
    private static final By ROW_FROM_TITLE_CELL = By.xpath("ancestor::*[@role='row']");
    private static final By ROW_VIEW_REQUEST_BUTTON = By.xpath(
            ".//button[starts-with(@data-testid,'cs-view-request-')]");


    public CitizenRequestsPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public String getTitle() {
        return driver.findElement(TITLE).getText();
    }

    public String getPriority() {
        return driver.findElement(PRIORITY).getText();
    }

    public String getStatus() {
        return driver.findElement(STATUS).getText();
    }

    public CitizenRequestsPage filterByPriority(String priorityLabel) {
        wait.until(ExpectedConditions.elementToBeClickable(PRIORITY_FILTER)).click();

        By priorityOption = By.xpath("//li[@role='option'][.='" + priorityLabel + "']");
        wait.until(ExpectedConditions.elementToBeClickable(priorityOption)).click();

        wait.until(ExpectedConditions.textToBe(PRIORITY_FILTER, priorityLabel));
        return this;
    }

    public List<String> getFilteredRowPriorities(String priorityLabel) {
        By rowsWithDifferentPriority = By.xpath(
                "//*[@data-testid='cs-citizen-requests-grid']//*[@role='row'][@data-id]"
                        + "//*[@data-field='priority'][.!='" + priorityLabel + "']");
        wait.until(ExpectedConditions.invisibilityOfElementLocated(rowsWithDifferentPriority));
        return getTexts(ROW_PRIORITIES);
    }

    public List<String> getTitles() {
        return getTexts(GRID_TITLE_CELLS);
    }

    public List<RequestRow> getRows() {
        List<RequestRow> rows = new ArrayList<>();
        By gridRow = By.xpath("//*[@data-testid='cs-citizen-requests-grid']//*[@role='row'][@data-id]");
        wait.until(ExpectedConditions.presenceOfElementLocated(gridRow));
        for (WebElement row : driver.findElements(gridRow)) {
            String title = row.findElement(By.xpath(".//*[@data-field='title']")).getText();
            String priority = row.findElement(By.xpath(".//*[@data-field='priority']")).getText();
            rows.add(new RequestRow(title, priority));
        }
        return rows;
    }

    public RequestDetailPage openRequestDetails(String title) {
        By titleCell = By.xpath(
                "//*[@data-testid='cs-citizen-requests-grid']//*[@role='row'][@data-id]"
                        + "//*[@data-field='title'][.='" + title + "']");
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(titleCell))
                .findElement(ROW_FROM_TITLE_CELL);

        row.findElement(ROW_VIEW_REQUEST_BUTTON).click();
        return new RequestDetailPage(driver, wait);
    }

    private List<String> getTexts(By locator) {
        List<String> texts = new ArrayList<>();
        for (WebElement element : driver.findElements(locator)) {
            texts.add(element.getText());
        }
        return texts;
    }
}
