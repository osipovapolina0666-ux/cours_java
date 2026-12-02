package com.cours.skincare.service;

import com.cours.skincare.exception.ValidationException;

/**
 * Утилитный класс для проверки входящих данных от пользователя
 * незя от final наследовать, мы только юзаем все эти методы
 */
final class InputCheck {

    // Приватный конструктор гарантирует, что никто не сможет создать объект 'new InputCheck()'.
    // плюсом все методы здесь статические — вызываются у самого класса.
    private InputCheck() {
    }

    // Метод проверяет текстовые поля
    // static позволяет вызывать метод так: InputCheck.requiredText(...)
    static String requiredText(String raw, String field, int maxLength) throws ValidationException {
        // Проверка на null (если параметр вообще не прислали) или isBlank (если прислали только пробелы).
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Заполните поле «" + field + "»");
        }
        // trim() отрезает лишние пробелы в начале и в конце строки
        String value = raw.trim();
        // Защита базы данных: если строка длиннее, чем вмещает колонка, MySQL выдаст ошибку.
        if (value.length() > maxLength) {
            throw new ValidationException("Поле «" + field + "» не длиннее " + maxLength + " символов");
        }
        return value; // Возвращаем очищенную и проверенную строку.
    }

    // Метод для проверки чисел
    static int requiredPositiveInt(String raw, String field) throws ValidationException {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Заполните поле «" + field + "»");
        }
        try {
            // Integer.parseInt пытается превратить строку (например "5") в число int.
            int value = Integer.parseInt(raw.trim());
            if (value <= 0) {
                throw new ValidationException("Поле «" + field + "» должно быть больше нуля");
            }
            return value; // Возвращаем готовое число.
        } catch (NumberFormatException exception) {
            // Если в строке были буквы (например "пять" или "id=мусор"), parseInt выбросит эту ошибку и мы ее ловим
            throw new ValidationException("Поле «" + field + "» должно быть целым числом");
        }
    }
}