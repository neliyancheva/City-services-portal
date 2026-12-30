package base;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.nio.file.Files;
import java.nio.file.Path;

public class ScreenshotOnFailureExtension implements AfterTestExecutionCallback {

    @Override
    public void afterTestExecution(ExtensionContext context) throws Exception {
        if (context.getExecutionException().isEmpty()) {
            return;
        }

        BaseTest test = (BaseTest) context.getRequiredTestInstance();
        if (test.driver == null) {
            return;
        }

        byte[] screenshot = ((TakesScreenshot) test.driver).getScreenshotAs(OutputType.BYTES);
        Path screenshotsDir = Path.of("target", "screenshots");
        Files.createDirectories(screenshotsDir);
        Files.write(screenshotsDir.resolve(context.getRequiredTestMethod().getName() + ".png"), screenshot);
    }
}
