package ui.config;

import org.aeonbits.owner.Config;

public interface UiConfig extends Config {

    @Key("ui.browser")
    @DefaultValue("chromium")
    String browser();

    @Key("ui.headless")
    @DefaultValue("true")
    boolean headless();

    @Key("ui.base-url")
    String baseUrl();

    @Key("ui.viewport.width")
    @DefaultValue("1920")
    int viewportWidth();

    @Key("ui.viewport.height")
    @DefaultValue("1080")
    int viewportHeight();

    @Key("ui.timeout")
    @DefaultValue("30000")
    int timeout();

    @Key("ui.navigation-timeout")
    @DefaultValue("30000")
    int navigationTimeout();

    @Key("ui.artifacts.screenshot")
    @DefaultValue("true")
    boolean screenshotEnabled();

    @Key("ui.artifacts.page-url")
    @DefaultValue("true")
    boolean pageUrlEnabled();

    @Key("ui.artifacts.page-source")
    @DefaultValue("true")
    boolean pageSourceEnabled();
}
