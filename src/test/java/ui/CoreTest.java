package ui;

import ui.annotation.UiTest;
import ui.base.Core;
import com.microsoft.playwright.Page;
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