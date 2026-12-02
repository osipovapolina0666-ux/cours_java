<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Подключение JSTL --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- Подгрузка шапки --%>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="header">
    <h1>Схемы ухода</h1>
</div>

<div class="card form-card">
    <h2>Новая схема</h2>
    <%-- Форма для создания схемы --%>
    <form method="post" action="<c:url value='/routines'/>">
        <div class="form-group">
            <label for="name">Название</label>
            <%-- Сохраняем введенное имя при ошибке (param.name) и защищаемся от XSS (fn:escapeXml) --%>
            <input id="name" name="name" type="text" maxlength="150" required
                   placeholder="Например: Осень база"
                   value="${fn:escapeXml(param.name)}">
        </div>
        <div class="form-group">
            <label for="timeOfDay">Время суток</label>
            <select id="timeOfDay" name="timeOfDay" required>
                <option value="">Выберите...</option>
                <%-- Перебираем массив доступных времен суток (Утро, Вечер, Любое) переданный сервлетом --%>
                <c:forEach var="time" items="${timesOfDay}">
                    <%-- Тернарный оператор сравнивает переданный из формы param.timeOfDay с текущим элементом массива time.
                         Если совпадает - добавляем 'selected' --%>
                    <option value="${time}" ${param.timeOfDay eq time ? 'selected' : ''}>
                        <c:out value="${time}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <button class="btn" type="submit">Создать схему</button>
    </form>
</div>

<c:choose>
    <%-- Проверяем, есть ли вообще созданные схемы в базе --%>
    <c:when test="${empty routines}">
        <p class="muted">Схем ухода пока нет.</p>
    </c:when>
    <c:otherwise>
        <div class="grid">
            <%-- ВНЕШНИЙ ЦИКЛ: Перебираем все схемы ухода --%>
            <c:forEach var="routine" items="${routines}">
                <article class="card">
                    <div class="card-header">
                        <%-- Выводим название и время суток текущей схемы --%>
                        <h3><c:out value="${routine.name}"/></h3>
                        <span class="tag"><c:out value="${routine.timeOfDay}"/></span>
                    </div>
                    <c:choose>
                        <%-- Проверяем, пуст ли список шагов в ЭТОЙ конкретной схеме --%>
                        <c:when test="${empty routine.steps}">
                            <p class="muted">В схеме пока нет средств.</p>
                        </c:when>
                        <c:otherwise>
                            <%-- ВНУТРЕННИЙ ЦИКЛ: Перебираем шаги внутри текущей схемы --%>
                            <c:forEach var="step" items="${routine.steps}">
                                <div class="routine-step">
                                    <span>
                                        <%-- Выводим номер шага и название средства --%>
                                        <c:out value="${step.stepOrder}"/>.
                                        <c:out value="${step.productName}"/>
                                    </span>
                                </div>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                    <%-- Тег c:url берет базовый путь и приклеивает к нему параметр (routineId=ID_схемы) --%>
                    <%-- Готовая строка сохраняется в переменную routineUrl --%>
                    <c:url var="routineUrl" value="/routines/products">
                        <c:param name="routineId" value="${routine.id}"/>
                    </c:url>
                    <%-- Используем сгенерированную ссылку в кнопке перехода внутрь схемы --%>
                    <a class="btn btn-outline btn-block" href="${routineUrl}">Добавить средство</a>
                </article>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%-- Подгрузка подвала --%>
<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>