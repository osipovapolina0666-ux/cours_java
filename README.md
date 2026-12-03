# Персональный каталог-трекер уходовой косметики (skincare-tracker)

Учебное веб-приложение на Java EE: Servlet API 4.0.1, JSP, JSTL, JDBC и MySQL.  
Фреймворки Spring, Spring Boot и Hibernate не используются.

## Требуемые зависимости и ПО

Для сборки и запуска проекта вне IDE необходимы:

1. **JDK 17 или 21** (рекомендуется Eclipse Temurin 21).  
   *Важно:* Apache Tomcat 9 некорректно работает с JDK 25–26. Если в системе установлена более новая версия Java, укажите путь к JDK 17 или 21 в переменной окружения `JAVA_HOME`.
2. **Apache Maven 3.9+** — https://maven.apache.org/download.cgi
3. **MySQL Server 8.0+** — https://dev.mysql.com/downloads/mysql/
4. **Apache Tomcat 9.0.x** (строго ветка 9; версии 10 и 11 не подходят из-за перехода на `jakarta.servlet.*`) — https://tomcat.apache.org/download-90.cgi

Зависимости `mysql-connector-j` (8.4.0) и `jstl` (1.2) автоматически загружаются через Maven и включаются в итоговый WAR-архив.

---

## Пошаговая инструкция по запуску (вне IDE)

### Шаг 1. Скачать проект и перейти в папку

Откройте терминал (на Windows — **cmd** или **PowerShell**) и выполните:

```bash
git clone https://github.com/osipovapolina0666-ux/cours_java.git
cd cours_java
```

### Шаг 2. Запустить сервер MySQL

Убедитесь, что служба MySQL Server 8 запущена:
* **macOS:** `brew services start mysql` (или через Системные настройки → MySQL).
* **Windows:** откройте «Службы» (`services.msc`), найдите `MySQL80` и нажмите «Запустить».
* **Linux:** `sudo systemctl start mysql`

### Шаг 3. Создать базу данных и таблицы

Выполните команду из корневой папки проекта `cours_java` (после нажатия Enter введите пароль от пользователя `root` в MySQL):

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/schema.sql
```
*(Если у пользователя `root` пустой пароль, уберите флаг `-p`.)*

Скрипт создаст базу данных `skincare_tracker` в кодировке `utf8mb4` и 5 таблиц (`Brand`, `Category`, `Product`, `Routine`, `Routine_Product`).

*(Опционально)* Загрузить демонстрационные данные (бренды, категории, средства и утреннюю схему ухода):

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/demo-data.sql
```

### Шаг 4. Настроить пользователя БД для приложения

В файле `src/main/resources/database.properties` по умолчанию указан пользователь `skincare` с паролем `Skincare_1`. Чтобы не редактировать файлы проекта, создайте этого пользователя в MySQL одной командой:

```bash
mysql -u root -p -e "CREATE USER IF NOT EXISTS 'skincare'@'localhost' IDENTIFIED BY 'Skincare_1'; GRANT ALL PRIVILEGES ON skincare_tracker.* TO 'skincare'@'localhost'; FLUSH PRIVILEGES;"
```

*(Если вы предпочитаете использовать своего пользователя MySQL вместо `skincare`, откройте `src/main/resources/database.properties` и укажите свои значения `db.user` и `db.password`.)*

### Шаг 5. Собрать WAR-архив

В корневой папке проекта `cours_java` выполните:

```bash
mvn clean package
```

Дождитесь сообщения `BUILD SUCCESS`. В папке `target/` появится файл `skincare-tracker.war`.

### Шаг 6. Развернуть приложение в Apache Tomcat 9 и запустить сервер

Распакуйте архив Apache Tomcat 9 в удобную папку и выполните команды ниже (подставьте свой путь к Tomcat).

**Для macOS / Linux:**
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21) # если по умолчанию стоит не JDK 17/21
cp target/skincare-tracker.war /путь/к/apache-tomcat-9/webapps/
/путь/к/apache-tomcat-9/bin/startup.sh
```

**Для Windows (cmd):**
```bat
set JAVA_HOME=C:\путь\к\jdk-21
copy target\skincare-tracker.war C:\путь\к\apache-tomcat-9\webapps\
C:\путь\к\apache-tomcat-9\bin\startup.bat
```

Подождите 5–10 секунд, пока Tomcat распакует `skincare-tracker.war`.

### Шаг 7. Открыть приложение в браузере

Перейдите по адресу:  
**http://localhost:8080/skincare-tracker/**

### Остановка сервера после проверки

* **macOS / Linux:** `/путь/к/apache-tomcat-9/bin/shutdown.sh`
* **Windows:** `C:\путь\к\apache-tomcat-9\bin\shutdown.bat`

---

## Решение возможных проблем

Если страница не открывается или выдаёт ошибку:
1. Проверьте лог сервера в файле `logs/catalina.out` (на Windows — `logs\catalina.log`) внутри папки Tomcat.
2. Убедитесь, что используется именно **Apache Tomcat 9** (не 10 и не 11) и **JDK 17 или 21**.
3. Убедитесь, что MySQL запущен, база `skincare_tracker` создана, а пользователь `skincare` имеет к ней доступ.

---

## Архитектура и маршруты

Приложение построено по многослойной архитектуре MVC:

| Слой | Пакет / директория | Назначение |
| --- | --- | --- |
| Model | `com.cours.skincare.model` | POJO-сущности (`Brand`, `Category`, `Product`, `Routine`, `RoutineProduct`) |
| Exception | `com.cours.skincare.exception` | Проверяемое исключение валидации `ValidationException` |
| DAO | `com.cours.skincare.dao` | Подключение (`ConnectorDB`) и SQL-запросы через `PreparedStatement` |
| Service | `com.cours.skincare.service` | Валидация ввода (`InputCheck`) и управление транзакциями JDBC |
| Filter | `com.cours.skincare.filter` | Фильтр кодировки `EncodingFilter` (UTF-8) |
| Controller | `com.cours.skincare.controller` | Сервлеты обработки HTTP GET/POST и шаблона Post/Redirect/Get |
| View | `src/main/webapp` | JSP-страницы с EL и JSTL (без Java-скриптлетов) и стили CSS |

### Реализованные бизнес-процессы

| Процесс | Метод | URL | Сервлет |
| --- | --- | --- | --- |
| Добавление бренда | `POST` | `/brands` | `AddBrandServlet` |
| Добавление категории | `POST` | `/categories` | `AddCategoryServlet` |
| Регистрация средства на полке | `POST` | `/products/add` | `AddProductServlet` |
| Создание схемы ухода | `POST` | `/routines` | `CreateRoutineServlet` |
| Добавление средства в схему | `POST` | `/routines/products` | `AddProductToRoutineServlet` |
| Просмотр и фильтрация полки | `GET` | `/shelf?categoryId=` | `FilterShelfServlet` |
| Списание средства (транзакция) | `POST` | `/products/write-off` | `WriteOffProductServlet` |
| Возврат средства на полку | `POST` | `/products/restore` | `RestoreProductServlet` |
