package config;

import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ui.config.UiConfig;
import ui.config.UiConfigValidator;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;


class UiConfigValidatorTest {

    @Test
    void shouldAcceptValidConfig() {
        UiConfig config = ConfigFactory.create(
                UiConfig.class,
                Map.of("ui.base-url", "https://example.com")
        );

        assertDoesNotThrow(() -> UiConfigValidator.validate(config));
    }

    @ParameterizedTest
    @CsvSource({
            "ui.browser, unknown",
            "ui.viewport.width, -1",
            "ui.viewport.width, 0",
            "ui.viewport.height, -1",
            "ui.viewport.height, 0",
            "ui.timeout, -1",
            "ui.navigation-timeout, -1",
            "ui.base-url, invalid-url",
            "ui.base-url, ftp://example.com"
    })
    void shouldRejectInvalidConfig(String key, String value) {
        UiConfig config = ConfigFactory.create(
                UiConfig.class,
                Map.of(key, value)
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> UiConfigValidator.validate(config)
        );

        assertTrue(exception.getMessage().contains(key));
    }

    @Test
    void shouldAcceptDisabledTimeouts() {
        UiConfig config = ConfigFactory.create(
                UiConfig.class,
                Map.of(
                        "ui.timeout", "0",
                        "ui.navigation-timeout", "0"
                )
        );

        assertDoesNotThrow(() -> UiConfigValidator.validate(config));
    }
}