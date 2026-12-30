package tests;

import base.BaseTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.MyRequestsPage;
import pages.Pages;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class MyRequestsCsvExportTest extends BaseTest {

    @Test
    public void exportMyRequestsToCsv_headersAndRequestIdsMatchTable() throws IOException {
        new LoginPage(driver, wait).loginWithCitizenRole();

        deleteExistingFiles(DOWNLOADS_DIR);

        MyRequestsPage myRequestsPage = Pages.open(driver, MyRequestsPage.class);
        List<String> expectedHeaders = myRequestsPage.getTableHeaders();
        List<String> expectedRequestIds = myRequestsPage.getRequestIds();

        myRequestsPage.downloadCsv();

        Path csvFile = waitForCsvFile();
        List<String[]> csvRows = Files.readAllLines(csvFile).stream()
                .filter(line -> !line.isBlank())
                .map(line -> line.split(",", -1))
                .toList();

        Assertions.assertFalse(csvRows.isEmpty(), "CSV file is empty");

        List<String> actualHeaders = Arrays.stream(csvRows.getFirst())
                .map(String::trim)
                .toList();
        List<String> actualRequestIds = csvRows.stream()
                .skip(1)
                .map(row -> row[0].trim())
                .toList();

        Assertions.assertAll(
                () -> Assertions.assertEquals(expectedHeaders, actualHeaders,
                        "CSV headers do not match the table headers"),
                () -> Assertions.assertFalse(expectedRequestIds.isEmpty(), "No Request IDs found in the table"),
                () -> Assertions.assertEquals(expectedRequestIds, actualRequestIds,
                        "CSV Request IDs do not match the table Request IDs")
        );
    }

    private static void deleteExistingFiles(Path directory) throws IOException {
        Files.createDirectories(directory);
        try (Stream<Path> files = Files.list(directory)) {
            for (Path file : files.toList()) {
                if (Files.isRegularFile(file)) {
                    Files.delete(file);
                }
            }
        }
    }

    private Path waitForCsvFile() {
        return wait.until(driver -> {
            try (Stream<Path> files = Files.list(DOWNLOADS_DIR)) {
                List<Path> allFiles = files.toList();
                boolean stillDownloading = allFiles.stream()
                        .anyMatch(path -> path.toString().endsWith(".crdownload"));
                if (stillDownloading) {
                    return null;
                }
                return allFiles.stream()
                        .filter(path -> path.toString().endsWith(".csv") && Files.isRegularFile(path))
                        .findFirst()
                        .orElse(null);
            } catch (IOException e) {
                return null;
            }
        });
    }
}
