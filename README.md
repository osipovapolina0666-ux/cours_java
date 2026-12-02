# Персональный каталог-трекер уходовой косметики

Учебное веб-приложение на Java EE: Servlet API 4.0, JSP, JSTL, JDBC и MySQL.
Spring, Spring Boot и Hibernate не используются.

Файл `skincare_ui_mockup.html` — только визуальный набросок. Рабочий интерфейс рисуют JSP и `src/main/webapp/css/style.css`.

## Что скачать

Нужны четыре вещи:

1. **JDK 17 или 21** (рекомендуется Eclipse Temurin 21).  
   JDK 25 и 26 для этого сервера не подходят: **Tomcat 9 на них часто не стартует**. Если такая версия уже стоит, поставьте JDK 21 отдельно и указывайте её в `JAVA_HOME` при запуске Tomcat.
2. **Apache Maven 3.9+**: https://maven.apache.org/download.cgi
3. **MySQL Server 8.0+**: https://dev.mysql.com/downloads/mysql/ или `brew install mysql`
4. **Apache Tomcat 9.0.x** (ветка 9, не 10 и не 11): https://tomcat.apache.org/download-90.cgi

Tomcat 10 и 11 перешли на пакет `jakarta.servlet`. Этот проект написан на `javax.servlet`, поэтому с ними он не запустится.

Отдельно скачивать MySQL Connector/J и JSTL не нужно: Maven кладёт их в WAR.

Не нужны: Spring, Node.js, Bootstrap, IntelliJ IDEA Ultimate. В Community Edition Tomcat запускают как обычный сервер, без встроенной конфигурации запуска.

## Запуск

Команды выполняйте из папки проекта (там, где лежит `pom.xml`).

### 1. Пароль базы

Откройте `src/main/resources/database.properties` и поставьте своего пользователя и пароль MySQL. Сейчас там отдельный пользователь `skincare` / `Skincare_1`. Он имеет права только на базу `skincare_tracker`. Пароль `root` приложение не использует.

Файл попадает внутрь WAR при сборке. После любой правки пароля снова выполните `mvn clean package` и заново скопируйте WAR.

### 2. Создать таблицы

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/schema.sql
```

Если пароль root пустой, флаг `-p` уберите. Скрипт создаёт базу `skincare_tracker` и пять таблиц. Повторный запуск удаляет данные этих таблиц.

Необязательные демонстрационные средства и утренняя схема:

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/demo-data.sql
```

Без этого скрипта полка пустая: бренды, категории и средства добавляются через интерфейс.

### 3. Собрать WAR

```bash
mvn clean package
```

Готовый файл: `target/skincare-tracker.war`.

### 4. Положить WAR в Tomcat и запустить сервер

Распакуйте Tomcat 9, затем:

```bash
cp target/skincare-tracker.war /путь/к/apache-tomcat-9/webapps/
/путь/к/apache-tomcat-9/bin/startup.sh
```

JDK сервера должен быть 17 или 21. Пример для Temurin 21:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

Остановка: `bin/shutdown.sh` в папке Tomcat.

### 5. Открыть приложение

http://localhost:8080/skincare-tracker/

Если страница не открывается, смотрите `logs/catalina.out` в папке Tomcat. Типичные причины: неверный пароль в `database.properties`, MySQL не запущен, запущен Tomcat 10/11 или JDK 26.

## Куда нажимать

1. **Бренды** — добавить бренд. Повтор того же имени сервер отклоняет.
2. **Категории** — добавить категорию.
3. **Моя полка → Добавить средство** — бренд и категория выбираются из базы, состав сохраняется, средство сразу активно.
4. **Схемы ухода** — создать схему и выбрать Утро, Вечер или Любое.
5. На карточке схемы **Добавить средство** — выбрать активное средство и номер шага.
6. **Моя полка** — нажать категорию. Адрес станет `/shelf?categoryId=...`.
7. **Отметить как закончившееся** — средство остаётся на полке серым и исчезает из всех схем.
8. **Вернуть на полку** — у списанного средства `is_empty` снова становится false. В схемы ухода оно само не возвращается: при списании шаги удаляются, их нужно добавить заново.

## Слои

| Слой | Пакет | Задача |
| --- | --- | --- |
| Модель | `com.cours.skincare.model` | Данные таблиц для страницы |
| DAO | `com.cours.skincare.dao` | Только SQL и `PreparedStatement` |
| Сервис | `com.cours.skincare.service` | Проверки и транзакция списания |
| Контроллер | `com.cours.skincare.controller` | HTTP: принять параметры, вызвать сервис, открыть JSP |
| Представление | `src/main/webapp` | HTML, EL и JSTL, без скриптлетов |

`ConnectorDB` читает `database.properties`. Страницы не открывают соединение, DAO не знает про запрос браузера.

Семь процессов соответствуют семи сервлетам в `WEB-INF/web.xml`:

| Процесс | Метод | Адрес | Класс |
| --- | --- | --- | --- |
| Новый бренд | POST | `/brands` | `AddBrandServlet` |
| Новая категория | POST | `/categories` | `AddCategoryServlet` |
| Средство на полку | POST | `/products/add` | `AddProductServlet` |
| Новая схема | POST | `/routines` | `CreateRoutineServlet` |
| Средство в схему | POST | `/routines/products` | `AddProductToRoutineServlet` |
| Фильтр полки | GET | `/shelf?categoryId=` | `FilterShelfServlet` |
| Списание | POST | `/products/write-off` | `WriteOffProductServlet` |

POST после успеха делает redirect, чтобы обновление страницы не создало запись второй раз.

Списание меняет `is_empty` и удаляет строки из `Routine_Product` в одной транзакции: если удаление не выполнится, статус тоже откатится. Само средство из таблицы `Product` не удаляется.
