package com.cours.skincare.dao;

import com.cours.skincare.model.Routine;
import com.cours.skincare.model.RoutineProduct;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RoutineDao {

    // Используем LEFT JOIN! Это гарантирует, что мы получим
    // схему ухода, даже если пользователь еще не добавил в нее ни одного шага (баночки).
    private static final String WITH_STEPS_SELECT =
            "SELECT r.id AS routine_id, r.name AS routine_name, r.time_of_day, "
                    + "rp.id AS link_id, rp.step_order, rp.product_id, p.name AS product_name, b.name AS brand_name "
                    + "FROM Routine r "
                    + "LEFT JOIN Routine_Product rp ON rp.routine_id = r.id "
                    + "LEFT JOIN Product p ON p.id = rp.product_id "
                    + "LEFT JOIN Brand b ON b.id = p.brand_id ";

    // Получить все схемы ухода со всеми их шагами
    public List<Routine> findAllWithSteps(Connection connection) throws SQLException {
        String sql = WITH_STEPS_SELECT + "ORDER BY r.name, r.id, rp.step_order";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return collect(resultSet); // Отправляем сырую таблицу сложному сборщику
        }
    }

    // Найти одну конкретную схему со всеми ее шагами
    public Routine findWithStepsById(Connection connection, int id) throws SQLException {
        String sql = WITH_STEPS_SELECT + "WHERE r.id = ? ORDER BY rp.step_order";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Routine> routines = collect(resultSet);
                if (routines.isEmpty()) {
                    return null;
                }
                return routines.get(0); // Забираем единственный собранный элемент
            }
        }
    }

    // Технический запрос: найти только базовые данные рутины (без шагов)
    public Routine findById(Connection connection, int id) throws SQLException {
        String sql = "SELECT id, name, time_of_day FROM Routine WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                Routine routine = new Routine();
                routine.setId(resultSet.getInt("id"));
                routine.setName(resultSet.getString("name"));
                routine.setTimeOfDay(resultSet.getString("time_of_day"));
                return routine;
            }
        }
    }

    // Создать новую, пока еще пустую схему ухода (без продуктов)
    public void insert(Connection connection, String name, String timeOfDay) throws SQLException {
        String sql = "INSERT INTO Routine (name, time_of_day) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, timeOfDay);
            statement.executeUpdate();
        }
    }

    /**
     * Сложный сборщик. SQL возвращает, например, 3 строки с одинаковой рутиной (т.к. в ней 3 шага).
     * Этот метод схлопывает их в ОДИН объект Routine, куда складывает список из 3 шагов.
     */
    private List<Routine> collect(ResultSet resultSet) throws SQLException {
        // Словарь для хранения уникальных рутин (чтобы не создавать дубликаты)
        Map<Integer, Routine> routines = new LinkedHashMap<>();

        while (resultSet.next()) {
            int routineId = resultSet.getInt("routine_id");
            Routine routine = routines.get(routineId); // Проверяем, создавали ли мы уже коробку для этой рутины

            if (routine == null) {
                // Если нет, создаем новую и кладем в словарь
                routine = new Routine();
                routine.setId(routineId);
                routine.setName(resultSet.getString("routine_name"));
                routine.setTimeOfDay(resultSet.getString("time_of_day"));
                routines.put(routineId, routine);
            }

            // Пытаемся достать шаг
            int linkId = resultSet.getInt("link_id");

            // Из-за LEFT JOIN шага может не быть. wasNull() проверяет, пустая ли была ячейка в базе.
            if (!resultSet.wasNull()) {
                // Если шаг существует, создаем для него объект
                RoutineProduct step = new RoutineProduct();
                step.setId(linkId);
                step.setRoutineId(routineId);
                step.setStepOrder(resultSet.getInt("step_order"));
                step.setProductId(resultSet.getInt("product_id"));
                step.setProductName(resultSet.getString("product_name"));
                step.setBrandName(resultSet.getString("brand_name"));

                // И добавляем этот шаг во внутренний список текущей рутины
                routine.getSteps().add(step);
            }
        }
        // Возвращаем все собранные уникальные рутины в виде обычного списка
        return new ArrayList<>(routines.values());
    }
}