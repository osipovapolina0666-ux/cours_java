package com.cours.skincare.controller;

import com.cours.skincare.exception.ValidationException;
import com.cours.skincare.service.CategoryService;
import com.cours.skincare.service.ProductService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Фильтр полки. Показывает средства, привязанные к категории, или всю полку.
 */
public class FilterShelfServlet extends CatalogServlet {

    private final ProductService productService = new ProductService();
    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Выгружаем категории для кнопок-фильтров
            request.setAttribute("categories", categoryService.findAll());
            try {
                // Пытаемся найти средства. Передаем "сырой" параметр categoryId из URL.
                // Если его нет (нажали кнопку "Все"), productService вернет всю полку.
                request.setAttribute("products", productService.findShelf(request.getParameter("categoryId")));
            } catch (ValidationException exception) {
                // Если в URL передали мусор (например ?categoryId=hello) или ID несуществующей категории:
                // Отдаем JSP пустой список, чтобы страница не упала.
                request.setAttribute("products", List.of());
                // Показываем ошибку в шапке (если она еще не установлена)
                if (request.getAttribute("error") == null) {
                    request.setAttribute("error", exception.getMessage());
                }
            }
            show(request, response, "shelf.jsp", "shelf", "Моя полка");
        } catch (SQLException exception) {
            fail(request, response, exception);
        }
    }
}