package pages;

import config.Config;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class Pages {

    private Pages() {
    }

    public static <T> T open(WebDriver driver, Class<T> pageClass) {
        PageUrl annotation = pageClass.getAnnotation(PageUrl.class);
        if (annotation == null) {
            throw new IllegalArgumentException(pageClass.getSimpleName() + " is missing @PageUrl");
        }

        driver.get(Config.baseUrl() + annotation.value());

        try {
            return pageClass.getConstructor(WebDriver.class, WebDriverWait.class)
                    .newInstance(driver, new WebDriverWait(driver, Config.timeout()));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot instantiate " + pageClass.getSimpleName(), e);
        }
    }
}
