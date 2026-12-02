package com.cours.skincare.controller;

import com.cours.skincare.exception.ValidationException;
import com.cours.skincare.model.Routine;
import com.cours.skincare.service.ProductService;
import com.cours.skincare.service.RoutineService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Сервлет просмотра деталей схемы и добавления в нее шагов.
 */
public class AddProductToRoutineServlet extends CatalogServlet {

    private final RoutineService routineService = new RoutineService();
    private final ProductService productService = new ProductService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Выгружаем все "активные" средства для выпадающего списка
            request.setAttribute("products", productService.findActive());
            // Читаем параметр из адресной строки, например ?routineId=5
            String routineId = request.getParameter("routineId");

            // Защита: если ID передан, пытаемся найти схему в базе
            if (routineId != null && !routineId.isBlank()) {
                Routine routine = routineService.findWithSteps(routineId);
                // Передаем объект схемы в JSP
                request.setAttribute("routine", routine);

                // Если по такому ID в базе ничего нет (кто-то ввел ?routineId=99999 руками),
                // и при этом нет других ошибок, ставим ошибку.
                if (routine == null && request.getAttribute("error") == null) {
                    request.setAttribute("error", "Схема ухода не найдена");
                }
            }
            show(request, response, "routine-product.jsp", "routines", "Схема ухода");
        } catch (ValidationException exception) {
            // Сюда попадем, если в URL передали буквы вместо цифр (InputCheck бросит ошибку)
            request.setAttribute("error", exception.getMessage());
            show(request, response, "routine-product.jsp", "routines", "Схема ухода");
        } catch (SQLException exception) {
            fail(request, response, exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String routineId = request.getParameter("routineId");
        try {
            routineService.addProduct(routineId, request.getParameter("productId"), request.getParameter("stepOrder"));
            // Редирект обратно внутрь этой же схемы с помощью вспомогательного метода routinePath
            redirectWithMessage(request, response, routinePath(routineId), "Средство добавлено в схему");
        } catch (ValidationException exception) {
            request.setAttribute("error", exception.getMessage());
            doGet(request, response);
        } catch (SQLException exception) {
            fail(request, response, exception);
        }
    }

    // Вспомогательный метод: если ID состоит из цифр, собираем ссылку /routines/products?routineId=5
    // Иначе откидываем на общий список схем.
    private String routinePath(String routineId) {
        if (routineId != null && routineId.matches("\\d+")) {
            return "/routines/products?routineId=" + routineId;
        }
        return "/routines";
    }
}