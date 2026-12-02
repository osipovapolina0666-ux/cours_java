package com.cours.skincare.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/**
 * Без этого фильтра кириллица из POST-формы приходит в неверной кодировке
 * По умолчанию Tomcat использует кодировку ISO-8859-1, которая не понимает русские буквы
 */
public class EncodingFilter implements Filter {
    /**
     * Метод doFilter — это "сердце" любого фильтра. Он вызывается контейнером сервлетов (Tomcat)
     * каждый раз, когда приходит HTTP-запрос, попадающий под маппинг этого фильтра в web.xml
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // Принудительно говорим серверу: "Читай все данные, которые прислал пользователь в форме, в кодировке UTF-8"
        request.setCharacterEncoding("UTF-8");

        // Принудительно говорим серверу: "Отдавай HTML-код браузеру тоже в кодировке UTF-8"
        response.setCharacterEncoding("UTF-8");

        // FilterChain (цепочка фильтров) управляет порядком выполнения.
        // Вызов chain.doFilter означает: "Я свою работу сделал, пропустите запрос дальше".
        chain.doFilter(request, response);
    }
}