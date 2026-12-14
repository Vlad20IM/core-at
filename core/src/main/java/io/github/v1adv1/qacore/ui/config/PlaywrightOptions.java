package io.github.v1adv1.qacore.ui.config;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.junit.Options;
import com.microsoft.playwright.junit.OptionsFactory;
import io.github.v1adv1.qacore.config.ConfigLoader;
import lombok.extern.slf4j.Slf4j;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Формирует настройки запуска браузера и создания браузерного контекста */
@Slf4j
public class PlaywrightOptions implements OptionsFactory {

    /** Загружает конфигурацию UI и формирует настройки Playwright */
    @Override
    public Options getOptions() {
        UiConfig config = ConfigLoader.load(UiConfig.class);

        log.debug(
                "Настройки браузера: browser={}, headless={}, fullscreen={}",
                config.browser(),
                config.headless(),
                config.fullscreen()
        );

        return createOptions(config);
    }

    /** Формирует настройки Playwright из переданной конфигураци */
    public Options createOptions(UiConfig config) {
        return new Options()
                .setBrowserName(config.browser())
                .setHeadless(config.headless())
                .setLaunchOptions(createLaunchOptions(config))
                .setContextOptions(createContextOptions(config));
    }

    /**
     * Формирует настройки запуска браузера.
     */
    private BrowserType.LaunchOptions createLaunchOptions(UiConfig config) {
        BrowserType.LaunchOptions options =
                new BrowserType.LaunchOptions()
                        .setHeadless(config.headless())
                        .setSlowMo(config.slowMo())
                        .setTimeout(config.launchTimeout());

        if (hasValue(config.channel())) {
            options.setChannel(config.channel());
        }

        if (hasValue(config.executablePath())) {
            options.setExecutablePath(
                    Path.of(config.executablePath())
            );
        }

        List<String> args = new ArrayList<>();

        if (config.browserArgs() != null) {
            Arrays.stream(config.browserArgs())
                    .map(String::trim)
                    .filter(arg -> !arg.isEmpty())
                    .forEach(args::add);
        }

        if (config.fullscreen()
                && !config.headless()
                && "chromium".equals(config.browser())
                && !args.contains("--start-maximized")) {

            args.add("--start-maximized");
        }

        if (!args.isEmpty()) {
            options.setArgs(args);
        }

        return options;
    }

    /**
     * Формирует настройки браузерного контекста.
     */
    private Browser.NewContextOptions createContextOptions(UiConfig config) {
        Browser.NewContextOptions options =
                new Browser.NewContextOptions()
                        .setIgnoreHTTPSErrors(config.ignoreHttpsErrors())
                        .setAcceptDownloads(config.acceptDownloads());

        if (hasValue(config.baseUrl())) options.setBaseURL(config.baseUrl());


        if (config.fullscreen()) {
            options.setViewportSize(null);
        } else {
            options.setViewportSize(
                    config.viewportWidth(),
                    config.viewportHeight()
            );
        }

        return options;
    }

    /**
     * Проверяет наличие непустого значения.
     */
    private boolean hasValue(String value) {
        return value != null && !value.isBlank();
    }
}
