package io.github.v1adv1.qacore.gradle;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Функциональные тесты Gradle-плагина QA Core.
 */
class QaCorePluginTest {

    @TempDir
    Path projectDir;

    @BeforeEach
    void setUp() throws IOException {
        copyResource("settings.gradle");
        copyResource("build.gradle");

        Path testDirectory = projectDir.resolve("src/test/java");
        Files.createDirectories(testDirectory);

        copyResource("src/test/java/SystemPropertiesProbeTest.java");
    }

    @Test
    void shouldApplyJavaPlugin() {
        verifyTask("verifyPlugin");
    }

    @Test
    void shouldAddCoreDependency() {
        verifyTask("verifyCoreDependency");
    }

    @Test
    void shouldConfigureJUnit() {
        verifyTask("verifyJUnit");
    }

    @Test
    void shouldConfigureAllure() {
        verifyTask("verifyAllure");
    }

    @Test
    void shouldConfigureLombok() {
        verifyTask("verifyLombok");
    }

    @Test
    void shouldForwardSystemProperties() {
        verifyTask(
                "verifySystemProperties",
                "-Dstand=qa-2",
                "-Dui.headless=false",
                "-Dui.timeout=5000",
                "-Dapi.timeout=10000",
                "-Ddb.schema=test",
                "-Dkafka.topic=events",
                "-Dcustom.property=value"
        );
    }

    @Test
    void shouldConfigureEncoding() {
        verifyTask("verifyEncoding");
    }

    @Test
    void shouldConfigureTestLogging() {
        verifyTask("verifyTestLogging");
    }

    @Test
    void shouldConfigureAllureReport() {
        verifyTask("verifyAllureReport");
    }

    /**
     * Проверяет настройку Allure при изменённой директории сборки.
     */
    @Test
    void shouldConfigureAllureWithCustomBuildDirectory() {
        verifyTask(
                "verifyAllureReport",
                "-PcustomBuildDirectory=custom-build"
        );
    }

    /**
     * Проверяет, что системное свойство не переопределяет
     * установленную плагином директорию Allure Results.
     */
    @Test
    void shouldPreserveAllureResultsDirectory() {
        verifyTask(
                "verifyAllureReport",
                "-Dallure.results.directory=another-directory"
        );
    }

    @Test
    void shouldRefreshSystemPropertiesWithConfigurationCache() {
        var first = runWithConfigurationCache(
                "-Dstand=qa-2",
                "-Dui.timeout=15000"
        );

        assertThat(first.getOutput())
                .contains(
                        "Configuration cache entry stored.",
                        "PROBE_STAND=qa-2",
                        "PROBE_TIMEOUT=15000"
                );

        var second = runWithConfigurationCache(
                "-Dstand=qa-2",
                "-Dui.timeout=15000"
        );

        assertThat(second.getOutput())
                .contains(
                        "Reusing configuration cache.",
                        "PROBE_STAND=qa-2",
                        "PROBE_TIMEOUT=15000"
                );

        var third = runWithConfigurationCache(
                "-Dstand=dev",
                "-Dui.timeout=3000"
        );

        assertThat(third.getOutput())
                .contains(
                        "PROBE_STAND=dev",
                        "PROBE_TIMEOUT=3000"
                );

        var fourth = runWithConfigurationCache();

        assertThat(fourth.getOutput())
                .contains(
                        "PROBE_STAND=absent",
                        "PROBE_TIMEOUT=absent"
                );
    }

    /**
     * Запускает тестовый проект с Configuration Cache
     */
    private BuildResult runWithConfigurationCache(String... additionalArguments) {
        List<String> arguments = new ArrayList<>(List.of(
                "verifyConfigurationCache",
                "--configuration-cache",
                "--rerun-tasks",
                "--stacktrace",
                "-PqaCoreTestRepository="
                        + System.getProperty("qaCoreTestRepository")
        ));

        arguments.addAll(List.of(additionalArguments));

        return GradleRunner.create()
                .withProjectDir(projectDir.toFile())
                .withPluginClasspath()
                .withArguments(arguments)
                .build();
    }

    /**
     * Запускает проверочную задачу и проверяет её успешное выполнение.
     */
    private void verifyTask(String taskName, String... additionalArguments) {
        List<String> arguments = new ArrayList<>();

        arguments.add(taskName);
        arguments.addAll(Arrays.asList(additionalArguments));
        arguments.add("--stacktrace");

        BuildResult result = createRunner(arguments.toArray(String[]::new))
                .build();

        assertThat(result.task(":" + taskName))
                .isNotNull()
                .extracting(task -> task.getOutcome())
                .isEqualTo(TaskOutcome.SUCCESS);
    }

    /**
     * Копирует файл тестового проекта во временную директорию.
     */
    private void copyResource(String fileName) throws IOException {
        String resourcePath = "/consumer/" + fileName;

        try (InputStream input = getClass()
                .getResourceAsStream(resourcePath)) {

            if (input == null) {
                throw new IOException(
                        "Тестовый ресурс не найден: " + resourcePath
                );
            }

            Files.copy(input, projectDir.resolve(fileName));
        }
    }

    /**
     * Создаёт GradleRunner с настроенным тестовым Maven-репозиторием.
     */
    private GradleRunner createRunner(String... arguments) {
        List<String> args = new ArrayList<>(Arrays.asList(arguments));

        args.add("-PqaCoreTestRepository=" + System.getProperty("qaCoreTestRepository"));

        return GradleRunner.create()
                .withProjectDir(projectDir.toFile())
                .withPluginClasspath()
                .withArguments(args);
    }
}