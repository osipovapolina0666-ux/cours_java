<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Подключаем библиотеку тегов c (core) для логики: if, choose, forEach --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Подключаем библиотеку тегов fn (functions) для работы со строками, экранирования --%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="header">
    <h1>Категории</h1>
</div>

<div class="card form-card">
    <h2>Новая категория</h2>
    <%-- c:url создает надежную ссылку на сервлет категорий, независимо от того, где запущен сервер --%>
    <form method="post" action="<c:url value='/categories'/>">
        <div class="form-group">
            <label for="name">Название</label>
            <%-- Если сервлет вернул форму из-за ошибки (например, такое имя уже есть),
                 param.name подставит старое значение обратно, а escapeXml не даст выполнить вредоносный код --%>
            <input id="name" name="name" type="text" maxlength="100" required value="${fn:escapeXml(param.name)}">
        </div>
        <button class="btn" type="submit">Добавить категорию</button>
    </form>
</div>

<c:choose>
    <%-- Если сервлет передал пустой список categories --%>
    <c:when test="${empty categories}">
        <p class="muted">Справочник категорий пуст.</p>
    </c:when>
    <%-- Если в списке categories есть хотя бы один элемент --%>
    <c:otherwise>
        <ul class="name-list">
            <%-- Цикл по коллекции categories. Внутри цикла к текущему элементу обращаемся через category --%>
            <c:forEach var="category" items="${categories}">
                <%-- c:out защищает от HTML-инъекций, выводя свойство name объекта category --%>
                <li><c:out value="${category.name}"/></li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>

<%-- подвал страницы --%>
<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>