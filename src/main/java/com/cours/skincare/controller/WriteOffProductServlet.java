package com.cours.skincare.controller;

import com.cours.skincare.exception.ValidationException;
import com.cours.skincare.service.ProductService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Сервлет списания. Не имеет своей HTML-страницы. Работает "невидимо".
 */
public class WriteOffProductServlet extends CatalogServlet {

    private final ProductService productService = new ProductService();

    /**
     * по правилам HTTP метод GET должен быть безопасным и ничего не менять в базе.
     * Если кто-то попытается вбить прямую ссылку /products/write-off в браузер (это GET-запрос),
     * мы ничего не списываем, а просто принудительно перекидываем его на полку (редирект).
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/shelf");
    }

    // Списание происходит только через POST-запрос (нажатие кнопки в форме на полке).
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Читаем скрытое поле categoryId (чтобы понять, откуда пользователь нажал списание - с общей полки или из фильтра)
        // и с помощью нашего метода shelfPath формируем путь для возврата.
        String path = shelfPath(request.getParameter("categoryId"));
        try {
            // Передаем ID средства в сервис для списания (is_empty = true + удаление из схем)
            productService.writeOff(request.getParameter("id"));
            // Редирект на полку с зеленой плашкой успеха
            redirectWithMessage(request, response, path, "Средство списано и удалено из схем ухода");
        } catch (ValidationException exception) {
            // Если средство уже было списано кем-то другим - редирект с красной ошибкой
            redirectWithError(request, response, path, exception.getMessage());
        } catch (SQLException exception) {
            fail(request, response, exception);
        }
    }
}