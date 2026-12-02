package com.cours.skincare.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Этот класс работает ТОЛЬКО с промежуточной таблицей Routine_Product (сохраняет ID связей)
public class RoutineProductDao {

    // Добавляет баночку в схему ухода
    public void insert(Connection connection, int routineId, int productId, int stepOrder) throws SQLException {
        String sql = "INSERT INTO Routine_Product (routine_id, product_id, step_order) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, routineId); // Куда добавляем
            statement.setInt(2, productId); // Что добавляем
            statement.setInt(3, stepOrder); // На какой по счету шаг
            statement.executeUpdate();
        }
    }

    // Автоматическая очистка: когда крем списали, удаляем его из ВСЕХ схем ухода
    public void deleteByProductId(Connection connection, int productId) throws SQLException {
        String sql = "DELETE FROM Routine_Product WHERE product_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            statement.executeUpdate();
        }
    }

    // Защита от дубликатов 1: нельзя добавить один и тот же крем в одну рутину дважды
    public boolean existsByRoutineAndProduct(Connection connection, int routineId, int productId) throws SQLException {
        String sql = "SELECT 1 FROM Routine_Product WHERE routine_id = ? AND product_id = ?";
        // Делегируем работу скрытому помощнику, чтобы не дублировать код
        return exists(connection, sql, routineId, productId);
    }

    // Защита от дубликатов 2: нельзя поставить два разных средства на один и тот же шаг (например, на шаг 1)
    public boolean existsByRoutineAndStep(Connection connection, int routineId, int stepOrder) throws SQLException {
        String sql = "SELECT 1 FROM Routine_Product WHERE routine_id = ? AND step_order = ?";
        return exists(connection, sql, routineId, stepOrder);
    }

    // Скрытый метод (DRY), который выполняет запрос на поиск с двумя любыми цифрами.
    // Если находит совпадение, возвращает true.
    private boolean exists(Connection connection, String sql, int first, int second) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, first);
            statement.setInt(2, second);
            try (ResultSet resultSet = statement.executeQuery()) {
                // Если в базе есть хоть одна такая строка (дубликат) — вернет true
                return resultSet.next();
            }
        }
    }
}