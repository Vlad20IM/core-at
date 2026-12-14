package io.github.v1adv1.qacore.ui.reporting;

import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;

import java.io.ByteArrayInputStream;

public final class UiAttachments {

    private UiAttachments() {
    }


    /** Прикрепляет скриншот текущей страницы */
    public static void screenshot(Page page) {
        Allure.addAttachment(
                "Screenshot",
                "image/png",
                new ByteArrayInputStream(page.screenshot()),
                ".png"
        );
    }

    /** Прикрепляет текущий URL страницы */
    public static void pageUrl(Page page) {
        Allure.addAttachment(
                "Page URL",
                "text/plain",
                page.url(),
                ".txt"
        );
    }

    /** Прикрепляет текущее HTML-содержимое страницы */
    public static void pageSource(Page page) {
        Allure.addAttachment(
                "Page Source",
                "text/html",
                page.content(),
                ".html"
        );
    }
}
