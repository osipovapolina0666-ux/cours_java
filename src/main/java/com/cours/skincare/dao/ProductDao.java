package com.cours.skincare.dao;

import com.cours.skincare.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    // Базовый SQL-запрос. Приклеивает тексты брендов и категорий к цифрам в баночке.
    // AS brand_name — на лету переименовывает колонку, чтобы не запутаться, чье это имя.
    private static final String PRODUCT_SELECT =
            "SELECT p.id, p.name, p.ingredients, p.is_empty, p.brand_id, b.name AS brand_name, "
                    + "p.category_id, c.name AS category_name "
                    + "FROM Product p "
                    + "INNER JOIN Brand b ON p.brand_id = b.id " // Клеим бренд по ID
                    + "INNER JOIN Category c ON p.category_id = c.id "; // Клеим категорию по ID

    // Получить всю полку
    public List<Product> findAll(Connection connection) throws SQLException {
        String sql = PRODUCT_SELECT + "ORDER BY p.name"; // Сортируем результат по имени продукта
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapAll(resultSet); // Отправляем собирать список
        }
    }

    // Фильтр по категории
    public List<Product> findByCategory(Connection connection, int categoryId) throws SQLException {
        String sql = PRODUCT_SELECT + "WHERE p.category_id = ? ORDER BY p.name";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, categoryId); // Подставляем ID выбранной категории (например, кремов)
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapAll(resultSet);
            }
        }
    }

    // Найти одну баночку со всеми текстовыми названиями (для отображения карточки)
    public Product findById(Connection connection, int id) throws SQLException {
        String sql = PRODUCT_SELECT + "WHERE p.id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet); // Возвращаем 1 собранный продукт
                }
                return null;
            }
        }
    }

    /**
     * Технический метод. Вызывается перед изменением статуса (списанием).
     * FOR UPDATE вешает "замок" на строку в БД, чтобы никто не изменил её одновременно с нами.
     * Здесь НЕТ JOIN'ов, мы берем только сырые данные самой баночки.
     */
    public Product findByIdForUpdate(Connection connection, int id) throws SQLException {
        String sql = "SELECT id, name, ingredients, is_empty, brand_id, category_id FROM Product WHERE id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null; // Баночка не найдена
                }
                // Собираем объект вручную, так как тут нет полей brand_name и category_name
                Product product = new Product();
                product.setId(resultSet.getInt("id"));
                product.setName(resultSet.getString("name"));
                product.setIngredients(resultSet.getString("ingredients"));
                product.setFinished(resultSet.getBoolean("is_empty"));
                product.setBrandId(resultSet.getInt("brand_id"));
                product.setCategoryId(resultSet.getInt("category_id"));
                return product;
            }
        }
    }

    // Выводит только средства, которые еще не закончились
    public List<Product> findActive(Connection connection) throws SQLException {
        String sql = PRODUCT_SELECT + "WHERE p.is_empty = FALSE ORDER BY p.name";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapAll(resultSet);
        }
    }

    // Создание новой баночки
    public void insert(Connection connection, String name, String ingredients, int brandId, int categoryId)
            throws SQLException {
        String sql = "INSERT INTO Product (name, ingredients, is_empty, brand_id, category_id) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, ingredients);
            // Принудительно говорим, что новая баночка полная (false = не пустая)
            statement.setBoolean(3, false);
            statement.setInt(4, brandId);
            statement.setInt(5, categoryId);
            statement.executeUpdate();
        }
    }

    // Кнопка "Списать" вызывает скрытый метод с флагом true
    public int markEmpty(Connection connection, int id) throws SQLException {
        return updateEmpty(connection, id, true);
    }

    // Кнопка "Вернуть на полку" вызывает скрытый метод с флагом false
    public int markAvailable(Connection connection, int id) throws SQLException {
        return updateEmpty(connection, id, false);
    }

    // Скрытый метод, делающий реальное обновление в БД
    private int updateEmpty(Connection connection, int id, boolean empty) throws SQLException {
        String sql = "UPDATE Product SET is_empty = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, empty);
            statement.setInt(2, id);
            return statement.executeUpdate(); // Возвращает кол-во измененных строк (1)
        }
    }

    // Скрытый метод: пробегает по ответу базы и собирает готовый список баночек
    private List<Product> mapAll(ResultSet resultSet) throws SQLException {
        List<Product> products = new ArrayList<>();
        while (resultSet.next()) {
            products.add(map(resultSet));
        }
        return products;
    }

    // Сборочный конвейер для одной баночки, включая текстовые названия от JOIN-запросов
    private Product map(ResultSet resultSet) throws SQLException {
        Product product = new Product();
        product.setId(resultSet.getInt("id"));
        product.setName(resultSet.getString("name"));
        product.setIngredients(resultSet.getString("ingredients"));
        product.setFinished(resultSet.getBoolean("is_empty"));
        product.setBrandId(resultSet.getInt("brand_id"));
        product.setBrandName(resultSet.getString("brand_name")); // Берем псевдоним AS brand_name
        product.setCategoryId(resultSet.getInt("category_id"));
        product.setCategoryName(resultSet.getString("category_name"));
        return product;
    }
}