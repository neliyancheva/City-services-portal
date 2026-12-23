package tests;

import base.BaseTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import pages.CitizenRequestsPage;
import pages.LoginPage;
import pages.RequestDetailPage;

import java.time.Year;
import java.util.List;

public class RequestDetailTest extends BaseTest {

    private static final String INCIDENT_DESCRIPTION = "Traffic light malfunction on Slivnitsa boulevard, potentially causing traffic disruptions and safety risks for road users";
    private static final String STREET_ADDRESS_TEXT = "Slivnitsa 13";
    private static final String CITY_TEXT = "Varna";
    private static final String POSTAL_CODE_TEXT = "9000";
    private static final String LOCATION_DESCRIPTION_TEXT = "Traffic light above the road near Varna mall";
    private static final String EMAIL_TEXT = "nelly.yanch@gmail.com";
    private static final String PHONE_TEXT = "0885796059";

    private static final String EXPECTED_PRIORITY = "HIGH";
    private static final String EXPECTED_STATUS = "SUBMITTED";
    private static final String PRIORITY_FILTER_LABEL = "High";

    private static final String ERROR_MESSAGE_TITLE = "The title is incorrect";
    private static final String ERROR_MESSAGE_PRIORITY = "The priority is incorrect";
    private static final String ERROR_MESSAGE_STATUS = "The status is incorrect";
    private static final String ERROR_MESSAGE_REQUEST_ID = "The request ID does not match the expected format";
    private static final String ERROR_MESSAGE_REQUEST_CREATED = "The request was not created";

    @Test
    public void submittedRequestDetailsShowCorrectInformation() {
        String title = uniqueTitle();
        String expectedRequestIdPattern = "REQ-" + Year.now().getValue() + "-\\d{6}";

        CitizenRequestsPage citizenRequestsPage = submitNewHighPriorityRequest(title);

        Assertions.assertTrue(citizenRequestsPage.getTitles().contains(title), ERROR_MESSAGE_REQUEST_CREATED);

        RequestDetailPage requestDetailPage = citizenRequestsPage.openRequestDetails(title);

        Assertions.assertAll(
                () -> Assertions.assertEquals(title, requestDetailPage.title(), ERROR_MESSAGE_TITLE),
                () -> Assertions.assertEquals(EXPECTED_PRIORITY, requestDetailPage.priority(), ERROR_MESSAGE_PRIORITY),
                () -> Assertions.assertEquals(EXPECTED_STATUS, requestDetailPage.status(), ERROR_MESSAGE_STATUS),
                () -> Assertions.assertTrue(
                        requestDetailPage.requestId().matches(expectedRequestIdPattern),
                        ERROR_MESSAGE_REQUEST_ID + ": " + requestDetailPage.requestId())
        );
    }

    @Test
    public void addedCommentIsStillDisplayedAfterPageRefresh() {
        String title = uniqueTitle();
        String comment = "Automated comment verifying comment persistence " + System.currentTimeMillis();

        CitizenRequestsPage citizenRequestsPage = submitNewHighPriorityRequest(title);

        Assertions.assertTrue(citizenRequestsPage.getTitles().contains(title), ERROR_MESSAGE_REQUEST_CREATED);

        RequestDetailPage requestDetailPage = citizenRequestsPage.openRequestDetails(title);

        requestDetailPage.addComment(comment);

        driver.navigate().refresh();

        Assertions.assertTrue(
                requestDetailPage.comments().contains(comment),
                "The comment is not displayed after refreshing the request details page");
    }

    @Test
    public void myRequestsFilteredByHighPriorityContainOnlyHighPriorityRows() {
        String title = uniqueTitle();

        CitizenRequestsPage citizenRequestsPage = submitNewHighPriorityRequest(title);

        Assertions.assertTrue(citizenRequestsPage.getTitles().contains(title), ERROR_MESSAGE_REQUEST_CREATED);

        citizenRequestsPage.filterByPriority(PRIORITY_FILTER_LABEL);

        List<String> rowPriorities = citizenRequestsPage.getFilteredRowPriorities(PRIORITY_FILTER_LABEL);

        Assertions.assertFalse(rowPriorities.isEmpty(), "No requests are displayed after filtering by High priority");

        for (String priority : rowPriorities) {
            Assertions.assertEquals(
                    PRIORITY_FILTER_LABEL,
                    priority,
                    "A filtered request has an unexpected priority");
        }
    }

    private String uniqueTitle() {
        return "The traffic light on Slivnitsa boulevard is not working " + System.currentTimeMillis();
    }

    private CitizenRequestsPage submitNewHighPriorityRequest(String title) {
        new LoginPage(driver, wait)
                .loginWithCitizenRole()
                .clickOnNewRequestButton()
                .fillInBasicInformation(title, INCIDENT_DESCRIPTION)
                .fillInLocationDetails(STREET_ADDRESS_TEXT, CITY_TEXT, POSTAL_CODE_TEXT, LOCATION_DESCRIPTION_TEXT)
                .fillInContactInformation(EMAIL_TEXT, PHONE_TEXT)
                .fillInAdditionalDetails()
                .reviewAndSubmit();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[@data-testid='cs-citizen-requests-grid']"
                        + "//*[@role='row'][@data-id]//*[@data-field='title'][.='" + title + "']")));

        return new CitizenRequestsPage(driver, wait)
                .clickOnMyRequestsButton();
    }
}
