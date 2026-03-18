# ORNG Error Starter

Spring Boot starter для централизованной обработки ошибок в микросервисах с использованием
стандарта [RFC 9457 (Problem Details for HTTP APIs)](codestyle.xml).

## Импорт в другие сервисы

Добавляем как обычную зависимость

В корневой `pom.xml` проекта сервиса

```xml

<properties>
    ....
    <orng-errors-starter.version>0.1.0-SNAPSHOT</orng-errors-starter.version>
</properties>

<dependencyManagement>
    <dependencies>
        ...
        <dependency>
            <groupId>plugin</groupId>
            <artifactId>orng-errors-starter</artifactId>
            <version>${orng-errors-starter.version}</version>
        </dependency>
        ...
    </dependencies>
</dependencyManagement>
```

В `pom.xml` самого сервиса без версии

```xml

<dependencies>

    <dependency>
        <groupId>plugin</groupId>
        <artifactId>orng-errors-starter</artifactId>
    </dependency>

</dependencies>
```

## Получение доступа к репозиторию для локальной разработки

```
https://gitlab.atbplugin.tech/-/user_settings/personal_access_tokens
```

Идет на страницу и создаем токен с правами `read_api`

Добавляем токен в `~/.m2/settings.xml`

```xml

<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 https://maven.apache.org/xsd/settings-1.0.0.xsd">
    <localRepository>${user.home}/.m2/repository</localRepository>

    <servers>
        <server>
            <id>gitlab-maven</id>
            <configuration>
                <httpHeaders>
                    <property>
                        <name>Private-Token</name>
                        <value>PLACE_TOKEN_VALUE_HERE</value>
                    </property>
                </httpHeaders>
            </configuration>
        </server>
    </servers>
</settings>
```

## Изменение поведения по умолчанию

В `application.properties` можно конфигурировать обработку необработанных исключений:

```properties
plugin.orng.errors.default-status=503
plugin.orng.errors.default-type=https://wiki.atbplugin.tech/spaces/ORNG
plugin.orng.errors.default-title=Schedule Service Error
plugin.orng.errors.default-detail=An error occurred
```

Также можно натроить отображение ошибок валидации ввода пользователей:

```properties
plugin.orng.errors.validation-error-detail=Ошибка в одном или нескольких полях.
plugin.orng.errors.validation-error-type=about:blank
plugin.orng.errors.validation-error-default-field-message=Введите корректные данные
```

## Создание собственных исключений

1. Создайте новое исключение, описывающее вашу бизнес-логику.

```java
import plugin.orng.errors.*;

// 1. Создайте фабрику для ваших исключений
public class ExceptionFabric {
    
    // 2. Создайте методы для получения объектов исключений
    public static OrngException createEmployeeNotFound(Long userId) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND,
            "Пользователь с ID " + userId + " не найден.");

        problemDetail.setType(URI.create("about:blank"));
        problemDetail.setTitle("User not found");

        return new OrngException(
            HttpStatus.NOT_FOUND,
            problemDetail
        );
    }
    // Другие ваши методы
}

```

2. Выбрасываете созданное исключение, где требуется:

```java
if (employee == null) {
    // Исключение создаётся с помощью определённого вами конструктора
    throw ExceptionFabric.createEmployeeNotFound(employeeId);
}
```

3. Ответ об исключении автоматически обрабатывается стартером.

```json
{
    "type": "about:blank",
    "title": "User not found",
    "status": 404,
    "detail": "Пользователь с ID 5 не найден.",
    "instance": "/api/v1/employee"
}
```

## Определение своих сообщений об ошибках валидации

Вы можете переопределить сообщения об ошибках валидации полей, в которых произошла ошибка.

1. Создайте новый файл `messages.properties`
2. Переопределите сообщения для полей:
```properties
# Конструкции вида jakarta.validation.constraints.{Название анотации}.message
# Переопределяет стандартные сообщения об ошибках для указанной анотации
jakarta.validation.constraints.NotEmpty.message=Другое NotEmpty
jakarta.validation.constraints.NotBlank.message=Другое NotBlank

# Также можно определить собственные сообщения
# Такие сообщения нужно указать в DTO аннотации с помощью параметра message
code.notempty=Поле код региона не должно быть пустым
```
3. Если добавили свои сообщения, то нужно их прямо указать в DTO:
```java
@NotBlank(message = "{code.notempty}")
@Size(max = 32)
@Schema(description = "Код региона", example = "RU-MS")
private String code;

@NotBlank
@Size(max = 255)
@Schema(description = "Название региона", example = "Москва")
private String name;
```

В данном случае если поля будут пустыми выведется ответ:
```json
{
    "type": "about:blank",
    "title": "Bad request",
    "status": 400,
    "detail": "Ошибка в одном или нескольких полях.",
    "instance": "/regions",
    "timestamp": "2025-12-27T02:52:56.346615300Z",
    "errors": {
        "code": "Поле код региона не должно быть пустым",
        "name": "Другое NotBlank"
    }
}
```

## Основная идея

Трёхуровневая модель обработки ошибок:

1. **Бизнес-ошибки**: создаются явно в микросервисах и возвращаются клиенту в контролируемом виде.

2. **Технические ошибки**: возникают в инфраструктуре (валидация, сериализация, БД и т.д.) и
   обрабатываются автоматически стартером.

3. **Неожиданные ошибки**: ошибки программирования или неконтролируемые сбои. Клиент получает
   обобщённый ответ с errorId, который можно найти в логах.

## RFC 9457

В качестве формата ответа используется `org.springframework.http.ProblemDetail`.
Основные поля:

| Поле     | Назначение                                                     |
|----------|----------------------------------------------------------------|
| type     | URI, указывающий на документацию по этой ошибке                |
| title    | Краткое описание ошибки                                        |
| status   | HTTP код ошибки                                                |
| detail   | Описание ошибки, которое можно показать на фронте пользователю |
| instance | Относительный URI запроса, который вызвал ошибку               |





