М# SkyPro Homework: Marketplace API

Это бэкенд-приложение для маркетплейса объявлений (аналог Avito), реализованное на Spring Boot. Позволяет пользователям регистрироваться, авторизовываться, создавать объявления, оставлять комментарии и управлять своим профилем.

## Назначение проекта
Проект разработан в рамках учебного задания SkyPro для отработки навыков работы с:
*   RESTful API архитектурой.
*   Аутентификацией и авторизацией (Spring Security).
*   Работой с файлами (загрузка изображений).
*   Взаимодействием с реляционной базой данных (PostgreSQL).
*   Обработкой ошибок и валидацией данных.

## Реализованные возможности

### Пользователи
*   Регистрация нового пользователя (`POST /register`).
*   Получение данных текущего авторизованного пользователя (`GET /users/me`).
*   Обновление личных данных (имя, фамилия, телефон) (`PUT /users/me`).
*   Смена пароля (`POST /users/set_password`).
*   Загрузка и обновление аватара (`PUT /users/me/image`).

### Объявления (Ads)
*   Просмотр всех объявлений.
*   Просмотр объявлений текущего пользователя.
*   Создание объявления с загрузкой фото.
*   Получение детальной информации об объявлении.
*   Редактирование объявления.
*   Удаление объявления (только автором или админом).
*   Изменение картинки объявления.

### Комментарии
*   Получение списка комментариев к конкретному объявлению.
*   Добавление комментария (требуется авторизация).
*   Редактирование собственного комментария.
*   Удаление собственного комментария или комментария любым админом.

## Стек технологий

| Категория | Технология |

| **Язык**  | Java 17+ |
| **Фреймворк** | Spring Boot 3.x, Spring Security, Spring Data JPA |
| **База данных** | PostgreSQL |
| **ORM** | Hibernate |
| **Маппинг** | MapStruct |
| **Валидация** | Hibernate Validator (Bean Validation) |
| **Документация API** | Swagger UI (OpenAPI 3.0) |
| **Сборка** | Maven / Gradle |
| **Логирование** | SLF4J + Logback |

## Требования к окружению

Для запуска проекта необходимо следующее ПО:
1.  **JDK 17** или выше.
2.  **Maven 3.8+**.
3.  **PostgreSQL 12+** (локально или в Docker).
4.  **Git** (для клонирования репозитория).
5.  **Node.js** (если планируется запуск фронтенда отдельно, хотя для работы бэкенда не обязателен).

## Настройка PostgreSQL

1.  Установите PostgreSQL и создайте базу данных:
    ```sql
    CREATE DATABASE skypro_marketplace;
    CREATE USER skypro_user WITH PASSWORD 'secret_password';
    GRANT ALL PRIVILEGES ON DATABASE skypro_marketplace TO skypro_user;
    ```
2.  Настройте подключение в файле `src/main/resources/application.properties` (или `application.yml`):
    ```properties
    spring.datasource.url=jdbc:postgresql://localhost:5432/skypro_marketplace
    spring.datasource.username=skypro_user
    spring.datasource.password=secret_password
    spring.jpa.hibernate.ddl-auto=update
    spring.jpa.show-sql=true
    ```
    *Примечание: В продакшене `ddl-auto` следует ставить в `validate` и использовать миграции Liquibase/Flyway.*

3.  Убедитесь, что драйвер PostgreSQL добавлен в зависимости `pom.xml`:
    ```xml
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
    ```

## Порядок запуска

### Запуск Backend
1.  Откройте терминал в корне проекта.
2.  Соберите проект:
    ```bash
    mvn clean package
    # или
    ./mvnw clean package
    ```
3.  Запустите приложение:
    ```bash
    java -jar target/homework-*.jar
    # или через IDE (Run HomeworkApplication)
    ```
4.  Приложение будет доступно по адресу: `http://localhost:8080`.
5.  Документация Swagger доступна по адресу: `http://localhost:8080/swagger-ui.html`.

### Запуск Frontend (опционально)
Предполагается, что фронтенд находится в отдельной папке или репозитории.
1.  Перейдите в папку фронтенда.
2.  Установите зависимости: `npm install`.
3.  Запустите сервер разработки: `npm start`.
4.  Фронтенд по умолчанию ожидает бэкенд на `http://localhost:8080` (настроено в CORS фильтре).

## Запуск миграций
В данном проекте используется автоматическая генерация схемы БД через Hibernate (`spring.jpa.hibernate.ddl-auto=update`).
*   **Для локальной разработки:** Миграции применяются автоматически при старте приложения.
*   **Для продакшена:** Рекомендуется заменить `ddl-auto` на `validate` и добавить файлы миграций Liquibase в папку `src/main/resources/db/migration`. Запуск миграций Liquibase происходит автоматически при старте Spring Boot приложения.

Пример структуры файла миграции Liquibase (XML):
```xml
<databaseChangeLog>
    <changeSet id="1" author="skypro">
        <createTable tableName="users">
            <column name="id" type="BIGINT" autoIncrement="true">
                <constraints primaryKey="true" nullable="false"/>
            </column>
            <!-- остальные колонки -->
        </createTable>
    </changeSet>
</databaseChangeLog>