package com.cours.skincare.service;

import com.cours.skincare.dao.CategoryDao;
import com.cours.skincare.dao.ConnectorDB;
import com.cours.skincare.exception.ValidationException;
import com.cours.skincare.model.Category;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class CategoryService {

    private final CategoryDao categoryDao = new CategoryDao();

    public List<Category> findAll() throws SQLException {
        try (Connection connection = ConnectorDB.getConnection()) {
            return categoryDao.findAll(connection);
        }
    }

    public void add(String nameRaw) throws ValidationException, SQLException {
        // Очистка и проверка текста из формы (например, обрезка пробелов).
        String name = InputCheck.requiredText(nameRaw, "Название", 100);
        try (Connection connection = ConnectorDB.getConnection()) {
            // Проверка на уникальность перед вставкой.
            if (categoryDao.existsByName(connection, name)) {
                throw new ValidationException("Категория «" + name + "» уже есть в справочнике");
            }
            try {
                // Попытка вставки в таблицу Category.
                categoryDao.insert(connection, name);
            } catch (SQLIntegrityConstraintViolationException exception) {
                // Перехват исключения от MySQL, если уникальный ключ все же был нарушен.
                throw new ValidationException("Категория «" + name + "» уже есть в справочнике");
            }
        }
    }
}