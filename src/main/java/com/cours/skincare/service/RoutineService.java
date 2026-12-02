package com.cours.skincare.service;

import com.cours.skincare.dao.ConnectorDB;
import com.cours.skincare.dao.ProductDao;
import com.cours.skincare.dao.RoutineDao;
import com.cours.skincare.dao.RoutineProductDao;
import com.cours.skincare.exception.ValidationException;
import com.cours.skincare.model.Product;
import com.cours.skincare.model.Routine;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/**
 * Сервис управления схемами ухода (утро, вечер) и их шагами.
 */
public class RoutineService {

    // Статический список допустимых констант. List.of создает неизменяемую коллекцию
    public static final List<String> TIMES_OF_DAY = List.of("Утро", "Вечер", "Любое");

    // лимит на количество шагов в одной схеме
    private static final int MAX_STEP = 100;

    // DAO для работы с таблицами Routine, Routine_Product и Product
    private final RoutineDao routineDao = new RoutineDao();
    private final RoutineProductDao routineProductDao = new RoutineProductDao();
    private final ProductDao productDao = new ProductDao();

    // Запрос всех схем сразу с вложенными в них шагами (выполняется через LEFT JOIN в DAO)
    public List<Routine> findAllWithSteps() throws SQLException {
        try (Connection connection = ConnectorDB.getConnection()) {
            return routineDao.findAllWithSteps(connection);
        }
    }

    // Поиск одной конкретной схемы по ее ID.
    public Routine findWithSteps(String idRaw) throws ValidationException, SQLException {
        int id = InputCheck.requiredPositiveInt(idRaw, "Схема ухода");
        try (Connection connection = ConnectorDB.getConnection()) {
            return routineDao.findWithStepsById(connection, id);
        }
    }

    // Создание новой пустой схемы.
    public void create(String nameRaw, String timeRaw) throws ValidationException, SQLException {
        String name = InputCheck.requiredText(nameRaw, "Название", 150);
        String timeOfDay = InputCheck.requiredText(timeRaw, "Время суток", 20);

        // Проверяем, что прислали именно "Утро", "Вечер" или "Любое".
        // Если подменим value в HTML на "Обед", метод contains вернет false и вылетит ошибка
        if (!TIMES_OF_DAY.contains(timeOfDay)) {
            throw new ValidationException("Время суток можно выбрать только из списка: Утро, Вечер или Любое");
        }
        try (Connection connection = ConnectorDB.getConnection()) {
            routineDao.insert(connection, name, timeOfDay);
        }
    }

    // Добавление шага (средства) внутрь схемы
    public void addProduct(String routineIdRaw, String productIdRaw, String stepRaw)
            throws ValidationException, SQLException {

        int routineId = InputCheck.requiredPositiveInt(routineIdRaw, "Схема ухода");
        int productId = InputCheck.requiredPositiveInt(productIdRaw, "Средство");
        int stepOrder = InputCheck.requiredPositiveInt(stepRaw, "Номер шага");

        if (stepOrder > MAX_STEP) {
            throw new ValidationException("Номер шага не больше " + MAX_STEP);
        }

        try (Connection connection = ConnectorDB.getConnection()) {
            // Схема должна существовать в базе.
            if (routineDao.findById(connection, routineId) == null) {
                throw new ValidationException("Схема ухода не найдена");
            }
            // Средство должно существовать на полке.
            Product product = productDao.findById(connection, productId);
            if (product == null) {
                throw new ValidationException("Средство не найдено");
            }
            // Закончившееся средство нельзя ставить в схемы
            if (product.isFinished()) {
                throw new ValidationException("Закончившееся средство нельзя добавить в схему ухода");
            }
            // Одно и то же средство нельзя добавить в одну схему два раза (уникальный индекс в БД).
            if (routineProductDao.existsByRoutineAndProduct(connection, routineId, productId)) {
                throw new ValidationException("Это средство уже есть в схеме");
            }
            // Номер шага не должен быть занят другим средством в этой схеме.
            if (routineProductDao.existsByRoutineAndStep(connection, routineId, stepOrder)) {
                throw new ValidationException("Шаг " + stepOrder + " уже занят");
            }

            // Если все бизнес-правила соблюдены, пытаемся сохранить.
            try {
                routineProductDao.insert(connection, routineId, productId, stepOrder);
            } catch (SQLIntegrityConstraintViolationException exception) {
                // Подстраховка на уровне БД (если параллельно другой запрос занял этот же шаг)
                throw new ValidationException("Нельзя добавить средство: такой шаг или средство уже есть в схеме");
            }
        }
    }
}