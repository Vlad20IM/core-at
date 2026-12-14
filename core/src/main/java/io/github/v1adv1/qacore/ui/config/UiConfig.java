package io.github.v1adv1.qacore.ui.config;

import org.aeonbits.owner.Config;

/**
 * Настройки запуска браузера, браузерного контекста,
 * таймаутов и сбора артефактов UI-тестов.
 */
public interface UiConfig extends Config {

    // ==================== Browser ====================

    /** Тип браузера: chromium, firefox или webkit. */
    @Key("ui.browser")
    @DefaultValue("chromium")
    String browser();

    /** Запуск браузера без графического интерфейса. */
    @Key("ui.headless")
    @DefaultValue("true")
    boolean headless();

    /** Максимизация окна браузера в графическом режиме Chromium. */
    @Key("ui.fullscreen")
    @DefaultValue("false")
    boolean fullscreen();

    /** Задержка между действиями Playwright в миллисекундах. */
    @Key("ui.slow-mo")
    @DefaultValue("0")
    int slowMo();

    /** Канал браузера, например chrome или msedge. */
    @Key("ui.channel")
    String channel();

    /** Дополнительные аргументы запуска браузера. */
    @Key("ui.browser.args")
    @Separator(",")
    String[] browserArgs();

    /** Путь к исполняемому файлу браузера. */
    @Key("ui.browser.executable-path")
    String executablePath();

    /** Максимальное время запуска браузера в миллисекундах. */
    @Key("ui.browser.launch-timeout")
    @DefaultValue("30000")
    int launchTimeout();


    // ==================== Browser Context ====================

    /** Базовый URL тестового стенда. */
    @Key("ui.base-url")
    String baseUrl();

    /** Ширина области отображения страницы. */
    @Key("ui.viewport.width")
    @DefaultValue("1920")
    int viewportWidth();

    /** Высота области отображения страницы. */
    @Key("ui.viewport.height")
    @DefaultValue("1080")
    int viewportHeight();

    /** Игнорирование ошибок HTTPS-сертификатов. */
    @Key("ui.ignore-https-errors")
    @DefaultValue("false")
    boolean ignoreHttpsErrors();

    /** Разрешение скачивания файлов. */
    @Key("ui.accept-downloads")
    @DefaultValue("true")
    boolean acceptDownloads();


    // ==================== Timeouts ====================

    /** Таймаут выполнения действий в миллисекундах. */
    @Key("ui.timeout")
    @DefaultValue("30000")
    int timeout();

    /** Таймаут навигации в миллисекундах. */
    @Key("ui.navigation-timeout")
    @DefaultValue("30000")
    int navigationTimeout();

    /** Таймаут проверок Playwright в миллисекундах. */
    @Key("ui.assertion-timeout")
    @DefaultValue("5000")
    int assertionTimeout();


    // ==================== Allure Artifacts ====================

    /** Прикрепление скриншота при падении теста. */
    @Key("ui.artifacts.screenshot")
    @DefaultValue("true")
    boolean screenshotEnabled();

    /** Прикрепление URL страницы при падении теста. */
    @Key("ui.artifacts.page-url")
    @DefaultValue("true")
    boolean pageUrlEnabled();

    /** Прикрепление HTML страницы при падении теста. */
    @Key("ui.artifacts.page-source")
    @DefaultValue("true")
    boolean pageSourceEnabled();
}