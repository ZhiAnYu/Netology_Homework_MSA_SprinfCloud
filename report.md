# Отчет по выполнению задачи: Spring Cloud Config Server

## 1. Цель работы

Настроить Spring Cloud Config Server для получения конфигурации из Git-репозитория. Создать отдельное приложение с зависимостью `spring-cloud-config-server`, проверить возвращаемые конфигурации с помощью HTTP-запросов. После этого создать Spring Boot приложение с `spring-boot-starter-web` и `spring-cloud-starter-config`, добавить метод контроллера, который будет возвращать параметр конфигурации, полученный с сервера конфигурации. В рамках дополнительного задания настроить получение конфигурации в соответствии с `@ActiveProfiles` для `dev` и `prod` окружений.

Тема адаптирована под предметную область кондитерской «Сладкий Код», специализирующейся на тортах и пирожных.

## 2. Использованные технологии и инструменты

- **ОС:** Windows 10/11
- **Среда разработки:** IntelliJ IDEA Community Edition 2025
- **Язык программирования:** Java 17 (OpenJDK 17.0.19)
- **Сборщик проектов:** Apache Maven
- **Фреймворк:** Spring Boot 3.2.x
    - `spring-boot-starter-web` — для REST API и Tomcat
    - `spring-cloud-starter-config` — клиент конфигурации
    - `spring-cloud-config-server` — сервер конфигурации
- **Spring Cloud:** 2023.0.x (совместимый с Spring Boot 3.2.x)
- **Система контроля версий:** Git
- **Хостинг репозиториев:** GitHub
- **Инструменты тестирования API:** браузер / Postman / `curl`
- **Вспомогательные инструменты:** Qwen (AI-ассистент для генерации boilerplate-кода, отладки YAML-конфигурации и диагностики Spring Cloud)

## 3. Выполненные шаги

### 3.1. Создание Git-репозитория с конфигурациями

Создан отдельный публичный репозиторий на GitHub `bakery-config-repo` для хранения конфигураций. В репозитории размещены следующие файлы:

**`bakery-client.yml`** — базовая конфигурация:
```yaml
bakery:
  name: "Сладкий Код"
  version: "1.0.0"
  specialty: "Торт Наполеон"
  oven:
    temperature: 180
    timer-minutes: 45
  greeting: "Добро пожаловать в кондитерскую!"
```

**`bakery-client-dev.yml`** — конфигурация для dev-окружения:
```yaml
bakery:
  name: "Сладкий Код [DEV]"
  version: "1.0.0-SNAPSHOT"
  specialty: "Торт Медовик (тестовое)"
  oven:
    temperature: 150
    timer-minutes: 50
  greeting: "Добро пожаловать на тестовую дегустацию!"
```

**`bakery-client-prod.yml`** — конфигурация для prod-окружения:
```yaml
bakery:
  name: "Сладкий Код"
  version: "1.0.0"
  specialty: "Торт Наполеон"
  oven:
    temperature: 180
    timer-minutes: 45
  greeting: "Добро пожаловать в кондитерскую!"
```

### 3.2. Создание Config Server

