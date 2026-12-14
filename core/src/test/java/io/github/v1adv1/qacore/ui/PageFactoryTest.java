package io.github.v1adv1.qacore.ui;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.PageInfo;
import io.github.v1adv1.qacore.ui.annotation.UiTest;
import io.github.v1adv1.qacore.ui.base.BasePage;
import io.github.v1adv1.qacore.ui.factory.PageFactory;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions
        .PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@UiTest
public class PageFactoryTest {

    @Test
    void shouldCreatePage(Page page) {
        page.setContent("<h1>Example Page</h1>");

        ExamplePage examplePage =
                PageFactory.create(page, ExamplePage.class);

        assertNotNull(examplePage);
        assertSame(page, examplePage.page());
    }

    @Test
    void shouldReadPageTitle() {
        assertEquals(
                "Тестовая страница",
                PageFactory.getPageTitle(ExamplePage.class)
        );
    }

    @Test
    void shouldRejectPageWithoutAnnotation(Page page) {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> PageFactory.create(
                        page, WithoutAnnotationPage.class
                )
        );

        assertTrue(exception.getMessage().contains("@PageInfo"));
    }

    @Test
    void shouldRejectEmptyTitle(Page page) {
        assertThrows(
                IllegalStateException.class,
                () -> PageFactory.create(
                        page, EmptyTitlePage.class
                )
        );
    }

    @Test
    void shouldCheckPageIsLoaded(Page page) {
        page.setContent("<h1>Wrong Page</h1>");

        assertThrows(
                AssertionError.class,
                () -> PageFactory.create(
                        page, ExamplePage.class
                )
        );
    }

    @PageInfo(title = "Тестовая страница")
    public static class ExamplePage extends BasePage<ExamplePage> {

        public ExamplePage(Page page) {
            super(page);
        }

        @Override
        public void checkLoaded() {
            assertThat(getElement("h1"))
                    .hasText("Example Page");
        }
    }

    public static class WithoutAnnotationPage extends BasePage<WithoutAnnotationPage> {
        public WithoutAnnotationPage(Page page) {
            super(page);
        }

        @Override
        public void checkLoaded() {
        }
    }

    @PageInfo(title = "")
    public static class EmptyTitlePage extends BasePage<EmptyTitlePage> {
        public EmptyTitlePage(Page page) {
            super(page);
        }

        @Override
        public void checkLoaded() {
        }
    }
}