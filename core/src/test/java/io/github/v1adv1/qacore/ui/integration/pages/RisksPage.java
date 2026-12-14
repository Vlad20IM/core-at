package io.github.v1adv1.qacore.ui.integration.pages;


import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.PageInfo;
import io.github.v1adv1.qacore.ui.base.BasePage;
import io.github.v1adv1.qacore.ui.integration.components.RisksTable;
import io.qameta.allure.Step;

import java.util.function.Consumer;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@PageInfo(title = "Реестр рисков")
public class RisksPage extends BasePage<RisksPage> {

    private final RisksTable table;

    public RisksPage(Page page) {
        super(page);
        this.table = new RisksTable(page);
    }

    @Override
    public void checkLoaded() {
        assertThat(getElement("h1")).hasText("Risks");
    }

    /** Выполняет действия в таблице рисков. */
    public RisksPage table(Consumer<RisksTable> actions) {
        return withComponent(table, actions);
    }

    @Step("Проверить пользователя: {expected}")
    public RisksPage checkUsername(String expected) {
        assertThat(getElement("#current-user")).hasText(expected);
        return self();
    }

    @Step("Сохранить изменения")
    public RisksPage clickSave() {
        getElement("#save").click();
        return self();
    }

    @Step("Проверить успешное сохранение")
    public RisksPage checkSuccessNotification() {
        assertThat(getElement("#notification")).hasText("Saved");
        return self();
    }
}