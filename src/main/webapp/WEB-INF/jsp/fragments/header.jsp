<%-- Устанавливаем кодировку UTF-8, чтобы кириллица во всем документе (и в браузере, и на сервере) отображалась правильно --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Подключаем только базовую библиотеку JSTL (core) с префиксом "c" --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <%-- Значение переменной ${pageTitle} задается в базовом классе CatalogServlet в методе show().
         Например, для брендов туда передается "Бренды", а тег c:out безопасно выводит это слово перед "— SkinTracker" --%>
    <title><c:out value="${pageTitle}"/> — SkinTracker</title>

    <%-- Тег c:url автоматически высчитывает правильный абсолютный путь до файла style.css от корня приложения.
         Это спасает от поломок стилей, если страница открыта по глубокому адресу (например, /routines/products/add) --%>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
<%-- БОКОВОЕ МЕНЮ --%>
<aside class="sidebar">
    <div class="logo">SkinTracker</div>

    <%-- В CatalogServlet в методе show() в request кладется маркер ${activePage} (например, "routines" или "shelf").
         Здесь EL-выражение с тернарным оператором сравнивает этот маркер (eq 'routines').
         Если мы сейчас в разделе схем ухода, ссылке добавится CSS-класс 'active', и она подсветится белым цветом.
         Атрибут href формируется через c:url для надежности ссылок --%>
    <a class="nav-item ${activePage eq 'routines' ? 'active' : ''}" href="<c:url value='/routines'/>">Схемы ухода</a>
    <a class="nav-item ${activePage eq 'shelf' ? 'active' : ''}" href="<c:url value='/shelf'/>">Моя полка</a>
    <a class="nav-item ${activePage eq 'brands' ? 'active' : ''}" href="<c:url value='/brands'/>">Бренды</a>
    <a class="nav-item ${activePage eq 'categories' ? 'active' : ''}" href="<c:url value='/categories'/>">Категории</a>
</aside>

<%-- Этот тег <main> открывается здесь, а закрывается уже внутри файла footer.jsp.
     Всё, что находится между ними на других страницах (формы, списки), попадает внутрь этого контейнера--%>
<main class="main-content">
    <%-- 1. Успешные сообщения (Зеленая плашка) --%>
    <%-- param.msg означает, что мы ищем текст в URL-адресе после знака вопроса (например, ?msg=Бренд добавлен).
         Это срабатывает после успешного Post-Redirect-Get (когда сервлет сделал редирект). --%>
    <c:if test="${not empty param.msg}">
        <div class="alert"><c:out value="${param.msg}"/></div>
    </c:if>

    <%-- 2. Ошибки валидации (Красная плашка из request) --%>
    <%-- Если переменная просто ${error} (без param), значит сервлет положил ее напрямую в "коробку" запроса
         через request.setAttribute("error", ...), когда поймал ValidationException и сделал doGet() для перерисовки формы --%>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <%-- 3. Ошибки после редиректа (Красная плашка из URL) --%>
    <%-- Срабатывает, если сервлет не смог выполнить действие, но при этом сделал редирект
         (например, в методе redirectWithError в WriteOffProductServlet придет ссылка вида ?error=Средство_уже_списано) --%>
    <c:if test="${not empty param.error}">
        <div class="alert alert-error"><c:out value="${param.error}"/></div>
    </c:if>
