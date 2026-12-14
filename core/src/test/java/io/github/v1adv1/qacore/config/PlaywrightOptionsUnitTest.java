package io.github.v1adv1.qacore.config;

import com.microsoft.playwright.junit.Options;
import io.github.v1adv1.qacore.ui.config.PlaywrightOptions;
import io.github.v1adv1.qacore.ui.config.UiConfig;
import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверяет преобразование конфигурации UI
 * в настройки Playwright без запуска браузера.
 */
class PlaywrightOptionsUnitTest {

    private final PlaywrightOptions factory = new PlaywrightOptions();

    // ==================== Default Options ====================

    @Test
    void shouldCreateDefaultOptions() {
        Options options = createOptions(Map.of());

        assertThat(options.browserName).isEqualTo("chromium");
        assertThat(options.headless).isTrue();

        assertThat(options.launchOptions.headless).isTrue();
        assertThat(options.launchOptions.slowMo).isEqualTo(0.0);
        assertThat(options.launchOptions.timeout).isEqualTo(30000.0);

        var viewport = options.contextOptions.viewportSize.orElseThrow();

        assertThat(viewport.width).isEqualTo(1920);
        assertThat(viewport.height).isEqualTo(1080);

        assertThat(options.contextOptions.ignoreHTTPSErrors).isFalse();
        assertThat(options.contextOptions.acceptDownloads).isTrue();
    }

    // ==================== Browser ====================

    @ParameterizedTest
    @ValueSource(strings = {"chromium", "firefox", "webkit"})
    void shouldApplyBrowser(String browser) {
        Options options = createOptions(Map.of(
                "ui.browser", browser
        ));

        assertThat(options.browserName).isEqualTo(browser);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldApplyHeadless(boolean headless) {
        Options options = createOptions(Map.of(
                "ui.headless", String.valueOf(headless)
        ));

        assertThat(options.headless).isEqualTo(headless);
        assertThat(options.launchOptions.headless).isEqualTo(headless);
    }

    @Test
    void shouldApplySlowMo() {
        Options options = createOptions(Map.of(
                "ui.slow-mo", "150"
        ));

        assertThat(options.launchOptions.slowMo).isEqualTo(150.0);
    }

    @Test
    void shouldApplyLaunchTimeout() {
        Options options = createOptions(Map.of(
                "ui.browser.launch-timeout", "60000"
        ));

        assertThat(options.launchOptions.timeout).isEqualTo(60000.0);
    }

    @Test
    void shouldApplyChannel() {
        Options options = createOptions(Map.of(
                "ui.channel", "chrome"
        ));

        assertThat(options.launchOptions.channel).isEqualTo("chrome");
    }

    @Test
    void shouldApplyExecutablePath() {
        String executablePath = "browsers/chrome.exe";

        Options options = createOptions(Map.of(
                "ui.browser.executable-path", executablePath
        ));

        assertThat(options.launchOptions.executablePath)
                .isEqualTo(Path.of(executablePath));
    }

    // ==================== Browser Arguments ====================

    @Test
    void shouldApplyBrowserArgs() {
        Options options = createOptions(Map.of(
                "ui.browser.args",
                "--disable-notifications,--disable-extensions"
        ));

        assertThat(options.launchOptions.args)
                .containsExactly(
                        "--disable-notifications",
                        "--disable-extensions"
                );
    }

    @Test
    void shouldIgnoreEmptyBrowserArgs() {
        Options options = createOptions(Map.of(
                "ui.browser.args", ""
        ));

        assertThat(options.launchOptions.args).isNullOrEmpty();
    }

    @Test
    void shouldTrimBrowserArgs() {
        Options options = createOptions(Map.of(
                "ui.browser.args",
                " --disable-notifications, , --disable-extensions "
        ));

        assertThat(options.launchOptions.args)
                .containsExactly(
                        "--disable-notifications",
                        "--disable-extensions"
                );
    }

    // ==================== Fullscreen ====================

    @ParameterizedTest
    @CsvSource({
            "chromium, true",
            "chromium, false",
            "firefox, true",
            "firefox, false",
            "webkit, true",
            "webkit, false"
    })
    void shouldDisableViewportInFullscreenMode(
            String browser,
            boolean headless
    ) {
        Options options = createOptions(Map.of(
                "ui.browser", browser,
                "ui.headless", String.valueOf(headless),
                "ui.fullscreen", "true",
                "ui.viewport.width", "1280",
                "ui.viewport.height", "720"
        ));

        assertThat(options.contextOptions.viewportSize)
                .isEmpty();
    }

    @Test
    void shouldNotReadViewportDimensionsInFullscreenMode() {
        Options options = createOptions(Map.of(
                "ui.fullscreen", "true",
                "ui.viewport.width", "unused",
                "ui.viewport.height", "unused"
        ));

        assertThat(options.contextOptions.viewportSize)
                .isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
            "chromium, false, true",
            "chromium, true, false",
            "firefox, false, false",
            "firefox, true, false",
            "webkit, false, false",
            "webkit, true, false"
    })
    void shouldApplyMaximizedArgument(
            String browser,
            boolean headless,
            boolean expected
    ) {
        Options options = createOptions(Map.of(
                "ui.browser", browser,
                "ui.headless", String.valueOf(headless),
                "ui.fullscreen", "true"
        ));

        if (expected) {
            assertThat(options.launchOptions.args)
                    .containsExactly("--start-maximized");
        } else {
            assertThat(options.launchOptions.args)
                    .isNullOrEmpty();
        }
    }

