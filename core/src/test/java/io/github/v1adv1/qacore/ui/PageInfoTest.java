package io.github.v1adv1.qacore.ui;

import io.github.v1adv1.qacore.ui.annotation.PageInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PageInfoTest {

    @Test
    void shouldReadPageTitle() {
        PageInfo pageInfo = ExamplePage.class.getAnnotation(PageInfo.class);

        assertNotNull(pageInfo);
        assertEquals("Тестовая страница", pageInfo.title());
    }

    @Test
    void shouldNotInheritPageInfo() {
        assertNull(
                ChildPage.class.getAnnotation(PageInfo.class)
        );
    }

    @PageInfo(title = "Тестовая страница")
    private static class ExamplePage {
    }

    private static class ChildPage extends ExamplePage {
    }
}