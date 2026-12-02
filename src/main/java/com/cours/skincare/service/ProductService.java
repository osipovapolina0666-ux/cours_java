package com.cours.skincare.service;

import com.cours.skincare.dao.BrandDao;
import com.cours.skincare.dao.CategoryDao;
import com.cours.skincare.dao.ConnectorDB;
import com.cours.skincare.dao.ProductDao;
import com.cours.skincare.dao.RoutineProductDao;
import com.cours.skincare.exception.ValidationException;
import com.cours.skincare.model.Product;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProductService {

    // Логгер для записи серьезных системных ошибок в консоль сервера
    private static final Logger LOGGER = Logger.getLogger(ProductService.class.getName());

    // насоздавали DAO чтобы обращаться к разным таблицам
    private final ProductDao productDao = new ProductDao();
    private final BrandDao brandDao = new BrandDao();
    private final CategoryDao categoryDao = new CategoryDao();
    private final RoutineProductDao routineProductDao = new RoutineProductDao();

    // Метод для вывода полки
    public List<Product> findShelf(String categoryIdRaw) throws ValidationException, SQLException {
        try (Connection connection = ConnectorDB.getConnection()) {
            // Если фильтр пустой (нажали "Все"), достаем вообще все средства
            if (categoryIdRaw == null || categoryIdRaw.isBlank()) {
                return productDao.findAll(connection);
            }
            // Если есть фильтр, проверяем, что это число.
            int categoryId = InputCheck.requiredPositiveInt(categoryIdRaw, "Категория");
            // Проверяем, существует ли такая категория в базе
            if (categoryDao.findById(connection, categoryId) == null) {
                throw new ValidationException("Категория не найдена");
            }
            // Выводим только средства этой категории.
            return productDao.findByCategory(connection, categoryId);
        }
    }

    // Вывод только тех средств, которые еще не закончились (для выпадающего списка при добавлении в схему)
    public List<Product> findActive() throws SQLException {
        try (Connection connection = ConnectorDB.getConnection()) {
            return productDao.findActive(connection);
        }
    }

    // Добавление нового средства на полку
    public void add(String nameRaw, String ingredientsRaw, String brandIdRaw, String categoryIdRaw)
            throws ValidationException, SQLException {
        // Прогоняем все 4 поля через валидатор
        String name = InputCheck.requiredText(nameRaw, "Название", 200);
        String ingredients = InputCheck.requiredText(ingredientsRaw, "Состав", 8000);
        int brandId = InputCheck.requiredPositiveInt(brandIdRaw, "Бренд");
        int categoryId = InputCheck.requiredPositiveInt(categoryIdRaw, "Категория");

        try (Connection connection = ConnectorDB.getConnection()) {
            // сервис проверяет, не подделал ли кто-то HTML-код, отправив ID несуществующего бренда или категории
            if (brandDao.findById(connection, brandId) == null) {
                throw new ValidationException("Выбранный бренд не найден");
            }
            if (categoryDao.findById(connection, categoryId) == null) {
                throw new ValidationException("Выбранная категория не найдена");
            }
            // Сохраняем в таблицу Product.
            productDao.insert(connection, name, ingredients, brandId, categoryId);
        }
    }

    // Списание средства. Статус is_empty = true и удаление банки из всех схем должны произойти строго ОДНОВРЕМЕННО
    public void writeOff(String idRaw) throws ValidationException, SQLException {
        int productId = InputCheck.requiredPositiveInt(idRaw, "Средство");
        try (Connection connection = ConnectorDB.getConnection()) {
            // Включаем ТРАНЗАКЦИЮ. По умолчанию JDBC сохраняет каждый запрос сразу (AutoCommit=true)
            // false означает: "накапливай запросы, но не применяй их к базе, пока я не скажу commit".
            connection.setAutoCommit(false);
            boolean committed = false; // Флаг успешности
            try {
                // Блокируем строку в базе (FOR UPDATE в DAO). Если другой пользователь одновременно
                // пытается списать эту же банку, он будет ждать, пока мы не закончим
                Product product = productDao.findByIdForUpdate(connection, productId);
                if (product == null) {
                    throw new ValidationException("Средство не найдено");
                }
                if (product.isFinished()) {
                    throw new ValidationException("Средство уже списано");
                }
                // меняем статус на "закончилось".
                if (productDao.markEmpty(connection, productId) != 1) {
                    throw new ValidationException("Средство не найдено");
                }
                // удаляем из схем
                routineProductDao.deleteByProductId(connection, productId);

                // Если мы дошли до сюда, ошибок не было. Подтверждаем транзакцию
                connection.commit();
                committed = true;
            } finally {
                // Блок finally выполнится в любом случае и это наша перестраховка
                if (!committed) {
                    // Если флаг false, вызываем откат (rollback)
                    // Обе операции (смена статуса и удаление шагов) отменятся
                    rollbackQuietly(connection);
                }
            }
        }
    }

    // Возврат средства на полку (только статус в рутины сам пользователь)
    public void restore(String idRaw) throws ValidationException, SQLException {
        int productId = InputCheck.requiredPositiveInt(idRaw, "Средство");
        try (Connection connection = ConnectorDB.getConnection()) {
            // Транзакция здесь тоже нужна, чтобы корректно работать с блокировкой строки (FOR UPDATE)
            connection.setAutoCommit(false);
            boolean committed = false;
            try {
                Product product = productDao.findByIdForUpdate(connection, productId);
                if (product == null) {
                    throw new ValidationException("Средство не найдено");
                }
                if (!product.isFinished()) {
                    throw new ValidationException("Средство и так на полке");
                }
                // Ставим is_empty = false.
                if (productDao.markAvailable(connection, productId) != 1) {
                    throw new ValidationException("Средство не найдено");
                }
                connection.commit();
                committed = true;
            } finally {
                if (!committed) {
                    rollbackQuietly(connection);
                }
            }
        }
    }

    // Вспомогательный метод для тихого отката транзакции
    private void rollbackQuietly(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException exception) {
            // Если даже откат сломался (например, отпала сеть с базой), пишем красную ошибку в логи.
            LOGGER.log(Level.SEVERE, "Откат транзакции списания не выполнен", exception);
        }
    }
}