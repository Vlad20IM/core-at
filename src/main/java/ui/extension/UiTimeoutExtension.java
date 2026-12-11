package ui.extension;

import com.microsoft.playwright.BrowserContext;
import ui.config.ConfigLoader;
import ui.config.UiConfig;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Применяет настройки таймаутов к контексту каждого UI-теста.
 */
public class UiTimeoutExtension implements BeforeEachCallback {

    /**
     * Настраивает таймауты перед выполнением теста.
     */
    @Override
    public void beforeEach(ExtensionContext context)
            throws Exception {

        context.getExecutableInvoker()
                .invoke(UiTimeoutExtension.class.getDeclaredMethod("configureTimeouts", BrowserContext.class));
    }

    /**
     * Устанавливает таймауты операций и навигации.
     */
    private static void configureTimeouts(BrowserContext context) {
        UiConfig config = ConfigLoader.load(UiConfig.class);

        context.setDefaultTimeout(config.timeout());
        context.setDefaultNavigationTimeout(config.navigationTimeout());
    }
}