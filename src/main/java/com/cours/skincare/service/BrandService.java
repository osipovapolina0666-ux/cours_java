package com.cours.skincare.service;

import com.cours.skincare.dao.BrandDao;
import com.cours.skincare.dao.ConnectorDB;
import com.cours.skincare.exception.ValidationException;
import com.cours.skincare.model.Brand;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/**
 * Сервис — проверить то, что ввел пользователь, открыть подключение к базе и передать команду в DAO
 */
public class BrandService {

    // Создаем экземпляр DAO для работы с таблицей брендов.
    private final BrandDao brandDao = new BrandDao();

    // Метод для получения списка всех брендов. Выбрасывает SQLException, если база упала.
    public List<Brand> findAll() throws SQLException {
        // Конструкция try-with-resources безопасно закроет connection, когда блок закончится, даже если внутри произойдет ошибка
        try (Connection connection = ConnectorDB.getConnection()) {
            // Передаем открытое соединение в DAO, чтобы он выполнил SELECT и вернул список.
            return brandDao.findAll(connection);
        }
    }

    // Метод добавления нового бренда. Принимает "сырую" строку (nameRaw) из формы.
    public void add(String nameRaw) throws ValidationException, SQLException {
        // Проверяем, что строка не пустая и не длиннее 100 символов
        // Если что-то не так, InputCheck выбросит ValidationException
        String name = InputCheck.requiredText(nameRaw, "Название", 100);

        // Открываем соединение с базой.
        try (Connection connection = ConnectorDB.getConnection()) {
            // Если бренд уже есть, бросаем ошибку
            if (brandDao.existsByName(connection, name)) {
                throw new ValidationException("Бренд «" + name + "» уже есть в справочнике");
            }
            try {
                // Если проверки пройдены, просим DAO сделать INSERT
                brandDao.insert(connection, name);
            } catch (SQLIntegrityConstraintViolationException exception) {
                // если два пользователя одновременно нажали "Добавить" с одним и тем же именем, и проверка existsByName у обоих прошла успешно.
                // База данных сама отклонит дубликат благодаря уникальному индексу, а мы превратим это в понятную ошибку
                throw new ValidationException("Бренд «" + name + "» уже есть в справочнике");
            }
        }
    }
}