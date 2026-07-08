# Домашнее задание: Spring Cloud Config

## Структура проекта

Проект состоит из двух приложений:

- **config-server** — сервер конфигураций (порт 8888)
- **bakery-client** — клиентское приложение (порт 8080)

## Git-репозиторий с конфигурациями

https://github.com/ZhiAnYu/BakeryConfigRepo

## Как запустить

### 1. Запусти Config Server

Открой проект `config-server` в IntelliJ IDEA и запусти `ConfigServerApplication`.

Или через консоль:
```bash
cd config-server
mvn spring-boot:run
```

Сервер будет доступен на http://localhost:8888

### 2. Запусти Bakery Client

Открой проект `bakery-client` в IntelliJ IDEA и запусти `BakeryClientApplication`.

Или через консоль:
```bash
cd bakery-client
mvn spring-boot:run
```

Клиент будет доступен на http://localhost:8080

## Проверка работы

1. Открой http://localhost:8888/bakery-client/default/main — должен вернуться JSON с настройками
2. Открой http://localhost:8080/info — должен вернуться текст с настройками из Config Server
3. Открой http://localhost:8080/version — должна вернуться версия приложения
4. Открой http://localhost:8080/name — должно вернуться название кондитерской
5. Открой http://localhost:8080/specialty — должно вернуться название для блюда дня

## Проверка профилей

Запусти клиент с разными профилями:

### DEV профиль
В IntelliJ IDEA: Run → Edit Configurations → Active profiles: `dev`

Или через консоль:
```bash
cd bakery-client
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Результат на http://localhost:8080/info:
```
DEV: Добро пожаловать на тестовую дегустацию!
Версия приложения: 1.1.0-SNAPSHOT
Наш фирменный торт: Торт Медовик (тестовое)
Печём при 150°C в течение 50 минут
```

### PROD профиль
В IntelliJ IDEA: Run → Edit Configurations → Active profiles: `prod`

Или через консоль:
```bash
cd bakery-client
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

Результат на http://localhost:8080/info:
```
Добро пожаловать в кондитерскую!
Версия приложения: 1.0.0
Наш фирменный торт: Торт Наполеон
Печём при 180°C в течение 45 минут
```

## Технологии

- Java 17
- Spring Boot 3.2.x
- Spring Cloud Config
- Maven