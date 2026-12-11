package ui;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.junit.Options;
import com.microsoft.playwright.junit.OptionsFactory;

import java.util.List;

/**
 * Проверяет доступность настроек официального OptionsFactory.
 */
public class PlaywrightOptionsProbe implements OptionsFactory {

    @Override
    public Options getOptions() {
        return new Options()
                .setBrowserName("chromium")
                .setHeadless(false)
                .setLaunchOptions(new BrowserType.LaunchOptions()
                        .setHeadless(false)
                        .setSlowMo(100)
                        .setTimeout(30000)
                        .setArgs(List.of("--start-maximized")))
                .setContextOptions(new Browser.NewContextOptions()
                        .setViewportSize(null)
                        .setIgnoreHTTPSErrors(true)
                        .setAcceptDownloads(true));
    }
}