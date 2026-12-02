package com.cours.skincare.controller;

import com.cours.skincare.exception.ValidationException;
import com.cours.skincare.service.RoutineService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

public class CreateRoutineServlet extends CatalogServlet {

    // Создаем экземпляр сервиса
    private final RoutineService routineService = new RoutineService();

    /**
     * Метод doGet обрабатывает обычные переходы по ссылке
     * Его главная задача — подготовить все необходимые данные и передать их странице JSP для отрисовки.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Выгружаем из базы все созданные схемы вместе с их шагами.
            // Результат кладем в "коробку" под именем "routines", чтобы JSP смогла перебрать их в <c:forEach>
            request.setAttribute("routines", routineService.findAllWithSteps());

            // 2. Константы времени суток (Утро, Вечер, Любое) хранятся в коде RoutineService
            // Мы передаем их в JSP под именем "timesOfDay" для автоматической отрисовки выпадающего списка <select>,
            request.setAttribute("timesOfDay", RoutineService.TIMES_OF_DAY);

            // Вызываем унаследованный метод show из CatalogServlet.
            // Он скрыто (через forward) передаст управление файлу "routines.jsp", подсветит пункт меню "routines" и задаст заголовок страницы
            show(request, response, "routines.jsp", "routines", "Схемы ухода");
        } catch (SQLException exception) {
            // Если на этапе выгрузки данных база недоступна, перехватываем SQLException и отдаем в глобальный обработчик fail,
            // который покажет страницу error.jsp с текстом
            fail(request, response, exception);
        }
    }

    // Метод doPost срабатывает только тогда, когда пользователь нажимает кнопку "Создать схему" в форме (<form method="post">)
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // request.getParameter достает "сырые" текстовые значения, которые пользователь ввел в поля <input name="name"> и <select name="timeOfDay">.
            // Сервлет не проверяет их сам, а сразу делегирует это методу create в сервисе
            routineService.create(request.getParameter("name"), request.getParameter("timeOfDay"));

            // Если сервис успешно сохранил схему в БД и не выбросил ошибок, применяем паттерн Post-Redirect-Get.
            // Метод redirectWithMessage отправит браузеру команду 302 Redirect на адрес "/routines" и приклеит зеленое сообщение.
            // Это заставит браузер забыть POST-запрос и открыть страницу заново чистым GET-запросом
            redirectWithMessage(request, response, "/routines", "Схема ухода создана");
        } catch (ValidationException exception) {
            // Если пользователь оставил поле пустым или ввел время суток не из списка, сервис выбросит ValidationException.
            // Мы ловим эту ошибку и кладем её текст в атрибут "error", чтобы JSP показала красную плашку в шапке
            request.setAttribute("error", exception.getMessage());
            // doGet заново загрузит списки из базы и отдаст ту же самую страницу.
            // Благодаря этому форма не "моргнет" в пустоту, и введенное пользователем название схемы сохранится в поле
            doGet(request, response);
        } catch (SQLException exception) {
            // Если при попытке сделать INSERT база упала, перехватываем ошибку и показываем страницу сбоя
            fail(request, response, exception);
        }
    }
}