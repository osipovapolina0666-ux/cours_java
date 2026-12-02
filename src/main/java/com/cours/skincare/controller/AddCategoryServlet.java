package com.cours.skincare.controller;

import com.cours.skincare.exception.ValidationException;
import com.cours.skincare.service.CategoryService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Бизнес-процесс 2. Добавление категории: GET показывает справочник, POST сохраняет название.
 */
public class AddCategoryServlet extends CatalogServlet {

    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("categories", categoryService.findAll());
            show(request, response, "categories.jsp", "categories", "Категории");
        } catch (SQLException exception) {
            fail(request, response, exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            categoryService.add(request.getParameter("name"));
            redirectWithMessage(request, response, "/categories", "Категория добавлена");
        } catch (ValidationException exception) {
            request.setAttribute("error", exception.getMessage());
            doGet(request, response);
        } catch (SQLException exception) {
            fail(request, response, exception);
        }
    }
}
