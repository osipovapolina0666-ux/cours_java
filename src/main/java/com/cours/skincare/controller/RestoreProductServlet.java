package com.cours.skincare.controller;

import com.cours.skincare.exception.ValidationException;
import com.cours.skincare.service.ProductService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

public class RestoreProductServlet extends CatalogServlet {

    private final ProductService productService = new ProductService();

    // Аналогичная защита от изменения статуса через прямую GET-ссылку в браузере.
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/shelf");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Формируем "умный путь" для редиректа
        String path = shelfPath(request.getParameter("categoryId"));
        try {
            // Передаем ID в сервис для возврата (is_empty = false)
            productService.restore(request.getParameter("id"));
            redirectWithMessage(request, response, path,
                    "Средство снова активно. В схемы ухода его нужно добавить заново");
        } catch (ValidationException exception) {
            redirectWithError(request, response, path, exception.getMessage());
        } catch (SQLException exception) {
            fail(request, response, exception);
        }
    }
}