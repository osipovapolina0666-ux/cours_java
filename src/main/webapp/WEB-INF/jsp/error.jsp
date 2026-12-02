<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Подключаем только базовую логику JSTL --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Эта страница самостоятельная, потому что при полной ошибке сервера шапка тоже может упасть --%>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Ошибка — SkinTracker</title>
    <%-- c:url гарантирует, что файл стилей загрузится, даже если ошибка произошла на URL с глубокой вложенностью (например, /products/add/something) --%>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body class="error-page">
    <div class="card form-card">
        <h1>Не получилось открыть страницу</h1>
        <%-- Пытаемся вывести атрибут "error", который передал наш сервлет (например "База данных отключена").
             Если сервлет ничего не передал, сработает атрибут default и выведется "Страница недоступна" --%>
        <p><c:out value="${error}" default="Страница недоступна"/></p>

        <%-- Проверяем, есть ли встроенная системная ошибка сервера Tomcat в области видимости запроса (requestScope).
             Например, Tomcat кладет сюда причину ошибки 404 (страница не найдена) или 500 (код упал). --%>
        <c:if test="${not empty requestScope['javax.servlet.error.message']}">
            <%-- Если ошибка есть, выводим её приглушенным текстом.
                 Квадратные скобки ['...'] обязательны, чтобы EL не воспринял точки в системном имени переменной как вызовы методов Java. --%>
            <p class="muted"><c:out value="${requestScope['javax.servlet.error.message']}"/></p>
        </c:if>

        <%-- Кнопка для возврата на главную рабочую страницу (с абсолютным безопасным путем) --%>
        <a class="btn" href="<c:url value='/shelf'/>">На полку</a>
    </div>
</body>
</html>