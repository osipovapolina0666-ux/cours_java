package com.cours.skincare.controller;

import com.cours.skincare.exception.ValidationException;
import com.cours.skincare.service.BrandService;
import com.cours.skincare.service.CategoryService;
import com.cours.skincare.service.ProductService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

public class AddProductServlet extends CatalogServlet {

    // Этому сервлету нужны сразу 3 сервиса, так как средство связано и с брендом, и с категорией.
    private final ProductService productService = new ProductService();
    private final BrandService brandService = new BrandService();
    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Логика отрисовки формы вынесена в отдельный приватный метод, так как она вызывается в двух местах
            showForm(request, response);
        } catch (SQLException exception) {
            fail(request, response, exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Собираем 4 параметра из формы и отдаем ProductService.
            // мы передаем "сырые" строки, а уже сервис будет пытаться сделать из ID числа (Integer.parseInt).
            productService.add(
                    request.getParameter("name"),
                    request.getParameter("ingredients"),
                    request.getParameter("brandId"),
                    request.getParameter("categoryId"));
            // При успехе перенаправляем на полку
            redirectWithMessage(request, response, "/shelf", "Средство добавлено на полку");
        } catch (ValidationException exception) {
            request.setAttribute("error", exception.getMessage());
            // Если ошибка валидации — просто перерисовываем форму. Все списки загрузятся заново через doGet.
            doGet(request, response);
        } catch (SQLException exception) {
            fail(request, response, exception);
        }
    }

    // Вспомогательный метод для загрузки справочников
    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        // Подготавливаем данные для <select>
        request.setAttribute("brands", brandService.findAll());
        request.setAttribute("categories", categoryService.findAll());
        show(request, response, "product-form.jsp", "shelf", "Новое средство");
    }
}