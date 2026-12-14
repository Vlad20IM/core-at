package io.github.v1adv1.qacore.ui;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.ComponentInfo;
import io.github.v1adv1.qacore.ui.annotation.PageInfo;
import io.github.v1adv1.qacore.ui.annotation.UiTest;
import io.github.v1adv1.qacore.ui.base.BaseComponent;
import io.github.v1adv1.qacore.ui.base.BasePage;
import io.github.v1adv1.qacore.ui.factory.PageFactory;
import io.qameta.allure.Step;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static com.microsoft.playwright.assertions
        .PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertSame;

@UiTest
public class BaseComponentTest {

    @Test
    void shouldSupportComponentActions(Page page) {
        page.setContent("""
                <h1>Example Page</h1>

                <div id="first">
                    <input class="name">
                    <input class="value">
                </div>

                <div id="second">
                    <input class="name">
                    <input class="value">
                </div>
                """);

        ExamplePage examplePage = PageFactory.create(page, ExamplePage.class);

        ExamplePage result = examplePage
                .form(form -> form
                        .enterName("Risk")
                        .enterValue("High")
                )
                .checkTitle();

        assertSame(examplePage, result);

        assertThat(page.locator("#first .name"))
                .hasValue("");

        assertThat(page.locator("#first .value"))
                .hasValue("");

        assertThat(page.locator("#second .name"))
                .hasValue("Risk");

        assertThat(page.locator("#second .value"))
                .hasValue("High");
    }

    @PageInfo(title = "Тестовая страница")
    public static class ExamplePage extends BasePage<ExamplePage> {

        private final FormComponent form;

        public ExamplePage(Page page) {
            super(page);
            this.form = new FormComponent(page);
        }

        @Override
        public void checkLoaded() {
            assertThat(getElement("h1")).hasText("Example Page");
        }

        /** Выполняет действия внутри формы. */
        public ExamplePage form(Consumer<FormComponent> actions) {
            return withComponent(form, actions);
        }

        /** Проверяет заголовок страницы. */
        public ExamplePage checkTitle() {
            checkLoaded();
            return self();
        }
    }

    @ComponentInfo(title = "Форма редактирования")
    public static class FormComponent extends BaseComponent<FormComponent> {

        public FormComponent(Page page) {
            super(page, "#second");
        }

        /** Заполняет название. */
        @Step("Заполнить название: {name}")
        public FormComponent enterName(String name) {
            getElement(".name").fill(name);
            return self();
        }

        /** Заполняет значение. */
        @Step("Заполнить значение: {value}")
        public FormComponent enterValue(String value) {
            getElement(".value").fill(value);
            return self();
        }
    }
}
