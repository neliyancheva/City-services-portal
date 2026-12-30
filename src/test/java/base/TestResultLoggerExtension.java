package base;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestResultLoggerExtension implements AfterTestExecutionCallback {

    private static final Path LOG_FILE = Path.of("target", "logs", "test-run.log");
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public void afterTestExecution(ExtensionContext context) throws IOException {
        String timestamp = LocalDateTime.now().format(TIMESTAMP);
        String testName = context.getRequiredTestMethod().getName();
        String result = context.getExecutionException().isEmpty() ? "PASSED" : "FAILED";

        Files.createDirectories(LOG_FILE.getParent());
        Files.writeString(
                LOG_FILE,
                timestamp + " | " + testName + " | " + result + System.lineSeparator(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND);
    }
}
