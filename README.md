# base.Core UI

base.Core подключается к проекту-потребителю как Gradle composite build. Например, если каталоги `core` и `project1` лежат рядом:

```groovy
// settings.gradle проекта-потребителя
includeBuild('../core')
```

```groovy
// build.gradle проекта-потребителя
dependencies {
    testImplementation 'org.example:core:1.0-SNAPSHOT'
    testImplementation 'org.junit.jupiter:junit-jupiter'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}

test {
    useJUnitPlatform()
}
```

Тест может наследоваться от `CoreUiBaseTest` и использовать поле `page`:

```java
class ExampleTest extends CoreUiBaseTest {
    @Test
    void opensPage() {
        page.navigate("about:blank");
    }
}
```

Без наследования используйте `@UsePlaywright` и параметр `Page`:

```java
@UsePlaywright
class ExampleTest {
    @Test
    void opensPage(Page page) {
        page.navigate("about:blank");
    }
}
```

Для каждого теста создаются собственные `BrowserContext` и `Page`; после теста контекст закрывается. `Playwright` и `Browser` создаются при первом тесте в рабочем потоке и повторно используются этим потоком. В конце прогона JUnit закрывает их через корневое хранилище расширения.

JUnit может вызвать завершающее закрытие в другом потоке после окончания всех тестов. Вызовы Playwright к этому моменту уже завершены и не выполняются одновременно, но строгое требование закрывать объект именно в создавшем его потоке этот механизм не обеспечивает.

По умолчанию запускается Chromium в headless-режиме. Переопределите в `CoreUiBaseTest` методы `browserType`, `launchOptions` и `contextOptions` для настройки запуска и контекста. Параметры запуска браузера для одного рабочего потока определяются первым тестом в этом потоке, поэтому при повторном использовании браузера они должны быть одинаковыми во всех UI-тестах прогона.

При отсутствии браузера установите его из каталога проекта-потребителя: `./gradlew :core:installBrowser` (Windows: `.\gradlew.bat :core:installBrowser`). Запуск: `./gradlew test`.
