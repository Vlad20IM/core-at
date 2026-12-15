package io.github.v1adv1.qacore.api.config;

import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ApiConfigTest {

    @Test
    void shouldLoadDefaultValues() {
        ApiConfig config = ConfigFactory.create(ApiConfig.class);

        assertThat(config.connectionTimeout()).isEqualTo(10000);
        assertThat(config.socketTimeout()).isEqualTo(30000);
        assertThat(config.relaxedHttpsValidation()).isFalse();
        assertThat(config.followRedirects()).isTrue();
        assertThat(config.loggingEnabled()).isTrue();
        assertThat(config.allureEnabled()).isTrue();
    }

    @Test
    void shouldLoadCustomValues() {
        ApiConfig config = ConfigFactory.create(
                ApiConfig.class,
                Map.of(
                        "api.connection-timeout", "5000",
                        "api.socket-timeout", "15000",
                        "api.relaxed-https-validation", "true",
                        "api.follow-redirects", "false",
                        "api.logging.enabled", "false",
                        "api.allure.enabled", "false"
                )
        );

        assertThat(config.connectionTimeout()).isEqualTo(5000);
        assertThat(config.socketTimeout()).isEqualTo(15000);
        assertThat(config.relaxedHttpsValidation()).isTrue();
        assertThat(config.followRedirects()).isFalse();
        assertThat(config.loggingEnabled()).isFalse();
        assertThat(config.allureEnabled()).isFalse();
    }
}