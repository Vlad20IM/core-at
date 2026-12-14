package io.github.v1adv1.qacore.ui.integration.pages;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.PageInfo;
import io.github.v1adv1.qacore.ui.base.BasePage;
import io.qameta.allure.Step;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@PageInfo(title = "Авторизация")
public class LoginPage extends BasePage<LoginPage> {

    public LoginPage(Page page) {
        super(page);
    }

    @Override
    public void checkLoaded() {
        assertThat(getElement("h1")).hasText("Login");
    }

    @Step("Ввести имя пользователя: {username}")
    public LoginPage enterUsername(String username) {
        getElement("#username").fill(username);
        return self();
    }

    @Step("Выполнить авторизацию")
    public LoginPage clickLogin() {
        getElement("#login").click();
        return self();
    }
}