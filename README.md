# QA Core Framework

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=flat-square)
![Gradle](https://img.shields.io/badge/Gradle-9.8.0-02303A?style=flat-square)
![Playwright](https://img.shields.io/badge/Playwright-1.65.2-2EAD33?style=flat-square)
![JUnit](https://img.shields.io/badge/JUnit-6.0.0-25A162?style=flat-square)
![Allure%20Report](https://img.shields.io/badge/Allure%20Report-3-FF6B35?style=flat-square)

QA Core — переиспользуемый Java-фреймворк для автоматизации тестирования. Предоставляет общую инфраструктуру UI-тестов на Playwright и JUnit, конфигурацию, Fluent API и интеграцию с Allure.

## 🧭 Содержание

- ✨ [Возможности](#возможности)
- 🛠️ [Технологический стек](#технологический-стек)
- 📋 [Требования](#требования)
- 🔌 [Подключение](#подключение)
- 🗂️ [Структура проекта](#структура-проекта)
- ⚙️ [Конфигурация](#конфигурация)
- 🖥️ [Настройки UI](#настройки-ui)
- 🧪 [Написание тестов](#написание-тестов)
- 📄 [Page Object и компоненты](#page-object-и-компоненты)
- 🧰 [CoreOperations](#coreoperations)
- ⚡ [Параллельное выполнение](#параллельное-выполнение)
- 📊 [Allure](#allure)
- 📝 [Логирование](#логирование)
- ▶️ [Запуск тестов](#запуск-тестов)
- 🔍 [Проверка Core Framework](#проверка-core-framework)

---

<a id="возможности"></a>
<details>
<summary><strong>✨ Возможности</strong></summary>

- Централизованное подключение зависимостей через Gradle Convention Plugin.
- Параллельный запуск UI-тестов с изоляцией браузерных контекстов.
- Настройка браузера, таймаутов и стендов без изменения Core.
- Типизированные Page Object и переиспользуемые компоненты с Fluent API.
- Автоматический сбор диагностических артефактов при падении теста.
- Генерация Allure Report 3.
- Загрузка пользовательских конфигураций через Owner.

</details>

---

<a id="технологический-стек"></a>
<details>
<summary><strong>🛠️ Технологический стек</strong></summary>

| Технология | Версия | Назначение |
|---|---|---|
| Gradle | 9.8.0 | Сборка и запуск |
| Playwright | 1.65.2 | UI-автоматизация |
| JUnit | 6.0.0 | Тестовый фреймворк |
| Owner | 1.0.12 | Конфигурация |
| dotenv-java | 3.2.0 | Загрузка `.env` |
| AssertJ | 3.27.3 | Проверки значений |
| Allure Java | 2.29.1 | Результаты тестирования |
| Allure Gradle Plugin | 4.3.0 | Allure Report 3 |
| AspectJ | 1.9.22.1 | Поддержка `@Step` и `@Attachment` |
| Lombok | 1.18.42 | Генерация вспомогательного кода |
| SLF4J | 2.0.17 | API логирования |

</details>

---

<a id="требования"></a>
<details>
<summary><strong>📋 Требования</strong></summary>

> [!IMPORTANT]
> JDK 17 или новее (минимум для JUnit 6), совместимый с используемой версией Gradle и зависимостей. JDK должен также поддерживать версию байткода опубликованного Core: в текущей сборке Java toolchain и target release явно не закреплены. Рекомендуется использовать одинаковый JDK при сборке Core и проекта-потребителя. Для UI-тестов необходимы браузеры Playwright и системные зависимости для их запуска. При первом запуске может потребоваться доступ к сети для установки браузеров и загрузки зависимостей.

</details>

---

<a id="подключение"></a>
<details>
<summary><strong>🔌 Подключение</strong></summary>

### 1. Публикация Core

Для локальной разработки из корня репозитория QA Core:

```powershell
.\gradlew.bat publishToMavenLocal
```

Публикуются библиотека `io.github.v1adv1:qa-core:0.1.0-SNAPSHOT`, Gradle-плагин `io.github.v1adv1:qa-core-gradle-plugin:0.1.0-SNAPSHOT` и его plugin marker.

### 2. settings.gradle проекта-потребителя

```groovy
pluginManagement {
    repositories {
        mavenLocal()
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = 'qa-tests'
```

### 3. build.gradle проекта-потребителя

```groovy
plugins {
    id 'io.github.v1adv1.qa-core' version '0.1.0-SNAPSHOT'
}

repositories {
    mavenLocal()
    mavenCentral()
}
```

Плагин автоматически подключает Java, Core в `testImplementation`, JUnit Platform, Allure, AspectJ Agent и Lombok, устанавливает UTF-8, подробный вывод тестов и передачу параметров `-D` в JVM тестов. Директория Allure Results настраивается автоматически.

Потребитель самостоятельно выбирает JDK, стенды, настройки параллельности, реализацию SLF4J и дополнительные зависимости. Репозитории также задаёт потребитель. Примеры ниже используют Maven Local; публикация в удалённый репозиторий не предполагается.

</details>

---

<a id="структура-проекта"></a>
<details>
<summary><strong>🗂️ Структура проекта</strong></summary>

Рекомендуемая структура проекта-потребителя:

```text
qa-tests/
├── build.gradle
├── settings.gradle
├── .gitignore
├── .env.example
├── .env.dev
├── .env.qa-2
└── src/test/
    ├── java/
    │   ├── config/
    │   ├── pages/
    │   ├── components/
    │   └── tests/
    └── resources/
        ├── config.properties
        ├── config.dev.properties
        ├── config.qa-2.properties
        ├── junit-platform.properties
        └── logback-test.xml
```

Все продуктовые настройки находятся в проекте-потребителе. Изменять Core для добавления стенда или конфигурации не требуется.

</details>

---

<a id="конфигурация"></a>
<details>
<summary><strong>⚙️ Конфигурация</strong></summary>

### Общие настройки

`src/test/resources/config.properties`:

```properties
ui.browser=chromium
ui.headless=true
ui.fullscreen=false
ui.viewport.width=1920
ui.viewport.height=1080
ui.timeout=15000
ui.navigation-timeout=30000
ui.assertion-timeout=5000
```

### Настройки стендов

`src/test/resources/config.dev.properties`:

```properties
ui.base-url=https://dev.example.com
```

`src/test/resources/config.qa-2.properties`:

```properties
ui.base-url=https://qa-2.example.com
ui.timeout=20000
```

Выбор стенда:

```powershell
.\gradlew.bat test "-Dstand=qa-2"
```

Или через переменную окружения:

```powershell
$env:STAND = 'qa-2'
.\gradlew.bat test
Remove-Item Env:STAND
```

> [!IMPORTANT]
> `-Dstand` имеет приоритет над `STAND`. Названия стендов определяет потребитель; допустимы латинские буквы, цифры, дефис и подчёркивание. При явно выбранном стенде соответствующий `config.<stand>.properties` обязателен. Общий `config.properties` необязателен. Если стенд не выбран, используется базовая конфигурация без стендового файла. Для относительной навигации необходимо задать `ui.base-url` в одном из источников.

### Переменные окружения и .env

Файлы `.env` располагаются в рабочей директории тестовой JVM (обычно корень проекта Gradle). При выборе стенда загружается только `.env.<stand>`, без объединения с `.env`. Без стенда используется `.env`. Эти файлы необязательны.

Пример `.env.qa-2`:

```dotenv
TEST_USERNAME=demo
TEST_PASSWORD=demo-password
```

Пример `.gitignore`:

```gitignore
.env
.env.*
!.env.example
.gradle/
build/
```

Для сопоставления переменных окружения ключ Owner преобразуется в верхний регистр, точки и дефисы заменяются подчёркиваниями: `ui.base-url` → `UI_BASE_URL`.

### Приоритет источников

От высшего к низшему:

1. Системные свойства JVM (`-D`).
2. Переменные окружения ОС.
3. `.env.<stand>` или `.env`.
4. `config.<stand>.properties`.
5. `config.properties`.
6. Значения `@DefaultValue` в интерфейсе Owner.

### Собственная конфигурация

`src/test/java/config/TestConfig.java`:

```java
package config;

import org.aeonbits.owner.Config;

public interface TestConfig extends Config {
    @Key("test.username")
    String username();

    @Key("test.password")
    String password();

    @Key("test.retries")
    @DefaultValue("3")
    int retries();
}
```

Использование:

```java
import config.TestConfig;
import io.github.v1adv1.qacore.config.ConfigLoader;

TestConfig config = ConfigLoader.load(TestConfig.class);
String stand = ConfigLoader.getStand();
```

Для загрузки ENV и dotenv необходимо явно указать `@Key`. Потребитель отвечает за корректность значений и наличие обязательных параметров. Загрузчик не кэширует конфигурации.

</details>

---

<a id="настройки-ui"></a>
<details>
<summary><strong>🖥️ Настройки UI</strong></summary>

Все таймауты и задержки задаются в миллисекундах. Прочерк означает отсутствие заданного значения по умолчанию.

| Ключ | По умолчанию | Описание |
|---|---|---|
| `ui.browser` | `chromium` | chromium, firefox, webkit |
| `ui.headless` | `true` | Запуск без графического интерфейса |
| `ui.fullscreen` | `false` | Отключение фиксированного viewport |
| `ui.slow-mo` | `0` | Задержка между действиями |
| `ui.channel` | — | Канал браузера, например chrome или msedge |
| `ui.browser.args` | — | Аргументы запуска через запятую |
| `ui.browser.executable-path` | — | Путь к исполняемому файлу браузера |
| `ui.browser.launch-timeout` | `30000` | Таймаут запуска браузера |
| `ui.base-url` | — | Базовый URL стенда |
| `ui.viewport.width` | `1920` | Ширина viewport |
| `ui.viewport.height` | `1080` | Высота viewport |
| `ui.ignore-https-errors` | `false` | Игнорирование ошибок HTTPS |
| `ui.accept-downloads` | `true` | Разрешение скачивания файлов |
| `ui.timeout` | `30000` | Таймаут действий |
| `ui.navigation-timeout` | `30000` | Таймаут навигации |
| `ui.assertion-timeout` | `5000` | Таймаут проверок Playwright |
| `ui.artifacts.screenshot` | `true` | Скриншот при ошибке |
| `ui.artifacts.page-url` | `true` | URL при ошибке |
| `ui.artifacts.page-source` | `true` | HTML при ошибке |

> [!NOTE]
> При `ui.fullscreen=true` фиксированный viewport отключается. Для Chromium в графическом режиме дополнительно передаётся `--start-maximized`; максимизация окна в других браузерах не гарантируется. Таймаут assertions устанавливается глобально для прогона, а таймауты действий и навигации — для основного контекста каждого теста.

</details>

---

<a id="написание-тестов"></a>
<details>
<summary><strong>🧪 Написание тестов</strong></summary>

### Вариант 1. Аннотация @UiTest

```java
package tests;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.UiTest;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@UiTest
class SmokeTest {
    @Test
    void shouldDisplayTitle(Page page) {
        page.setContent("<h1>Hello Core</h1>");
        assertThat(page.locator("h1")).hasText("Hello Core");
    }
}
```

`@UiTest` подключает Playwright, конфигурацию, таймауты и сбор артефактов. Доступны параметры `Page`, `BrowserContext`, `Browser`, `Playwright`. Текущий JUnit-тег аннотации: `io/github/v1adv1/qacore/ui`.

### Вариант 2. BaseUiTest

Наследование предоставляет поле `page` и метод `openPage(path, PageClass.class)`. Аннотацию `@UiTest` повторно указывать не требуется. Используется жизненный цикл JUnit `PER_METHOD`; `PER_CLASS` запрещён для наследников BaseUiTest.

</details>

---

<a id="page-object-и-компоненты"></a>
<details>
<summary><strong>📄 Page Object и компоненты</strong></summary>

Ниже приведён полный пример с локально подменёнными HTTP-ответами. Он не требует работающего приложения, но для относительной навигации необходимо настроить `ui.base-url`, как показано выше.

### LoginPage

`src/test/java/pages/LoginPage.java`:

```java
package pages;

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
        assertThat(getElement("#username")).isVisible();
    }

    @Step("Ввести имя пользователя")
    public LoginPage enterUsername(String username) {
        getElement("#username").fill(username);
        return self();
    }

    @Step("Войти")
    public LoginPage clickLogin() {
        getElement("#login").click();
        return self();
    }
}
```

Каждая конкретная страница должна иметь `@PageInfo` с непустым названием, публичный конструктор с параметром `Page` и реализацию `checkLoaded()`. `PageFactory.create(page, LoginPage.class)` создаёт объект и проверяет готовность страницы. `goToPage()` не выполняет навигацию самостоятельно: он создаёт Page Object для уже открытой или открывающейся страницы и вызывает `checkLoaded()`.

### ProfileComponent

`src/test/java/components/ProfileComponent.java`:

```java
package components;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.ComponentInfo;
import io.github.v1adv1.qacore.ui.base.BaseComponent;
import io.qameta.allure.Step;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@ComponentInfo(title = "Профиль пользователя")
public class ProfileComponent extends BaseComponent<ProfileComponent> {
    public ProfileComponent(Page page) {
        super(page, "#profile");
    }

    @Step("Проверить имя пользователя")
    public ProfileComponent checkUsername(String username) {
        assertThat(getElement(".username")).hasText(username);
        return self();
    }

    @Step("Проверить роль")
    public ProfileComponent checkRole(String role) {
        assertThat(getElement(".role")).hasText(role);
        return self();
    }
}
```

Компонент принимает корневой селектор или готовый Locator. Поиск выполняется относительно корня. `checkLoaded()` по умолчанию проверяет видимость корня; метод можно переопределить. `@ComponentInfo` необязательна: при отсутствии названия используется имя класса.

### MainPage

`src/test/java/pages/MainPage.java`:

```java
package pages;

import com.microsoft.playwright.Page;
import components.ProfileComponent;
import io.github.v1adv1.qacore.ui.annotation.PageInfo;
import io.github.v1adv1.qacore.ui.base.BasePage;
import io.qameta.allure.Step;
import java.util.function.Consumer;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@PageInfo(title = "Главная страница")
public class MainPage extends BasePage<MainPage> {
    private final ProfileComponent profile;

    public MainPage(Page page) {
        super(page);
        profile = new ProfileComponent(page);
    }

    @Override
    public void checkLoaded() {
        assertThat(getElement("#menu")).isVisible();
    }

    public MainPage profile(Consumer<ProfileComponent> actions) {
        return withComponent(profile, actions);
    }

    @Step("Проверить отображение меню")
    public MainPage checkMenuIsVisible() {
        assertThat(getElement("#menu")).isVisible();
        return self();
    }
}
```

`withComponent()` проверяет готовность компонента, выполняет переданные действия в общем шаге Allure и возвращает объект страницы.

### LoginTest

`src/test/java/tests/LoginTest.java`:

```java
package tests;

import com.microsoft.playwright.Route;
import io.github.v1adv1.qacore.ui.base.BaseUiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.MainPage;

class LoginTest extends BaseUiTest {
    @BeforeEach
    void mockApplication() {
        page.route("**/login", route -> route.fulfill(
                new Route.FulfillOptions()
                        .setContentType("text/html")
                        .setBody("""
                            <input id="username">
                            <button id="login" onclick="
                                sessionStorage.setItem('username',
                                    document.querySelector('#username').value);
                                location.href='/main';">Войти</button>
                            """)));

        page.route("**/main", route -> route.fulfill(
                new Route.FulfillOptions()
                        .setContentType("text/html")
                        .setBody("""
                            <nav id="menu">Меню</nav>
                            <div id="profile">
                                <span class="username"></span>
                                <span class="role">Admin</span>
                            </div>
                            <script>
                                document.querySelector('.username').textContent =
                                    sessionStorage.getItem('username');
                            </script>
                            """)));
    }

    @Test
    void shouldLoginSuccessfully() {
        openPage("/login", LoginPage.class)
                .enterUsername("admin")
                .clickLogin()
                .goToPage(MainPage.class)
                .profile(profile -> profile
                        .checkUsername("admin")
                        .checkRole("Admin"))
                .checkMenuIsVisible();
    }
}
```

</details>

---

<a id="coreoperations"></a>
<details>
<summary><strong>🧰 CoreOperations</strong></summary>

Общие операции доступны в страницах и компонентах.

| Метод | Назначение |
|---|---|
| `page()` | Текущая Page |
| `self()` | Текущий объект для Fluent API |
| `scope()` | Область поиска: html страницы или корень компонента |
| `getElement(selector)` | Locator элемента |
| `getElement(parent, selector)` | Locator вложенного элемента |
| `getList(selector)` | Locator списка |
| `checkListIsEmpty(selector)` | Проверка отсутствия элементов |
| `fetchListItemEqualsText(selector, text)` | Поиск по точному тексту |
| `fetchListItemContainsText(selector, text)` | Поиск по части текста |
| `clickOnListItemEqualsText(selector, text)` | Клик по точному тексту |
| `clickOnListItemContainsText(selector, text)` | Клик по части текста |
| `compareValues(actual, expected, message)` | Проверка равенства через AssertJ |
| `compareNotEquals(actual, expected, message)` | Проверка неравенства через AssertJ |

Текстовые операции учитывают регистр и нормализуют пробелы. Locator создаётся без принудительного ожидания; действия и web-first assertions используют механизмы ожидания Playwright. Поиск страницы начинается от `html`, поэтому для самого корневого элемента при необходимости используйте `page().locator("html")`. В компонентах для XPath используйте относительные выражения (`.//button`), чтобы не выходить за область компонента.

</details>

---

<a id="параллельное-выполнение"></a>
<details>
<summary><strong>⚡ Параллельное выполнение</strong></summary>

`src/test/resources/junit-platform.properties`:

```properties
junit.jupiter.execution.parallel.enabled=true
junit.jupiter.execution.parallel.mode.default=concurrent
junit.jupiter.execution.parallel.mode.classes.default=concurrent
junit.jupiter.execution.parallel.config.strategy=fixed
junit.jupiter.execution.parallel.config.fixed.parallelism=4
junit.jupiter.execution.parallel.config.fixed.max-pool-size=4
```

Жизненным циклом управляет `@UsePlaywright`:

```text
JUnit worker 1                 JUnit worker 2
└── Playwright                 └── Playwright
    └── Browser                    └── Browser
        ├── Context / Page A           ├── Context / Page C
        └── Context / Page B           └── Context / Page D
```

> [!IMPORTANT]
> На поток приходится свой Playwright и Browser, на тест — отдельные BrowserContext и Page. Контексты и страницы на одном потоке создаются последовательно для отдельных тестов. Не передавайте объекты Playwright между потоками. Основные ресурсы закрываются расширениями Playwright, вручную закрывать основную Page или Context не требуется. Число реально задействованных потоков зависит от планировщика JUnit.

Для нескольких независимых сессий в одном тесте можно создать дополнительный контекст:

```java
@Test
void multipleSessions(Browser browser, Page page) {
    try (BrowserContext otherContext = browser.newContext()) {
        Page otherPage = otherContext.newPage();
        // Действия второго пользователя.
    }
}
```

Здесь `Browser`, `BrowserContext`, `Page` импортируются из `com.microsoft.playwright`. Дополнительный контекст закрывает сам потребитель; настройки основного контекста и автоматический сбор его артефактов на дополнительные страницы не распространяются.

</details>

---

<a id="allure"></a>
<details>
<summary><strong>📊 Allure</strong></summary>

Gradle-плагин подключает Allure JUnit, AspectJ и Allure Report 3. Результаты записываются в `build/allure-results` (относительно фактической директории сборки). Создавать `allure.properties` для этой настройки не нужно. Параметр `-Dallure.results.directory` не передаётся плагином в тестовую JVM.

### Шаги

В продуктовом коде используйте `@Step`. Core самостоятельно формирует шаги для `openPage()`, `goToPage()` и `withComponent()`.

### Артефакты

При исключениях в тестовом методе, `@BeforeEach` или `@AfterEach` Core пытается приложить Screenshot, Page URL и Page Source до закрытия основной страницы. Каждый артефакт можно отключить соответствующим ключом `ui.artifacts.*`. Сбор при ошибках других расширений или `@BeforeAll` / `@AfterAll` не предусмотрен.

Ручное добавление:

```java
import io.github.v1adv1.qacore.ui.reporting.UiAttachments;

UiAttachments.screenshot(page);
UiAttachments.pageUrl(page);
UiAttachments.pageSource(page);
```

### Отчёт

```powershell
.\gradlew.bat allureReport --no-configuration-cache
.\gradlew.bat allureServe --no-configuration-cache
```

`allureReport` генерирует отчёт, `allureServe` запускает локальный сервер просмотра. Для остановки сервера используйте Ctrl+C. Перед генерацией необходимо выполнить тесты.

</details>

---

<a id="логирование"></a>
<details>
<summary><strong>📝 Логирование</strong></summary>

Core использует SLF4J. Реализацию выбирает потребитель. Например, добавьте в `build.gradle`:

```groovy
dependencies {
    testRuntimeOnly 'ch.qos.logback:logback-classic:1.5.21'
}
```

`src/test/resources/logback-test.xml`:

```xml
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <charset>UTF-8</charset>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
    </root>
</configuration>
```

Для подробных логов Core можно добавить `<logger name="io.github.v1adv1.qacore" level="DEBUG"/>` внутрь `configuration`. Gradle-плагин также включает вывод статусов тестов, стандартных потоков и stack trace.

</details>

---

<a id="запуск-тестов"></a>
<details>
<summary><strong>▶️ Запуск тестов</strong></summary>

Команды для Windows PowerShell (в Linux/macOS используйте `./gradlew`):

```powershell
# Все тесты
.\gradlew.bat test "-Dstand=qa-2"

# Один класс
.\gradlew.bat test --tests "*LoginTest" "-Dstand=qa-2"

# Графический режим и переопределение таймаута
.\gradlew.bat test "-Dstand=qa-2" "-Dui.headless=false" "-Dui.timeout=5000"

# Повторное выполнение тестов
.\gradlew.bat test "-Dstand=qa-2" --rerun-tasks

# Обновление локальной SNAPSHOT-версии Core
.\gradlew.bat clean test "-Dstand=qa-2" --refresh-dependencies
```

> [!TIP]
> В PowerShell передавайте аргумент `-D` целиком в кавычках. При проблемах с кириллицей в консоли можно установить UTF-8 для текущей сессии:

```powershell
chcp 65001
[Console]::InputEncoding = [System.Text.Encoding]::UTF8
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8
```

### Configuration Cache

```powershell
.\gradlew.bat test "-Dstand=qa-2" --configuration-cache
.\gradlew.bat test "-Dstand=qa-2" --configuration-cache
```

> [!NOTE]
> При неизменной конфигурации Gradle может переиспользовать сохранённый Configuration Cache. Для задач `allureReport` и `allureServe` используйте `--no-configuration-cache`: ранее при генерации отчёта обнаружена несовместимость. Это ограничение не относится к обычному запуску тестов.

</details>

---

<a id="проверка-core-framework"></a>
<details>
<summary><strong>🔍 Проверка Core Framework</strong></summary>

Этот раздел предназначен для разработчиков самого фреймворка. Все команды выполняются из корня репозитория QA Core, а не проекта-потребителя.

### Запуск тестов

```powershell
# Все тесты Core и Gradle-плагина
.\gradlew.bat test

# Только тесты библиотеки Core (модульные и интеграционные)
.\gradlew.bat :core:test

# Только функциональные тесты Gradle-плагина
.\gradlew.bat :gradle-plugin:test

# Проверка отдельного класса
.\gradlew.bat :core:test --tests "*ConfigLoaderTest"

# Повторный запуск всех тестов без переиспользования результатов задач
.\gradlew.bat test --rerun-tasks

# Полная чистая сборка с проверками
.\gradlew.bat clean build
```

### Результаты тестирования

| Модуль | HTML-отчёт Gradle |
|---|---|
| Core | `core/build/reports/tests/test/index.html` |
| Gradle-плагин | `gradle-plugin/build/reports/tests/test/index.html` |

Тесты Core проверяют конфигурацию, UI-инфраструктуру, жизненный цикл Playwright и параллельное выполнение. Функциональные тесты плагина используют Gradle TestKit и шаблон проекта `gradle-plugin/src/test/resources/consumer`. Библиотека для этих проверок автоматически публикуется во временный репозиторий сборки `build/test-repository`; предварительная публикация в Maven Local не требуется.

> [!NOTE]
> Для тестов с реальным Playwright необходимы браузеры и системные зависимости. Для первого запуска также может потребоваться доступ к сети. В текущей структуре модульные и интеграционные тесты Core запускаются общей задачей `:core:test`.

</details>
<br>
