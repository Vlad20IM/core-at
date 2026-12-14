package io.github.v1adv1.qacore.config;

import org.aeonbits.owner.Config;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Проверяет загрузку конфигурации независимо
 * от локальных файлов и системных настроек.
 */
class ConfigLoaderTest {

    @TempDir
    Path directory;

    private Properties systemProperties;
    private Map<String, String> environment;

    @BeforeEach
    void setUp() {
        systemProperties = new Properties();
        environment = new HashMap<>();
    }

    @Test
    void shouldLoadDefaultConfiguration() throws IOException {
        writeFile("config.properties", """
                test.url=https://default.example.com
                test.timeout=15000
                """);

        writeFile(".env", """
                TEST_USERNAME=default_user
                TEST_PASSWORD=default_password
                """);

        TestConfig config = load();

        assertThat(config.url())
                .isEqualTo("https://default.example.com");
        assertThat(config.timeout()).isEqualTo(15000);
        assertThat(config.username()).isEqualTo("default_user");
        assertThat(config.password()).isEqualTo("default_password");
    }

    @Test
    void shouldMergeStandConfiguration() throws IOException {
        systemProperties.setProperty("stand", "qa-2");

        writeFile("config.properties", """
                test.url=https://default.example.com
                test.timeout=15000
                test.enabled=true
                """);

        writeFile("config.qa-2.properties", """
                test.url=https://qa-2.example.com
                test.timeout=20000
                """);

        TestConfig config = load();

        assertThat(config.url())
                .isEqualTo("https://qa-2.example.com");
        assertThat(config.timeout()).isEqualTo(20000);
        assertThat(config.enabled()).isTrue();
    }

    @Test
    void shouldLoadStandDotenv() throws IOException {
        systemProperties.setProperty("stand", "qa-2");

        writeFile("config.qa-2.properties", "");

        writeFile(".env", """
                TEST_USERNAME=default_user
                TEST_PASSWORD=default_password
                """);

        writeFile(".env.qa-2", """
                TEST_USERNAME=qa2_user
                """);

        TestConfig config = load();

        assertThat(config.username()).isEqualTo("qa2_user");
        assertThat(config.password()).isNull();
    }

    @Test
    void shouldLoadStandFromEnvironment() throws IOException {
        environment.put("STAND", "qa-2");

        writeFile("config.qa-2.properties", """
                test.url=https://qa-2.example.com
                """);

        assertThat(load().url())
                .isEqualTo("https://qa-2.example.com");
    }

    @Test
    void shouldPreferSystemPropertyOverEnvironmentStand()
            throws IOException {

        systemProperties.setProperty("stand", "dev");
        environment.put("STAND", "qa-2");

        writeFile("config.dev.properties", """
                test.url=https://dev.example.com
                """);

        writeFile("config.qa-2.properties", """
                test.url=https://qa-2.example.com
                """);

        assertThat(load().url())
                .isEqualTo("https://dev.example.com");
    }

    @Test
    void shouldApplySourcePriorities() throws IOException {
        systemProperties.setProperty("stand", "qa-2");

        writeFile("config.properties", """
                test.timeout=15000
                """);

        writeFile("config.qa-2.properties", """
                test.timeout=20000
                """);

        writeFile(".env.qa-2", """
                TEST_TIMEOUT=25000
                """);

        environment.put("TEST_TIMEOUT", "5000");
        systemProperties.setProperty("test.timeout", "1000");

        assertThat(load().timeout()).isEqualTo(1000);

        systemProperties.remove("test.timeout");

        assertThat(load().timeout()).isEqualTo(5000);

        environment.remove("TEST_TIMEOUT");

        assertThat(load().timeout()).isEqualTo(25000);

        Files.delete(directory.resolve(".env.qa-2"));

        assertThat(load().timeout()).isEqualTo(20000);

        writeFile("config.qa-2.properties", "");

        assertThat(load().timeout()).isEqualTo(15000);

        Files.delete(directory.resolve("config.properties"));

        assertThat(load().timeout()).isEqualTo(30000);
    }

    @Test
    void shouldContinueWithoutDotenv() throws IOException {
        systemProperties.setProperty("stand", "qa-2");

        writeFile("config.qa-2.properties", """
                test.timeout=20000
                """);

        TestConfig config = load();

        assertThat(config.timeout()).isEqualTo(20000);
        assertThat(config.username()).isNull();
    }

    @Test
    void shouldUseDefaultsWithoutConfigurationFiles()
            throws IOException {

        TestConfig config = load();

        assertThat(config.timeout()).isEqualTo(30000);
        assertThat(config.enabled()).isTrue();
        assertThat(config.username()).isNull();
    }

    @Test
    void shouldRejectMissingStandConfiguration() {
        systemProperties.setProperty("stand", "unknown");

        assertThatThrownBy(this::load)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("config.unknown.properties");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "../qa",
            "qa/dev",
            "qa.dev",
            "qa dev"
    })
    void shouldRejectInvalidStandName(String stand) {
        systemProperties.setProperty("stand", stand);

        assertThatThrownBy(this::load)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Некорректное название стенда");
    }

    @Test
    void shouldMapEnvironmentKeys() throws IOException {
        environment.put("TEST_BASE_URL", "https://example.com");
        environment.put("TEST_VIEWPORT_WIDTH", "1920");
        environment.put("TEST_NAVIGATION_TIMEOUT", "10000");

        TestConfig config = load();

        assertThat(config.baseUrl())
                .isEqualTo("https://example.com");
        assertThat(config.viewportWidth()).isEqualTo(1920);
        assertThat(config.navigationTimeout()).isEqualTo(10000);
    }

    @Test
    void shouldReadQuotedDotenvValues() throws IOException {
        writeFile(".env", """
                TEST_PASSWORD="password with spaces #123"
                """);

        assertThat(load().password())
                .isEqualTo("password with spaces #123");
    }

    @Test
    void shouldReadUtf8Properties() throws IOException {
        writeFile("config.properties", """
                test.username=Тестовый пользователь
                """);

        assertThat(load().username())
                .isEqualTo("Тестовый пользователь");
    }

    /**
     * Создаёт временный конфигурационный файл.
     */
    private void writeFile(String name, String content)
            throws IOException {

        Files.writeString(directory.resolve(name), content);
    }

    /**
     * Загружает конфигурацию из изолированных источников.
     */
    private TestConfig load() throws IOException {
        URL[] urls = {directory.toUri().toURL()};

        try (URLClassLoader classLoader =
                     new URLClassLoader(urls, null)) {

            return ConfigLoader.load(
                    TestConfig.class,
                    systemProperties,
                    environment,
                    directory,
                    classLoader
            );
        }
    }

    /**
     * Имитирует конфигурационный интерфейс потребителя.
     */
    public interface TestConfig extends Config {

        @Key("test.url")
        String url();

        @Key("test.timeout")
        @DefaultValue("30000")
        int timeout();

        @Key("test.enabled")
        @DefaultValue("true")
        boolean enabled();

        @Key("test.username")
        String username();

        @Key("test.password")
        String password();

        @Key("test.base-url")
        String baseUrl();

        @Key("test.viewport.width")
        int viewportWidth();

        @Key("test.navigation-timeout")
        int navigationTimeout();
    }
}