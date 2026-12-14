package io.github.v1adv1.qacore.gradle;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.tasks.compile.JavaCompile;
import org.gradle.api.tasks.testing.Test;
import org.gradle.api.tasks.testing.logging.TestExceptionFormat;

import java.util.HashMap;

/**
 * Плагин для централизованной настройки
 * продуктовых проектов автоматизации тестирования.
 */
public class QaCorePlugin implements Plugin<Project> {
    private static final String CORE_DEPENDENCY =
            PluginDependencies.get("core");

    private static final String JUNIT_BOM =
            PluginDependencies.get("junit.bom");

    private static final String ALLURE_JUNIT =
            PluginDependencies.get("allure.junit");

    private static final String ASPECTJ_WEAVER =
            PluginDependencies.get("aspectj.weaver");

    private static final String LOMBOK =
            PluginDependencies.get("lombok");

    /** Применяет общие настройки QA Core к проекту */
    @Override
    public void apply(Project project) {
        project.getPluginManager().apply("java");

        configureDependencies(project);
        configureJUnit(project);
        configureAllure(project);
        configureAllureReport(project);
        configureLombok(project);
        configureEncoding(project);
        configureSystemProperties(project);
        configureTestLogging(project);
    }

    /**
     * Подключает библиотеку QA Core.
     */
    private void configureDependencies(Project project) {
        project.getDependencies().add(
                "testImplementation",
                CORE_DEPENDENCY
        );
    }

    /**
     * Подключает зависимости JUnit и настраивает
     * запуск тестов через JUnit Platform.
     */
    private void configureJUnit(Project project) {
        var dependencies = project.getDependencies();

        dependencies.add(
                "testImplementation",
                dependencies.platform(JUNIT_BOM)
        );

        dependencies.add(
                "testImplementation",
                "org.junit.jupiter:junit-jupiter"
        );

        dependencies.add(
                "testRuntimeOnly",
                "org.junit.platform:junit-platform-launcher"
        );

        project.getTasks()
                .withType(Test.class)
                .configureEach(Test::useJUnitPlatform);
    }

    /**
     * Подключает Allure и AspectJ Agent для поддержки
     * аннотаций @Step и @Attachment.
     */
    private void configureAllure(Project project) {
        var dependencies = project.getDependencies();

        dependencies.add("testImplementation", ALLURE_JUNIT);

        var aspectjAgent = project.getConfigurations()
                .create("aspectjAgent", configuration -> {
                    configuration.setCanBeConsumed(false);
                    configuration.setCanBeResolved(true);
                    configuration.setTransitive(false);
                });

        dependencies.add(aspectjAgent.getName(), ASPECTJ_WEAVER);

        project.getTasks()
                .withType(Test.class)
                .configureEach(test -> {
                    JavaAgentArgumentProvider provider =
                            project.getObjects().newInstance(
                                    JavaAgentArgumentProvider.class
                            );

                    provider.getAgentFiles().from(aspectjAgent);

                    test.getJvmArgumentProviders().add(provider);
                });
    }

    /**
     * Подключает Lombok и обработчик его аннотаций
     * для основного и тестового кода.
     */
    private void configureLombok(Project project) {
        var dependencies = project.getDependencies();

        dependencies.add("compileOnly", LOMBOK);
        dependencies.add("annotationProcessor", LOMBOK);

        dependencies.add("testCompileOnly", LOMBOK);
        dependencies.add("testAnnotationProcessor", LOMBOK);
    }


    /**
     * Передаёт системные свойства в JVM тестов
     * с учётом Configuration Cache.
     * Исключает свойства, управляемые самим плагином.
     */
    private void configureSystemProperties(Project project) {
        var providers = project.getProviders();

        var systemProperties = providers
                .systemPropertiesPrefixedBy("")
                .get();

        var commandLineProperties = project.getGradle()
                .getStartParameter()
                .getSystemPropertiesArgs();

        var testProperties = new HashMap<String, String>();

        commandLineProperties.keySet().forEach(key -> {
            String value = systemProperties.get(key);

            if (value != null) {
                testProperties.put(key, value);
            }
        });

        testProperties.remove("allure.results.directory");

        project.getTasks().withType(Test.class)
                .configureEach(test -> test.systemProperties(testProperties));
    }

    /**
     * Настраивает кодировку UTF-8 для компиляции
     * Java-кода и выполнения тестов.
     */
    private void configureEncoding(Project project) {
        project.getTasks()
                .withType(JavaCompile.class)
                .configureEach(task ->
                        task.getOptions().setEncoding("UTF-8")
                );

        project.getTasks()
                .withType(Test.class)
                .configureEach(test ->
                        test.setDefaultCharacterEncoding("UTF-8")
                );
    }

    /**
     * Настраивает вывод результатов тестирования
     * и подробной информации об ошибках.
     */
    private void configureTestLogging(Project project) {
        project.getTasks()
                .withType(Test.class)
                .configureEach(test -> {
                    var logging = test.getTestLogging();

                    logging.events("passed", "skipped", "failed");

                    logging.setExceptionFormat(TestExceptionFormat.FULL);

                    logging.setShowExceptions(true);
                    logging.setShowCauses(true);
                    logging.setShowStackTraces(true);
                    logging.setShowStandardStreams(true);
                });
    }

    /**
     * Настраивает генерацию Allure-отчёта и единую
     * директорию результатов тестирования.
     */
    private void configureAllureReport(Project project) {
        project.getPluginManager().apply("io.qameta.allure-report");

        var resultsDirectory = project.getLayout()
                .getBuildDirectory()
                .dir("allure-results");

        project.getDependencies().add(
                "allureReport",
                project.files(resultsDirectory)
        );

        project.getTasks().withType(Test.class).configureEach(test -> {
            test.systemProperty(
                    "allure.results.directory",
                    resultsDirectory.get().getAsFile().getAbsolutePath()
            );
        });
    }
}