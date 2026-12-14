package io.github.v1adv1.qacore.ui.extension;

import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionConfigurationException;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Проверяет жизненный цикл экземпляров UI-тестов.
 * Защищает BaseUiTest от совместного использования
 * поля Page несколькими тестами.
 */
public class UiTestLifecycleExtension implements BeforeAllCallback {

    /** Проверяет использование жизненного цикла PER_METHOD */
    @Override
    public void beforeAll(ExtensionContext context) {
        TestInstance.Lifecycle lifecycle = context
                .getTestInstanceLifecycle()
                .orElse(TestInstance.Lifecycle.PER_METHOD);

        if (lifecycle != TestInstance.Lifecycle.PER_METHOD) {
            throw new ExtensionConfigurationException(
                    "BaseUiTest поддерживает только PER_METHOD. "
                            + "Класс: "
                            + context.getRequiredTestClass().getName()
            );
        }
    }
}