    @Test
    void shouldPreserveBrowserArgsInFullscreenMode() {
        Options options = createOptions(Map.of(
                "ui.browser", "chromium",
                "ui.headless", "false",
                "ui.fullscreen", "true",
                "ui.browser.args", "--disable-notifications"
        ));

        assertThat(options.launchOptions.args)
                .containsExactly(
                        "--disable-notifications",
                        "--start-maximized"
                );
    }

    @Test
    void shouldNotDuplicateFullscreenArgument() {
        Options options = createOptions(Map.of(
                "ui.browser", "chromium",
                "ui.headless", "false",
                "ui.fullscreen", "true",
                "ui.browser.args", "--start-maximized"
        ));

        assertThat(options.launchOptions.args)
                .containsExactly("--start-maximized");
    }

    // ==================== Browser Context ====================

    @ParameterizedTest
    @CsvSource({
            "chromium, true",
            "chromium, false",
            "firefox, true",
            "firefox, false",
            "webkit, true",
            "webkit, false"
    })
    void shouldApplyFixedViewport(
            String browser,
            boolean headless
    ) {
        Options options = createOptions(Map.of(
                "ui.browser", browser,
                "ui.headless", String.valueOf(headless),
                "ui.fullscreen", "false",
                "ui.viewport.width", "1366",
                "ui.viewport.height", "768"
        ));

        var viewport = options.contextOptions.viewportSize.orElseThrow();

        assertThat(viewport.width).isEqualTo(1366);
        assertThat(viewport.height).isEqualTo(768);

        assertThat(options.launchOptions.args).isNullOrEmpty();
    }

    @Test
    void shouldApplyBaseUrl() {
        Options options = createOptions(Map.of(
                "ui.base-url", "https://qa.example.com"
        ));

        assertThat(options.contextOptions.baseURL)
                .isEqualTo("https://qa.example.com");
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldApplyIgnoreHttpsErrors(boolean enabled) {
        Options options = createOptions(Map.of(
                "ui.ignore-https-errors", String.valueOf(enabled)
        ));

        assertThat(options.contextOptions.ignoreHTTPSErrors)
                .isEqualTo(enabled);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldApplyAcceptDownloads(boolean enabled) {
        Options options = createOptions(Map.of(
                "ui.accept-downloads", String.valueOf(enabled)
        ));

        assertThat(options.contextOptions.acceptDownloads)
                .isEqualTo(enabled);
    }

    // ==================== Optional Settings ====================

    @Test
    void shouldIgnoreEmptyOptionalSettings() {
        Options options = createOptions(Map.of(
                "ui.channel", "",
                "ui.browser.executable-path", "",
                "ui.base-url", ""
        ));

        assertThat(options.launchOptions.channel).isNull();
        assertThat(options.launchOptions.executablePath).isNull();
        assertThat(options.contextOptions.baseURL).isNull();
    }

    @Test
    void shouldIgnoreMissingOptionalSettings() {
        Options options = createOptions(Map.of());

        assertThat(options.launchOptions.channel).isNull();
        assertThat(options.launchOptions.executablePath).isNull();
        assertThat(options.launchOptions.args).isNullOrEmpty();
        assertThat(options.contextOptions.baseURL).isNull();
    }

    // ==================== Helper Methods ====================

    /**
     * Формирует настройки Playwright из изолированной конфигурации.
     */
    private Options createOptions(Map<String, String> properties) {
        UiConfig config = ConfigFactory.create(UiConfig.class, properties);
        return factory.createOptions(config);
    }
}