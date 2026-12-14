package io.github.v1adv1.qacore.gradle;

import java.io.IOException;
import java.util.Properties;

/**
 * Предоставляет координаты зависимостей,
 * сформированные при сборке Gradle-плагина.
 */
final class PluginDependencies {

    private static final String RESOURCE = "/qa-core-dependencies.properties";
    private static final Properties PROPERTIES = load();

    private PluginDependencies() {
    }

    /**
     * Возвращает координаты зависимости по ключу.
     *
     * @param key ключ зависимости
     * @return координаты зависимости
     */
    static String get(String key) {
        String value = PROPERTIES.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Не найдена зависимость: " + key
            );
        }

        return value;
    }

    /**
     * Загружает зависимости из ресурсов плагина.
     */
    private static Properties load() {
        try (var input = PluginDependencies.class
                .getResourceAsStream(RESOURCE)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Не найден ресурс: " + RESOURCE
                );
            }

            var properties = new Properties();
            properties.load(input);

            return properties;

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Не удалось загрузить зависимости плагина",
                    e
            );
        }
    }
}