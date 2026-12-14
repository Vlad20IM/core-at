package io.github.v1adv1.qacore.ui.integration.components;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.ComponentInfo;
import io.github.v1adv1.qacore.ui.base.BaseComponent;
import io.qameta.allure.Step;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@ComponentInfo(title = "Таблица рисков")
public class RisksTable extends BaseComponent<RisksTable> {

    public RisksTable(Page page) {
        super(page, "#risks-table");
    }

    @Step("Изменить название риска: {name}")
    public RisksTable editName(String name) {
        getElement(".name").fill(name);
        return self();
    }

    @Step("Изменить влияние риска: {impact}")
    public RisksTable editImpact(String impact) {
        getElement(".impact").fill(impact);
        return self();
    }

    @Step("Проверить название риска: {expected}")
    public RisksTable checkName(String expected) {
        assertThat(getElement(".name")).hasValue(expected);
        return self();
    }

    @Step("Проверить влияние риска: {expected}")
    public RisksTable checkImpact(String expected) {
        assertThat(getElement(".impact")).hasValue(expected);
        return self();
    }
}
