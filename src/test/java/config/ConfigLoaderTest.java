package config;

import org.junit.jupiter.api.Test;
import ui.config.ConfigLoader;
import ui.config.UiConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConfigLoaderTest {

    @Test
    void shouldLoadDefaultConfig() {
        UiConfig config = ConfigLoader.load(UiConfig.class);

        assertEquals("dev", ConfigLoader.getStand());
        assertEquals("https://dev.example.com", config.baseUrl());

        assertEquals("chromium", config.browser());
        assertTrue(config.headless());
        assertEquals(1920, config.viewportWidth());
        assertEquals(1080, config.viewportHeight());
        assertEquals(15000, config.timeout());

        assertEquals(30000, config.navigationTimeout());
    }

    @Test
    void shouldLoadSelectedStand() {
        UiConfig config = ConfigLoader.load(UiConfig.class);

        System.out.println("Stand: " + ConfigLoader.getStand());
        System.out.println("Base URL: " + config.baseUrl());
        System.out.println("Browser: " + config.browser());
        System.out.println("Headless: " + config.headless());
        System.out.println("Timeout: " + config.timeout());
        System.out.println("Navigation timeout: " + config.navigationTimeout());
    }
}