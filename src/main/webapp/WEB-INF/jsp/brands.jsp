<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Подключаем базовую библиотеку JSTL (циклы, условия) и назначаем ей префикс 'c' --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Подключаем библиотеку строковых функций JSTL и назначаем ей префикс 'fn' --%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- шапка сайта и навигационное меню --%>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="header">
    <h1>Бренды</h1>
</div>

<div class="card form-card">
    <h2>Новый бренд</h2>
    <%-- Форма отправляет POST-запрос. c:url автоматически строит правильный абсолютный путь до сервлета /brands --%>
    <form method="post" action="<c:url value='/brands'/>">
        <div class="form-group">
            <label for="name">Название</label>
            <%-- param.name достает введенный пользователем текст при перезагрузке формы с ошибкой.
                 fn:escapeXml обезвреживает спецсимволы (превращает < в &lt;) --%>
            <input id="name" name="name" type="text" maxlength="100" required value="${fn:escapeXml(param.name)}">
        </div>
        <button class="btn" type="submit">Добавить бренд</button>
    </form>
</div>

<c:choose>
    <%-- Проверяем, пустой ли список brands, который передал сервлет в request --%>
    <c:when test="${empty brands}">
        <p class="muted">Справочник брендов пуст.</p>
    </c:when>
    <%-- else, если список брендов не пустой --%>
    <c:otherwise>
        <ul class="name-list">
            <%-- Запускаем цикл по списку brands, на каждом шаге кладем объект в переменную brand --%>
            <c:forEach var="brand" items="${brands}">
                <%-- Выводим пункт списка. c:out безопасно выводит текст. ${brand.name} вызывает метод getName() у объекта --%>
                <li><c:out value="${brand.name}"/></li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>

<%-- подвал сайта --%>
<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>