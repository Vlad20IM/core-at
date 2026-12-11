package ui.config;

import java.net.URI;
import java.util.Set;

/**
 * Сообщает какая настройка в конфиге написана некорректно
 */
public final class UiConfigValidator {

    private static final Set<String> SUPPORTED_BROWSERS = Set.of("chromium", "firefox", "webkit");

    private UiConfigValidator() {
    }

    /** Проверяет настройки UI перед запуском браузера */
    public static void validate(UiConfig config) {
        String browser = config.browser();

        if (browser == null || !SUPPORTED_BROWSERS.contains(browser)) {
            throw new IllegalArgumentException("ui.browser: неподдерживаемый браузер " + browser);
        }

        validatePositive("ui.viewport.width", config.viewportWidth());
        validatePositive("ui.viewport.height", config.viewportHeight());
        validateNonNegative("ui.timeout", config.timeout());
        validateNonNegative("ui.navigation-timeout", config.navigationTimeout());

        validateBaseUrl(config.baseUrl());
    }

    /** Проверяет, что значение больше нуля. */
    private static void validatePositive(String key, int value) {
        if (value <= 0) throw new IllegalArgumentException(key + " должен быть больше 0");
    }

    /** Проверяет, что значение неотрицательное */
    private static void validateNonNegative(String key, int value) {
        if (value < 0) throw new IllegalArgumentException(key + " не может быть отрицательным");
    }

    /** Проверяет корректность базового HTTP/HTTPS-адреса. */
    private static void validateBaseUrl(String value) {
        if (value == null || value.isBlank()) return;

        URI uri;

        try {
            uri = URI.create(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("ui.base-url: некорректный URL", e);
        }

        if (uri.getHost() == null ||
                !("http".equalsIgnoreCase(uri.getScheme()) ||
                        "https".equalsIgnoreCase(uri.getScheme()))) {

            throw new IllegalArgumentException("ui.base-url должен быть абсолютным HTTP/HTTPS URL");
        }
    }
}
