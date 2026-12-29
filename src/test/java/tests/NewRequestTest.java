package tests;

import base.BaseTest;
import components.Header;
import models.LoginForm;
import models.NewRequestData;
import models.NewRequestForm;
import models.Priority;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.devtools.NetworkInterceptor;
import org.openqa.selenium.remote.http.Contents;
import org.openqa.selenium.remote.http.HttpMethod;
import org.openqa.selenium.remote.http.HttpResponse;
import org.openqa.selenium.remote.http.Route;
import pages.CitizenRequestsPage;
import pages.LoginPage;
import pages.NewRequestPage;
import pages.RequestDetailPage;

import java.nio.file.Path;

public class NewRequestTest extends BaseTest {

    private static final String INCIDENT_DESCRIPTION = "Traffic light malfunction on Slivnitsa boulevard, potentially causing traffic disruptions and safety risks for road users";
    private static final String STREET_ADDRESS_TEXT = "Slivnitsa 13";
    private static final String CITY_TEXT = "Varna";
    private static final String POSTAL_CODE_TEXT = "9000";
    private static final String LOCATION_DESCRIPTION_TEXT = "Traffic light above the road near Varna mall";
    private static final String EMAIL_TEXT = "nelly.yanch@gmail.com";
    private static final String PHONE_TEXT = "0885796059";
    private static final String EXPECTED_PRIORITY = "High";
    private static final String ERROR_MESSAGE_TITLE = "The title is not found";
    private static final String ERROR_MESSAGE_PRIORITY = "The priority is incorrect";
    private static final String EXPECTED_STATUS = "Submitted";
    private static final String ERROR_MESSAGE_STATUS = "The status is incorrect";
    private static final String ATTACHMENT_FILE_NAME = "pothole.png";

    @Test
    public void createNewSignalWithHighPriority() {

        String title = "The traffic light on Slivnitsa boulevard is not working" + System.currentTimeMillis();

        new LoginPage(driver, wait)
                .loginWithCitizenRole()
                .clickOnNewRequestButton()
                .fillInBasicInformation(title, INCIDENT_DESCRIPTION)
                .fillInLocationDetails(STREET_ADDRESS_TEXT, CITY_TEXT, POSTAL_CODE_TEXT, LOCATION_DESCRIPTION_TEXT)
                .fillInContactInformation(EMAIL_TEXT, PHONE_TEXT)
                .fillInAdditionalDetails()
                .reviewAndSubmit();

        CitizenRequestsPage citizenRequestsPage = new CitizenRequestsPage(driver, wait)
                .clickOnMyRequestsButton();

        String actualTitle = citizenRequestsPage.getTitle();

        String actualPriority = citizenRequestsPage
                .getPriority();

        String actualStatus = citizenRequestsPage
                .getStatus();

        Assertions.assertAll(
                () -> Assertions.assertEquals(title, actualTitle, ERROR_MESSAGE_TITLE),
                () -> Assertions.assertEquals(EXPECTED_PRIORITY, actualPriority, ERROR_MESSAGE_PRIORITY),
                () -> Assertions.assertEquals(EXPECTED_STATUS, actualStatus, ERROR_MESSAGE_STATUS)
        );
    }

    @Test
    public void loginAndSubmitRequestWithFormObjects() {
        String title = "The traffic light on Slivnitsa boulevard is not working" + System.currentTimeMillis();

        LoginForm loginForm = new LoginForm("john@example.com", "password123");
        NewRequestForm requestForm = new NewRequestForm(title, "roads-and-infrastructure", "High");

        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.fillForm(loginForm);
        loginPage.submitForm();

        Header header = new Header(driver, wait);
        NewRequestPage newRequestPage = header.clickOnNewRequestButton();
        newRequestPage.fillForm(requestForm);
        newRequestPage.submitForm();

        CitizenRequestsPage citizenRequestsPage = header.clickOnMyRequestsButton();

        Assertions.assertAll(
                () -> Assertions.assertEquals(title, citizenRequestsPage.getTitle(), ERROR_MESSAGE_TITLE),
                () -> Assertions.assertEquals(EXPECTED_PRIORITY, citizenRequestsPage.getPriority(), ERROR_MESSAGE_PRIORITY),
                () -> Assertions.assertEquals(EXPECTED_STATUS, citizenRequestsPage.getStatus(), ERROR_MESSAGE_STATUS)
        );
    }

