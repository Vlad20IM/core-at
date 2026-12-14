package io.github.v1adv1.qacore.ui.extension;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.config.ConfigLoader;
import io.github.v1adv1.qacore.ui.config.UiConfig;
import io.github.v1adv1.qacore.ui.reporting.UiAttachments;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.LifecycleMethodExecutionExceptionHandler;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;

/** Собирает диагностические артефакты при падении UI-теста до закрытия ресурсов Playwright */
@Slf4j
public class UiArtifactsExtension implements TestExecutionExceptionHandler, LifecycleMethodExecutionExceptionHandler {

    /** Обрабатывает ошибку тестового метода */
    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        handleFailure(context, throwable);
    }

    /** Обрабатывает ошибку подготовки теста */
    @Override
    public void handleBeforeEachMethodExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        handleFailure(context, throwable);
    }

    /** Обрабатывает ошибку завершения теста */
    @Override
    public void handleAfterEachMethodExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        handleFailure(context, throwable);
    }

    /** Собирает артефакты и пробрасывает исходную ошибку */
    private void handleFailure(ExtensionContext context, Throwable throwable) throws Throwable {
        try {
            context.getExecutableInvoker()
                    .invoke(UiArtifactsExtension.class.getDeclaredMethod("attachArtifacts", Page.class));
        } catch (Exception e) {
            throwable.addSuppressed(e);
        }

        throw throwable;
    }

    /**
     * Собирает артефакты согласно конфигурации UI.
     */
    private static void attachArtifacts(Page page) {
        attachArtifacts(page, ConfigLoader.load(UiConfig.class));
    }

    /**
     * Независимо собирает каждый включённый артефакт.
     */
    public static void attachArtifacts(Page page, UiConfig config) {
        if (page.isClosed()) {
            return;
        }

        if (config.screenshotEnabled()) {
            attachSafely(() -> UiAttachments.screenshot(page));
        }

        if (config.pageUrlEnabled()) {
            attachSafely(() -> UiAttachments.pageUrl(page));
        }

        if (config.pageSourceEnabled()) {
            attachSafely(() -> UiAttachments.pageSource(page));
        }
    }

    /** Выполняет сбор артефакта независимо от остальных */
    private static void attachSafely(Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            log.warn("Не удалось прикрепить артефакт UI-теста", e);
        }
    }
}