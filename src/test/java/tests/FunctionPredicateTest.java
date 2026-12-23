package tests;

import base.BaseTest;
import components.Header;
import models.RequestRow;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import pages.CitizenRequestsPage;
import pages.LoginPage;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class FunctionPredicateTest extends BaseTest {

    private static final String DESCRIPTION = "Traffic light malfunction on Slivnitsa boulevard, potentially causing traffic disruptions and safety risks for road users";
    private static final String STREET = "Slivnitsa 13";
    private static final String CITY = "Varna";
    private static final String POSTAL_CODE = "9000";
    private static final String LOCATION = "Traffic light above the road near Varna mall";
    private static final String EMAIL = "nelly.yanch@gmail.com";
    private static final String PHONE = "0885796059";

    @Test
    public void mapToTitleAndThenCheckRequestsList() {
        String title = "Function test " + System.currentTimeMillis();
        Header header = new LoginPage(driver, wait).loginWithCitizenRole();
        submitRequest(header, title, "High");

        List<RequestRow> rows = new CitizenRequestsPage(driver, wait)
                .clickOnMyRequestsButton()
                .getRows();

        Function<RequestRow, String> toTitle = row -> row.title();

        List<String> titles = rows.stream().map(toTitle).toList();
        Assertions.assertTrue(titles.contains(title), "Created request was not found in My Requests titles");

        Function<RequestRow, String> normalizedTitle =
                toTitle.andThen(String::trim).andThen(String::toUpperCase);

        List<String> normalizedTitles = rows.stream().map(normalizedTitle).toList();
        Assertions.assertTrue(normalizedTitles.contains(title.toUpperCase()),
                "Created request was not found in normalized titles");
    }

    @Test
    public void isHighOrIsUrgentFilterAndNegateSeparateTheTwoRequests() {
        String highTitle = "High priority test " + System.currentTimeMillis();
        String urgentTitle = "Urgent priority test " + System.currentTimeMillis();
        Header header = new LoginPage(driver, wait).loginWithCitizenRole();
        submitRequest(header, highTitle, "High");
        submitRequest(header, urgentTitle, "Urgent");

        List<RequestRow> rows = new CitizenRequestsPage(driver, wait)
                .clickOnMyRequestsButton()
                .getRows();

        Function<RequestRow, String> toTitle = row -> row.title();
        Function<RequestRow, String> toPriority = row -> row.priority();

        Predicate<RequestRow> isHigh = row -> toPriority.apply(row).equalsIgnoreCase("HIGH");
        Predicate<RequestRow> isUrgent = row -> toPriority.apply(row).equalsIgnoreCase("URGENT");
        Predicate<RequestRow> isHighOrUrgent = isHigh.or(isUrgent);

        List<String> matchingTitles = rows.stream()
                .filter(isHighOrUrgent)
                .map(toTitle)
                .toList();

        Assertions.assertTrue(matchingTitles.contains(highTitle), "HIGH request did not pass the filter");
        Assertions.assertTrue(matchingTitles.contains(urgentTitle), "URGENT request did not pass the filter");

        List<RequestRow> remaining = rows.stream()
                .filter(isHighOrUrgent.negate())
                .toList();

        List<String> remainingTitles = remaining.stream().map(toTitle).toList();
        Assertions.assertFalse(remainingTitles.contains(highTitle), "HIGH request passed negate()");
        Assertions.assertFalse(remainingTitles.contains(urgentTitle), "URGENT request passed negate()");

        for (RequestRow row : remaining) {
            String priority = toPriority.apply(row).toUpperCase();
            Assertions.assertNotEquals("HIGH", priority, "A remaining request has HIGH priority");
            Assertions.assertNotEquals("URGENT", priority, "A remaining request has URGENT priority");
        }
    }

    private void submitRequest(Header header, String title, String priority) {
        header.clickOnNewRequestButton()
                .fillInBasicInformation(title, DESCRIPTION, "roads-and-infrastructure", priority)
                .fillInLocationDetails(STREET, CITY, POSTAL_CODE, LOCATION)
                .fillInContactInformation(EMAIL, PHONE)
                .fillInAdditionalDetails()
                .reviewAndSubmit();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[@data-testid='cs-citizen-requests-grid']")));
    }
}
