package io.github.v1adv1.qacore.ui.extension;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import io.github.v1adv1.qacore.ui.config.UiConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.*;

/**
 * Проверяет надёжность и независимость
 * сбора артефактов UI-тестов.
 */
class UiArtifactsExtensionTest {

    private Page page;
    private UiConfig config;

    @BeforeEach
    void setUp() {
        page = mock(Page.class);
        config = mock(UiConfig.class);

        when(page.isClosed()).thenReturn(false);
        when(page.screenshot()).thenReturn(new byte[]{1, 2, 3});
        when(page.url()).thenReturn("https://example.com");
        when(page.content()).thenReturn("<html>Test</html>");

        when(config.screenshotEnabled()).thenReturn(true);
        when(config.pageUrlEnabled()).thenReturn(true);
        when(config.pageSourceEnabled()).thenReturn(true);
    }

    @Test
    void shouldCollectAllArtifacts() {
        UiArtifactsExtension.attachArtifacts(page, config);

        verify(page).screenshot();
        verify(page).url();
        verify(page).content();
    }

    @Test
    void shouldContinueAfterScreenshotFailure() {
        when(page.screenshot())
                .thenThrow(new PlaywrightException("Screenshot failed"));

        assertThatCode(() ->
                UiArtifactsExtension.attachArtifacts(page, config)
        ).doesNotThrowAnyException();

        verify(page).screenshot();
        verify(page).url();
        verify(page).content();
    }

    @Test
    void shouldContinueAfterPageUrlFailure() {
        when(page.url())
                .thenThrow(new PlaywrightException("Page URL failed"));

        assertThatCode(() ->
                UiArtifactsExtension.attachArtifacts(page, config)
        ).doesNotThrowAnyException();

        verify(page).screenshot();
        verify(page).url();
        verify(page).content();
    }

    @Test
    void shouldHandlePageSourceFailure() {
        when(page.content())
                .thenThrow(new PlaywrightException("Page source failed"));

        assertThatCode(() ->
                UiArtifactsExtension.attachArtifacts(page, config)
        ).doesNotThrowAnyException();

        verify(page).screenshot();
        verify(page).url();
        verify(page).content();
    }

    @Test
    void shouldHandleAllArtifactsFailure() {
        when(page.screenshot())
                .thenThrow(new PlaywrightException("Screenshot failed"));

        when(page.url())
                .thenThrow(new PlaywrightException("Page URL failed"));

        when(page.content())
                .thenThrow(new PlaywrightException("Page source failed"));

        assertThatCode(() ->
                UiArtifactsExtension.attachArtifacts(page, config)
        ).doesNotThrowAnyException();

        verify(page).screenshot();
        verify(page).url();
        verify(page).content();
    }

    @Test
    void shouldSkipClosedPage() {
        when(page.isClosed()).thenReturn(true);

        UiArtifactsExtension.attachArtifacts(page, config);

        verify(page).isClosed();
        verifyNoMoreInteractions(page);
        verifyNoInteractions(config);
    }

    @Test
    void shouldSkipDisabledScreenshot() {
        when(config.screenshotEnabled()).thenReturn(false);

        UiArtifactsExtension.attachArtifacts(page, config);

        verify(page, never()).screenshot();
        verify(page).url();
        verify(page).content();
    }

    @Test
    void shouldSkipDisabledPageUrl() {
        when(config.pageUrlEnabled()).thenReturn(false);

        UiArtifactsExtension.attachArtifacts(page, config);

        verify(page).screenshot();
        verify(page, never()).url();
        verify(page).content();
    }

    @Test
    void shouldSkipDisabledPageSource() {
        when(config.pageSourceEnabled()).thenReturn(false);

        UiArtifactsExtension.attachArtifacts(page, config);

        verify(page).screenshot();
        verify(page).url();
        verify(page, never()).content();
    }

    @Test
    void shouldSkipAllDisabledArtifacts() {
        when(config.screenshotEnabled()).thenReturn(false);
        when(config.pageUrlEnabled()).thenReturn(false);
        when(config.pageSourceEnabled()).thenReturn(false);

        UiArtifactsExtension.attachArtifacts(page, config);

        verify(page).isClosed();
        verifyNoMoreInteractions(page);
    }
}