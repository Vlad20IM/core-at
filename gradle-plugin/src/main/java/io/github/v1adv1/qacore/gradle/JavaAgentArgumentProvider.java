package io.github.v1adv1.qacore.gradle;

import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.tasks.Classpath;
import org.gradle.process.CommandLineArgumentProvider;

import java.util.List;

/**
 * Формирует аргументы JVM для подключения Java Agent.
 * Поддерживает ленивое разрешение зависимостей.
 */
public abstract class JavaAgentArgumentProvider
        implements CommandLineArgumentProvider {

    /**
     * Возвращает файлы Java Agent,
     * отслеживаемые Gradle как входные данные задачи.
     */
    @Classpath
    public abstract ConfigurableFileCollection getAgentFiles();

    /**
     * Формирует аргумент подключения Java Agent.
     */
    @Override
    public Iterable<String> asArguments() {
        return List.of(
                "-javaagent:" +
                        getAgentFiles().getSingleFile().getAbsolutePath()
        );
    }
}