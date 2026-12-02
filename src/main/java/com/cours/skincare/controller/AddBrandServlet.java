package com.cours.skincare.controller;

import com.cours.skincare.exception.ValidationException;
import com.cours.skincare.service.BrandService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;


// Сервлет для работы с брендами. Наследует наши удобные методы из CatalogServlet.
public class AddBrandServlet extends CatalogServlet {

    // Создаем сервис, который будет выполнять все проверки, общение с DAO
    private final BrandService brandService = new BrandService();

    // doGet срабатывает, когда пользователь просто переходит по ссылке
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Просим сервис достать все бренды из БД и кладем их в request под именем "brands"
            request.setAttribute("brands", brandService.findAll());
            // Вызываем унаследованный метод show для отрисовки страницы brands.jsp
            show(request, response, "brands.jsp", "brands", "Бренды");
        } catch (SQLException exception) {
            // Если БД упала, перехватываем ошибку и показываем error.jsp
            fail(request, response, exception);
        }
    }

    // doPost срабатывает, когда пользователь нажимает кнопку "submit" в форме (<form method="post">).
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // request.getParameter("name") достает то, что ввели в <input name="name">
            // Передаем это в сервис для сохранения.
            brandService.add(request.getParameter("name"));
            // Если все прошло успешно, делаем REDIRECT (чтобы при обновлении страницы форма не отправилась дважды)
            redirectWithMessage(request, response, "/brands", "Бренд добавлен");
        } catch (ValidationException exception) {
            // Если сервис выбросил ValidationException
            // мы кладем текст ошибки в атрибут "error" (он покажется красным цветом в шапке)
            request.setAttribute("error", exception.getMessage());
            // Вызываем doGet ВРУЧНУЮ отсюда, это перерисует страницу со списком брендов и покажет ошибку,
            // при этом введенный текст не потеряется.
            doGet(request, response);
        } catch (SQLException exception) {
            // Фатальная ошибка базы
            fail(request, response, exception);
        }
    }
}