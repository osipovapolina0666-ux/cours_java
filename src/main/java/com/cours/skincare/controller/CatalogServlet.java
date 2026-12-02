package com.cours.skincare.controller;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Базовый класс CatalogServlet. Он наследуется от стандартного HttpServlet, чтобы уметь работать с веб-запросами.
 * Абстрактный значит, что мы не можем создать его напрямую (через new),
 * он служит только общим "родителем" для других сервлетов, предоставляя им готовые удобные методы
 */
public abstract class CatalogServlet extends HttpServlet {

    /**
     * Метод для внутреннего перехода (Forward) на JSP-страницу.
     * Forward происходит скрыто внутри сервера: адрес в браузере не меняется, но клиенту отдается HTML-код нужной JSP.
     */
    protected void show(HttpServletRequest request, HttpServletResponse response,
                        String jsp, String activePage, String pageTitle)
            throws ServletException, IOException {
        // Кладем в "коробку" запроса маркер активной страницы (для подсветки меню) и заголовок окна браузера
        request.setAttribute("activePage", activePage);
        request.setAttribute("pageTitle", pageTitle);
        // getRequestDispatcher берет нужный JSP файл из защищенной папки WEB-INF и передает ему управление
        request.getRequestDispatcher("/WEB-INF/jsp/" + jsp).forward(request, response);
    }

    /**
     * Методы для безопасного перенаправления (Redirect) после успешного POST-запроса.
     * Это паттерн Post-Redirect-Get, браузеру дается команда 302: "иди по новому адресу"
     */
    protected void redirectWithMessage(HttpServletRequest request, HttpServletResponse response,
                                       String path, String message) throws IOException {
        redirectWithParam(request, response, path, "msg", message);
    }

    protected void redirectWithError(HttpServletRequest request, HttpServletResponse response,
                                     String path, String message) throws IOException {
        redirectWithParam(request, response, path, "error", message);
    }

    // Если мы были в категории и списали средство, этот метод соберет ссылку /shelf?categoryId=3, чтобы нас вернуло в ту же категорию, а не на общую полку.
    protected String shelfPath(String categoryId) {
        // Регулярное выражение "\\d+" проверяет, что categoryId состоит только из цифр
        if (categoryId != null && categoryId.matches("\\d+")) {
            return "/shelf?categoryId=" + categoryId;
        }
        return "/shelf"; // Если категории не было или там мусор - возвращаем чистый адрес
    }

    /**
     * Глобальный обработчик падений (когда вылетает SQLException)
     */
    protected void fail(HttpServletRequest request, HttpServletResponse response, Exception exception)
            throws ServletException, IOException {
        // Пишем настоящую техническую ошибку в логи сервера Tomcat
        log("Ошибка обработки запроса", exception);
        // А пользователю отдаем красивую понятную заглушку без страшного SQL-кода
        request.setAttribute("error",
                "Не удалось выполнить операцию. Проверьте, что MySQL запущен, база skincare_tracker создана, "
                        + "а логин и пароль в database.properties совпадают с сервером.");
        // Скрыто перенаправляем на страницу ошибки
        request.getRequestDispatcher("/WEB-INF/jsp/error.jsp").forward(request, response);
    }

    // метод для склеивания URL-адреса и текста сообщения.
    private void redirectWithParam(HttpServletRequest request, HttpServletResponse response,
                                   String path, String name, String message) throws IOException {
        // Проверяем, есть ли уже параметры в ссылке (знак '?'). Если есть, следующий клеим через '&'.
        String separator = path.contains("?") ? "&" : "?";
        // Обязательно кодируем русский текст в URL-формат (например, пробел станет %20, а кириллица - %D0...),
        // иначе при передаче через адресную строку браузера текст превратится в кракозябры.
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        // Отправляем команду редиректа браузеру
        response.sendRedirect(request.getContextPath() + path + separator + name + "=" + encoded);
    }
}