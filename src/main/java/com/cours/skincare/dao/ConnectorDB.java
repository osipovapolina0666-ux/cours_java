package com.cours.skincare.dao;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Класс-утилита для выдачи подключений к базе данных.
 * Модификатор final запрещает наследование
 */
public final class ConnectorDB {
    // Имя файла с настройками, который лежит в папке resources
    private static final String PROPERTIES_FILE = "database.properties";
    // Специальный объект-словарь для хранения настроек "ключ=значение"
    private static final Properties PROPERTIES = new Properties();

    // Статический блок. Выполняется ровно ОДИН раз при запуске программы
    static {
        // Ищем файл database.properties внутри скомпилированного проекта
        try (InputStream input = ConnectorDB.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            // Если файл забыли создать или положили не туда — сразу останавливаем программу
            if (input == null) {
                throw new ExceptionInInitializerError("Файл " + PROPERTIES_FILE + " не найден в classpath");
            }

            // Читаем файл строго в кодировке UTF-8
            try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                PROPERTIES.load(reader); // Загружаем все строки из файла в наш словарь PROPERTIES
            }

            // Достаем из словаря имя драйвера (типо мой com.mysql.cj.jdbc.Driver)
            String driver = PROPERTIES.getProperty("db.driver");
            if (driver == null || driver.isBlank()) {
                throw new ExceptionInInitializerError("В database.properties не задан db.driver");
            }

            // Принудительно загружаем класс драйвера MySQL в оперативную память
            Class.forName(driver);

        } catch (IOException | ClassNotFoundException exception) {
            // Ловим ошибки чтения файла или отсутствия библиотеки драйвера и роняем сервер
            throw new ExceptionInInitializerError(exception);
        }
    }

    // Приватный конструктор запрещает писать `new ConnectorDB()` в другом коде.
    // Нам не нужны объекты этого класса, только его статический метод.
    private ConnectorDB() {
    }

    /**
     * Главный метод, который используют все DAO классы.
     * Открывает сетевой канал (TCP) к базе данных и возвращает его.
     */
    public static Connection getConnection() throws SQLException {
        // Достаем адрес, логин и пароль из загруженного словаря
        String url = PROPERTIES.getProperty("db.url");
        String user = PROPERTIES.getProperty("db.user");
        String password = PROPERTIES.getProperty("db.password");

        // Защита: если забыли указать пароль или логин, выбрасываем ошибку SQL
        if (url == null || user == null || password == null) {
            throw new SQLException("В database.properties должны быть db.url, db.user и db.password");
        }

        // DriverManager берет наши данные, стучится в MySQL и отдает готовое соединение
        return DriverManager.getConnection(url, user, password);
    }
}