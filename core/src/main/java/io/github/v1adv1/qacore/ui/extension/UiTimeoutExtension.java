package io.github.v1adv1.qacore.ui.extension;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import io.github.v1adv1.qacore.config.ConfigLoader;
import io.github.v1adv1.qacore.ui.config.UiConfig;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/** Настраивает таймауты действий, навигации и проверок UI-тестов */
@Slf4j
public class UiTimeoutExtension implements BeforeAllCallback, BeforeEachCallback {

    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(UiTimeoutExtension.class);

    /** Устанавливает глобальный таймаут проверок один раз за прогон */
    @Override
    public void beforeAll(ExtensionContext context) {
        context.getRoot()
                .getStore(NAMESPACE)
                .computeIfAbsent("assertionTimeout", key -> {
                    UiConfig config = ConfigLoader.load(UiConfig.class);

                    PlaywrightAssertions.setDefaultAssertionTimeout(
                            config.assertionTimeout()
                    );

                    log.info(
                            "Запуск UI-тестов: stand={}, browser={}, headless={}, fullscreen={}",
                            ConfigLoader.getStand(),
                            config.browser(),
                            config.headless(),
                            config.fullscreen()
                    );

                    log.info(
                            "Таймауты UI: action={} ms, navigation={} ms, assertion={} ms",
                            config.timeout(),
                            config.navigationTimeout(),
                            config.assertionTimeout()
                    );

                    return config.assertionTimeout();
                });
    }

    /** Настраивает таймауты браузерного контекста перед каждым тестом */
    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        context.getExecutableInvoker().invoke(
                UiTimeoutExtension.class.getDeclaredMethod(
                        "configureTimeouts",
                        BrowserContext.class
                )
        );
    }

    /** Устанавливает таймауты действий и навигации */
    private static void configureTimeouts(BrowserContext context) {
        UiConfig config = ConfigLoader.load(UiConfig.class);
        context.setDefaultTimeout(config.timeout());
        context.setDefaultNavigationTimeout(config.navigationTimeout());
    }
}