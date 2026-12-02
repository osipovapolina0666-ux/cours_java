package com.cours.skincare.dao;

import com.cours.skincare.model.Brand;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BrandDao {
    // Выгружает все бренды по алфавиту
    public List<Brand> findAll(Connection connection) throws SQLException {
        String sql = "SELECT id, name FROM Brand ORDER BY name";
        // try-with-resources сам закроет statement и resultSet после работы
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Brand> brands = new ArrayList<>(); // Создаем пустой список
            // сдвигает курсор по строкам ответа базы
            while (resultSet.next()) {
                brands.add(map(resultSet)); // Превращаем строку БД в объект Java и кладем в список
            }
            return brands;
        }
    }

    // Ищет один бренд по его ID
    public Brand findById(Connection connection, int id) throws SQLException {
        String sql = "SELECT id, name FROM Brand WHERE id = ?"; // Знак вопроса — безопасная заглушка
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id); // Ставим переданный id на место первого знака вопроса

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) { // Если строка найдена (такой ID есть)
                    return map(resultSet); // Возвращаем готовый объект
                }
                return null; // Если база ответила пустотой
            }
        }
    }

    // Проверяет, занято ли уже такое название бренда
    public boolean existsByName(Connection connection, String name) throws SQLException {
        String sql = "SELECT 1 FROM Brand WHERE name = ?"; // просим вернуть просто 1, а не все данные
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name); // Безопасно подставляем текст

            try (ResultSet resultSet = statement.executeQuery()) {
                // Если нашлась хоть одна строчка, вернет true, иначе false
                return resultSet.next();
            }
        }
    }

    // Создает новый бренд
    public void insert(Connection connection, String name) throws SQLException {
        String sql = "INSERT INTO Brand (name) VALUES (?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            // Используем executeUpdate для изменения данных (INSERT/UPDATE/DELETE)
            statement.executeUpdate();
        }
    }

    // Скрытый конвейер: превращает сырую строку базы данных в Java-объект
    private Brand map(ResultSet resultSet) throws SQLException {
        Brand brand = new Brand(); // Создаем пустую коробку
        brand.setId(resultSet.getInt("id")); // Вытаскиваем число из колонки id и кладем в объект
        brand.setName(resultSet.getString("name")); // Вытаскиваем текст из колонки name
        return brand; // Возвращаем собранный объект
    }
}