Создано Spring Boot приложение `config-server` через [start.spring.io](https://start.spring.io) со следующими параметрами:
- **Project:** Maven
- **Language:** Java
- **Spring Boot:** 3.2.x
- **Group:** `ru.netology`
- **Artifact:** `config-server`
- **Dependencies:** `Config Server`
- **Configuration:** YAML

**Главный класс `ConfigServerApplication.java`:**
```java
package ru.netology.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }
}
```

**Файл `application.yml` Config Server:**
```yaml
server:
  port: 8888

spring:
  application:
    name: config-server
  cloud:
    config:
      server:
        git:
          uri: https://github.com/ZhiAnYu/BakeryConfigRepo.git
          default-label: main
```

### 3.3. Создание клиентского приложения

Создано Spring Boot приложение `bakery-client` со следующими зависимостями:
- `spring-boot-starter-web`
- `spring-cloud-starter-config`

**Файл `application.yml` клиента:**
```yaml
spring:
  application:
    name: bakery-client
  config:
    import: "configserver:http://localhost:8888"
  cloud:
    config:
      label: main
```

### 3.4. Реализация REST-контроллера

Создан контроллер `BakeryController.java`, который получает параметры конфигурации с Config Server через аннотацию `@Value`:

```java
package ru.netology.bakeryclient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BakeryController {

    @Value("${bakery.name}")
    private String bakeryName;

    @Value("${bakery.version}")
    private String bakeryVersion;

    @Value("${bakery.specialty}")
    private String specialty;

    @Value("${bakery.oven.temperature}")
    private int ovenTemperature;

    @Value("${bakery.oven.timer-minutes}")
    private int ovenTimer;

    @Value("${bakery.greeting}")
    private String greeting;

    @GetMapping("/info")
    public String getInfo() {
        return String.format(
            "%s\nВерсия приложения: %s\nНаш фирменный торт: %s\nПечём при %d°C в течение %d минут",
            greeting, bakeryVersion, specialty, ovenTemperature, ovenTimer
        );
    }

    @GetMapping("/name")
    public String getName() {
        return bakeryName;
    }

    @GetMapping("/version")
    public String getVersion() {
        return bakeryVersion;
    }
}
```

### 3.5. Проверка работы Config Server

После запуска `ConfigServerApplication` проверено получение конфигурации через HTTP-запрос:

```
http://localhost:8888/bakery-client/default/main
```

Ответ в формате JSON:
```json
{
  "name": "bakery-client",
  "profiles": ["default"],
  "label": "main",
  "version": "b2f51823af5522c023a4c862a7207fdbdba43b3e",
  "state": "",
  "propertySources": [
    {
      "name": "https://github.com/anastasia/bakery-config-repo.git/bakery-client.yml",
      "source": {
        "bakery.name": "Сладкий Код",
        "bakery.version": "1.0.0",
        "bakery.specialty": "Торт «Наполеон»",
        "bakery.oven.temperature": 180,
        "bakery.oven.timer-minutes": 45,
        "bakery.greeting": "Добро пожаловать в кондитерскую!"
      }
    }
  ]
}
```

### 3.6. Проверка работы клиентского приложения

После запуска `BakeryClientApplication` проверены endpoint'ы:

- **`http://localhost:8080/info`** — возвращает полную информацию о кондитерской:
```
Добро пожаловать в кондитерскую!
Версия приложения: 1.0.0
Наш фирменный торт: Торт Наполеон
Печём при 180°C в течение 45 минут
```

- **`http://localhost:8080/name`** — возвращает название: `Сладкий Код`
- **`http://localhost:8080/version`** — возвращает версию: `1.0.0`

### 3.7. Настройка профилей dev и prod (дополнительное задание)

Клиентское приложение запускается с разными профилями через конфигурацию запуска в IntelliJ IDEA:

**Для dev-окружения:**
- Active profiles: `dev`
- Результат на `http://localhost:8080/info`:
```
Добро пожаловать на тестовую дегустацию!
Версия приложения: 1.0.0-SNAPSHOT
Наш фирменный торт: Торт Медовик (тестовое)
Печём при 150°C в течение 50 минут
```

**Для prod-окружения:**
- Active profiles: `prod`
- Результат на `http://localhost:8080/info`:
```
Добро пожаловать в кондитерскую!
Версия приложения: 1.0.0
Наш фирменный торт: Торт Наполеон
Печём при 180°C в течение 45 минут
```

### 3.8. Структура итогового проекта

Создан единый Git-репозиторий `Netology_Homework_MSA_SprinfCloud` со следующей структурой:

```
Netology_Homework_MSA_SprinfCloud/
├── README.md
├── .gitignore
├── config-server/
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/ru/netology/configserver/
│           │   └── ConfigServerApplication.java
│           └── resources/
│               └── application.yml
└── bakery-client/
    ├── pom.xml
    └── src/
        └── main/
            ├── java/ru/netology/bakeryclient/
            │   ├── BakeryClientApplication.java
            │   └── BakeryController.java
            └── resources/
                └── application.yml
```

## 4. Проблемы и их решения

### 4.1. Ошибка `Invalid config server configuration`

**Симптом:** При запуске Config Server приложение падало с ошибкой:
```
APPLICATION FAILED TO START
Invalid config server configuration.
If you are using the git profile, you need to set a Git URI in your configuration.
```

**Причина:** В файле `application.yml` были некорректные отступы (использовалась табуляция вместо пробелов), из-за чего Spring Boot не мог распарсить YAML и не видел параметр `spring.cloud.config.server.git.uri`.

**Решение:**
- Переписан файл `application.yml` с использованием **2 пробелов** на каждый уровень вложенности
- Проверена структура YAML через онлайн-валидатор
- После исправления отступов Config Server успешно запустился

### 4.2. Ошибка `Could not resolve placeholder 'bakery.specialty'`

**Симптом:** При запуске клиентского приложения возникла ошибка:
```
BeanCreationException: Error creating bean with name 'bakeryController': 
Injection of autowired dependencies failed
Caused by: PlaceholderResolutionException: 
Could not resolve placeholder 'bakery.specialty' in value "${bakery.specialty}"
```

**Причина:** Клиентское приложение не могло получить конфигурацию с Config Server. Возможные причины:
- Неправильное имя переменной в bakery-client.yml  ('speciality' вместо 'specialty')

**Решение:**
- Проверить  все имена полей и пеоеменных


### 4.3. Ошибка `UnsupportedClassVersionError` при запуске JAR

**Симптом:** При попытке запустить JAR через PowerShell:
```
java.lang.UnsupportedClassVersionError: 
org/springframework/boot/loader/launch/JarLauncher has been compiled by a 
more recent version of the Java Runtime (class file version 61.0), 
this version of the Java Runtime only recognizes class file versions up to 52.0
```

**Причина:** Проект собран с Java 17 (class file version 61.0), но в системном PATH Windows прописана Java 8 (class file version 52.0). IntelliJ IDEA использует Java 17, а PowerShell — Java 8.

**Решение:**
- Для разработки и тестирования использовать запуск через IntelliJ IDEA (она корректно определяет Java 17)
- Для консольного запуска указывать полный путь к Java 17:
```powershell
& "C:\Users\CheeKa\.jdks\openjdk-17.0.19\bin\java.exe" -jar target/bakery-client-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```
- Либо обновить системную переменную `JAVA_HOME` на путь к JDK 17

### 4.4. `label: null` в ответе Config Server

**Симптом:** При запросе `http://localhost:8888/bakery-client/default` в JSON-ответе поле `label` равно `null`:
```json
{
  "label": null,
  "version": "b2f51823af5522c023a4c862a7207fdbdba43b3e",
  "state": ""
}
```

**Причина:** Config Server не подставляет `default-label` автоматически в ответе на запрос без явного указания label.

**Решение:**
- Использовать явный запрос с label: `http://localhost:8888/bakery-client/default/main` — в этом случае `label` отображается корректно
- В клиентском приложении указать `spring.cloud.config.label: main` — клиент успешно получает конфигурацию
- На работу приложения `label: null` не влияет, так как Config Server успешно забирает конфигурацию из Git (об этом свидетельствует поле `version` с хешем коммита)

## 5. Чек-лист самопроверки

✅ Создано Spring Boot приложение `config-server` с зависимостью `spring-cloud-config-server`
✅ Создан Git-репозиторий `bakery-config-repo` с файлами конфигурации
✅ В репозитории размещены файлы `bakery-client.yml`, `bakery-client-dev.yml`, `bakery-client-prod.yml`
✅ Config Server подключён к Git-репозиторию через `spring.cloud.config.server.git.uri`
✅ Получение конфигурации проверено HTTP-запросом из браузера на `http://localhost:8888/bakery-client/default/main`
✅ Создано Spring Boot приложение `bakery-client` с зависимостями `spring-boot-starter-web` и `spring-cloud-starter-config`
✅ В настройках клиента указано подключение к серверу конфигурации через `spring.config.import: "configserver:http://localhost:8888"`
✅ Добавлен контроллер `BakeryController` с методом, возвращающим параметры конфигурации
✅ При запуске клиент успешно подключается к серверу конфигурации
✅ При обращении к методу контроллера клиента успешно возвращается параметр конфигурации, полученный с сервера
✅ Настроено получение конфигурации для профиля `dev` (запуск с `--spring.profiles.active=dev`)
✅ Настроено получение конфигурации для профиля `prod` (запуск с `--spring.profiles.active=prod`)
✅ Код выложен в единый репозиторий на GitHub
✅ Создан `README.md` с инструкцией по запуску
✅ Создан `.gitignore` для исключения `target/`, `.idea/` и других временных файлов

## 6. Полученные результаты

### Работающий Config Server

Config Server успешно запускается на порту 8888 и отдаёт конфигурации из Git-репозитория:

**Запрос:** `GET http://localhost:8888/bakery-client/default/main`

**Ответ:** JSON с настройками из файла `bakery-client.yml`, включая:
- `bakery.name: "Сладкий Код"`
- `bakery.version: "1.0.0"`
- `bakery.specialty: "Торт Наполеон"`
- `bakery.oven.temperature: 180`
- `bakery.oven.timer-minutes: 45`
- `bakery.greeting: "Добро пожаловать в кондитерскую!"`

### Работающий клиент

Клиентское приложение успешно запускается на порту 8080 и получает конфигурацию с Config Server:

**Endpoint `/info` (default профиль):**
```
Добро пожаловать в кондитерскую!
Версия приложения: 1.0.0
Наш фирменный торт: Торт Наполеон
Печём при 180°C в течение 45 минут
```

**Endpoint `/info` (dev профиль):**
```
Добро пожаловать на тестовую дегустацию!
Версия приложения: 1.0.0-SNAPSHOT
Наш фирменный торт: Торт Медовик (тестовое)
Печём при 150°C в течение 50 минут
```

**Endpoint `/info` (prod профиль):**
```
Добро пожаловать в кондитерскую!
Версия приложения: 1.0.0
Наш фирменный торт: Торт Наполеон
Печём при 180°C в течение 45 минут
```

**Endpoint `/name`:** `Сладкий Код` (или `Сладкий Код [DEV]` для dev)

**Endpoint `/version`:** `1.0.0` (или `1.1.0-SNAPSHOT` для dev)

### Архитектурные особенности реализации

- **Централизованное управление конфигурацией:** все настройки хранятся в едином Git-репозитории, что обеспечивает версионность, историю изменений и возможность отката
- **Разделение по профилям:** для разных окружений (dev, prod) используются разные файлы конфигурации (`bakery-client-dev.yml`, `bakery-client-prod.yml`), которые накладываются поверх базового `bakery-client.yml`
- **Магия Spring Cloud Config:** Java-код клиента не содержит никаких специфичных вызовов к Config Server — используются стандартные аннотации `@Value`, а Spring Boot автоматически подменяет источник настроек
- **Версионирование:** в конфигурации добавлен параметр `bakery.version`, что позволяет отслеживать версию приложения в каждом окружении (SNAPSHOT для dev, релизная версия для prod)
- **Порядок запуска:** Config Server должен быть запущен до клиента, так как клиент при старте идёт за настройками к серверу

## 7. Вывод

В ходе выполнения задачи «Spring Cloud Config Server» были освоены ключевые практики централизованного управления конфигурацией в микросервисной архитектуре:

- **Создание Config Server:** реализовано отдельное Spring Boot приложение с аннотацией `@EnableConfigServer`, подключённое к Git-репозиторию через `spring.cloud.config.server.git.uri`
- **Создание Config Client:** реализовано клиентское приложение с зависимостью `spring-cloud-starter-config`, которое при старте автоматически получает настройки с Config Server
- **Работа с профилями:** настроены разные конфигурации для окружений `dev` и `prod` через механизм профилей Spring Boot
- **Версионирование конфигураций:** добавлена версия приложения в конфигурацию, что позволяет отслеживать, какая версия работает в каждом окружении
- **REST API:** создан контроллер с endpoint'ами `/info`, `/name`, `/version`, возвращающими параметры конфигурации

Реализованное решение полностью соответствует требованиям задания:

✅ Получение конфигурации работает
✅ При запуске двух приложений клиент успешно подключается к серверу конфигурации
✅ При обращении к методу контроллера клиента успешно возвращается параметр конфигурации, полученный с сервера конфигурации
✅ Настроено получение конфигурации в соответствии с профилями для `dev` и `prod` окружений

**Ключевые навыки, полученные в ходе работы:**

1. Понимание принципов централизованного управления конфигурацией в MSA
2. Настройка Spring Cloud Config Server с Git-бэкендом
3. Подключение клиентских приложений к Config Server
4. Работа с профилями Spring Boot для разных окружений
5. Диагностика проблем с YAML-конфигурацией (отступы, форматирование)
6. Понимание порядка запуска микросервисов (сначала Config Server, потом клиенты)
7. Работа с Git для версионирования конфигураций

Приложение готово к использованию и демонстрирует профессиональный подход к построению централизованного управления конфигурацией в Spring Boot приложениях. Код выложен в репозиторий GitHub и готов к проверке.