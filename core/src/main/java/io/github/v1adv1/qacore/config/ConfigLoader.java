package io.github.v1adv1.qacore.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.aeonbits.owner.Config;
import org.aeonbits.owner.ConfigFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

/** Загружает конфигурацию проекта-потребителя с учётом выбранного стенда и приоритетов источников */
public final class ConfigLoader {
    /** Название базового файла настроек */
    private static final String CONFIG_FILE = "config.properties";
    /** Название базового файла переменных окружения */
    private static final String ENV_FILE = ".env";

    private ConfigLoader() {}

    /** Загружает конфигурацию проекта-потребителя */
    public static <T extends Config> T load(Class<T> configClass) {
        return load(
                configClass,
                System.getProperties(),
                System.getenv(),
                Path.of("").toAbsolutePath(),
                Thread.currentThread().getContextClassLoader()
        );
    }

    /** Для Unit тестов! */
    static <T extends Config> T load(
            Class<T> configClass,
            Properties systemProperties,
            Map<String, String> environment,
            Path workingDirectory,
            ClassLoader classLoader
    ) {
        Objects.requireNonNull(configClass);

        String stand = resolveStand(systemProperties, environment);

        Properties commonProperties =
                loadProperties(classLoader, CONFIG_FILE, false);

        Properties standProperties = stand.isEmpty()
                ? new Properties()
                : loadProperties(
                classLoader,
                "config." + stand + ".properties",
                true
        );

        Properties dotenvProperties =
                loadDotenv(configClass, workingDirectory, stand);

        Properties environmentProperties =
                mapEnvironment(configClass, environment::get);

        return ConfigFactory.create(
                configClass,
                systemProperties,
                environmentProperties,
                dotenvProperties,
                standProperties,
                commonProperties
        );
    }

    /** Возвращает выбранный стенд (Пустая строка означает базовую конфигурацию) */
    public static String getStand() {
        return resolveStand(System.getProperties(), System.getenv());
    }

    /** Определяет стенд из системных свойств или переменных окружения */
    private static String resolveStand(Properties systemProperties, Map<String, String> environment) {
        String stand = systemProperties.getProperty(
                "stand",
                environment.getOrDefault("STAND", "")
        ).trim();

        if (!stand.isEmpty() && !stand.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException("Некорректное название стенда: " + stand);
        }

        return stand;
    }

    /** Читает .properties из ресурсов проекта */
    private static Properties loadProperties(
            ClassLoader classLoader,
            String fileName,
            boolean required
    ) {
        Properties properties = new Properties();

        try (InputStream input = classLoader.getResourceAsStream(fileName)) {

            if (input == null) {
                if (required) {
                    throw new IllegalStateException("Файл конфигурации не найден: " + fileName);
                }

                return properties;
            }

            properties.load(new InputStreamReader(input, StandardCharsets.UTF_8));

            return properties;

        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось загрузить конфигурацию: " + fileName, e);
        }
    }

    /** Читает .env из рабочей директории */
    private static Properties loadDotenv(
            Class<? extends Config> configClass,
            Path workingDirectory,
            String stand
    ) {
        String fileName = stand.isEmpty()
                ? ENV_FILE
                : ENV_FILE + "." + stand;

        Path file = workingDirectory
                .resolve(fileName)
                .toAbsolutePath();

        if (Files.notExists(file)) {
            return new Properties();
        }

        Dotenv dotenv = Dotenv.configure()
                .directory(file.getParent().toString())
                .filename(fileName)
                .load();

        Map<String, String> values = new HashMap<>();

        dotenv.entries(Dotenv.Filter.DECLARED_IN_ENV_FILE)
                .forEach(entry ->
                        values.put(entry.getKey(), entry.getValue())
                );

        return mapEnvironment(configClass, values::get);
    }

    /** Сопоставляет ENV-переменные с ключами Owner */
    private static Properties mapEnvironment(
            Class<? extends Config> configClass,
            Function<String, String> valueProvider
    ) {
        Properties properties = new Properties();

        for (Method method : configClass.getMethods()) {
            Config.Key annotation =
                    method.getAnnotation(Config.Key.class);

            if (annotation == null) {
                continue;
            }

            String key = annotation.value();
            String value = valueProvider.apply(key
                        .replace('.', '_')
                        .replace('-', '_')
                        .toUpperCase(Locale.ROOT)
            );

            if (value != null) {
                properties.setProperty(key, value);
            }
        }

        return properties;
    }
}
