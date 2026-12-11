package ui.config;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.junit.Options;
import com.microsoft.playwright.junit.OptionsFactory;

/**
 * Формирует настройки Playwright на основе конфигурации UI
 */
public class PlaywrightOptions implements OptionsFactory {

    /** Формирует настройки запуска браузера и создания контекста */
    @Override
    public Options getOptions() {
        UiConfig config = ConfigLoader.load(UiConfig.class);
        UiConfigValidator.validate(config);

        return new Options()
                .setBrowserName(config.browser())
                .setHeadless(config.headless())
                .setContextOptions(
                        new Browser.NewContextOptions()
                                .setBaseURL(config.baseUrl())
                                .setViewportSize(
                                        config.viewportWidth(),
                                        config.viewportHeight()
                                )
                );
    }
}
