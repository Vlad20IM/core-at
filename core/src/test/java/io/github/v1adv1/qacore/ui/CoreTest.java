package io.github.v1adv1.qacore.ui;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.UiTest;
import io.github.v1adv1.qacore.ui.base.Core;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

@UiTest
class CoreTest {

    @Test
    void shouldSupportFluentChain(Page page) {
        ExampleObject object = new ExampleObject(page);

        ExampleObject result = object
                .firstAction()
                .secondAction();

        assertSame(object, result);
        assertSame(page, result.page());
    }

    private static class ExampleObject
            extends Core<ExampleObject> {

        protected ExampleObject(Page page) {
            super(page);
        }

        public ExampleObject firstAction() {
            return self();
        }

        public ExampleObject secondAction() {
            return self();
        }
    }
}