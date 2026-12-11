package ui.config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.ConfigFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/** Универсальный загрузчик конфигураций */
public class ConfigLoader {
    private static final String DEFAULT_STAND = "dev";
    private static final String CONFIG_FILE = "config.properties";

    private ConfigLoader() {
    }

    /** Загружает конфигурацию с учётом выбранного стенда приоритетов источников настроек */
    public static <T extends Config> T load(Class<T> configClass) {
        return ConfigFactory.create(
                configClass,
                System.getProperties(),
                System.getenv(),
                loadProperties(".env." + getStand()),
                loadProperties(CONFIG_FILE)
        );
    }

    /** Определяет целевой стенд */
    public static String getStand() {
        return System.getProperty(
                "stand",
                System.getenv().getOrDefault("STAND", DEFAULT_STAND)
        );
    }

    /**
     * Загружает файл конфигурации из classpath.
     * Если файл отсутствует, возвращает пустые настройки.
     */
    private static Properties loadProperties(String fileName) {
        Properties properties = new Properties();

        try (InputStream input = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(fileName)) {

            if (input != null) {
                properties.load(input);
            }

            return properties;

        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось загрузить конфигурацию: " + fileName, e);
        }
    }
}