    @Test
    public void createNewRequestWithAttachment_attachmentIsVisibleOnDetailsPage() {
        String title = "Pothole with attachment " + System.currentTimeMillis();
        String attachmentPath = Path.of("src", "test", "resources", ATTACHMENT_FILE_NAME)
                .toAbsolutePath()
                .toString();

        Header header = new LoginPage(driver, wait)
                .loginWithCitizenRole();

        header.clickOnNewRequestButton()
                .fillInBasicInformation(title, INCIDENT_DESCRIPTION)
                .fillInLocationDetails(STREET_ADDRESS_TEXT, CITY_TEXT, POSTAL_CODE_TEXT, LOCATION_DESCRIPTION_TEXT)
                .fillInContactInformation(EMAIL_TEXT, PHONE_TEXT)
                .uploadAttachment(attachmentPath)
                .fillInAdditionalDetails()
                .reviewAndSubmit();

        RequestDetailPage requestDetailPage = header
                .clickOnMyRequestsButton()
                .openRequestDetails(title);

        Assertions.assertTrue(requestDetailPage.isAttachmentDisplayed(ATTACHMENT_FILE_NAME),
                "Attachment '" + ATTACHMENT_FILE_NAME + "' is not displayed in request details");
    }

    @Test
    public void createRequestWhenServerReturns500_showsErrorAndStaysOnWizard() {
        String title = "Server error request " + System.currentTimeMillis();

        Route failingCreateRequest = Route.matching(req ->
                        HttpMethod.POST.equals(req.getMethod()) && req.getUri().contains("/api/v1/requests"))
                .to(() -> req -> new HttpResponse()
                        .setStatus(500)
                        .addHeader("Content-Type", "application/json")
                        .setContent(Contents.utf8String("{\"message\":\"Internal Server Error\"}")));

        Header header = new LoginPage(driver, wait).loginWithCitizenRole();

        try (NetworkInterceptor ignored = new NetworkInterceptor(driver, failingCreateRequest)) {
            NewRequestPage newRequestPage = header.clickOnNewRequestButton()
                    .fillInBasicInformation(title, INCIDENT_DESCRIPTION)
                    .fillInLocationDetails(STREET_ADDRESS_TEXT, CITY_TEXT, POSTAL_CODE_TEXT, LOCATION_DESCRIPTION_TEXT)
                    .fillInContactInformation(EMAIL_TEXT, PHONE_TEXT)
                    .fillInAdditionalDetails();

            newRequestPage.reviewAndSubmit();

            Assertions.assertAll(
                    () -> Assertions.assertTrue(newRequestPage.isErrorDisplayed(), "Error message was not shown for 500 response"),
                    () -> Assertions.assertTrue(newRequestPage.isSubmitButtonDisplayed(), "Wizard did not stay on review/submit step"),
                    () -> Assertions.assertTrue(driver.getCurrentUrl().contains("/requests/new"),
                            "User was navigated away from the wizard")
            );
        }
    }

    @ParameterizedTest
    @MethodSource("data.TestData#requests")
    public void createNewRequestWithValidData(NewRequestData data) {
        CitizenRequestsPage citizenRequestsPage = submitRequest(data);

        Assertions.assertAll(
                () -> Assertions.assertEquals(data.title(), citizenRequestsPage.getTitle(), ERROR_MESSAGE_TITLE),
                () -> Assertions.assertEquals(data.priority().label(), citizenRequestsPage.getPriority(), ERROR_MESSAGE_PRIORITY),
                () -> Assertions.assertEquals(EXPECTED_STATUS, citizenRequestsPage.getStatus(), ERROR_MESSAGE_STATUS)
        );
    }

    @ParameterizedTest
    @EnumSource(Priority.class)
    public void createdRequestRecordsSelectedPriority(Priority priority) {
        NewRequestData data = NewRequestData.builder().priority(priority).build();

        CitizenRequestsPage citizenRequestsPage = submitRequest(data);

        Assertions.assertEquals(priority.label(), citizenRequestsPage.getPriority(), ERROR_MESSAGE_PRIORITY);
    }
}
