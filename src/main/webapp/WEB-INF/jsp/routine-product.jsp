<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Подключение JSTL core (логика) и functions (экранирование) --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- Подгрузка шапки --%>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="header">
    <h1>
        <%-- Ветвление для заголовка --%>
        <c:choose>
            <%-- Если сервлет передал объект routine (мы перешли по правильной ссылке), выводим его название --%>
            <c:when test="${not empty routine}"><c:out value="${routine.name}"/></c:when>
            <%-- Иначе выводим стандартную заглушку --%>
            <c:otherwise>Схема ухода</c:otherwise>
        </c:choose>
    </h1>
    <%-- Кнопка возврата ко всем схемам --%>
    <a class="btn btn-outline" href="<c:url value='/routines'/>">Ко всем схемам</a>
</div>

<c:choose>
    <%-- если пользователь зашел по ссылке без параметров --%>
    <c:when test="${empty routine}">
        <p class="muted">Откройте схему из списка.</p>
    </c:when>
    <%-- Если с объектом схемы все в порядке --%>
    <c:otherwise>
        <div class="layout">
            <article class="card">
                <div class="card-header">
                    <h2>Шаги</h2>
                    <%-- Выводим время суток схемы (вызовет routine.getTimeOfDay()) --%>
                    <span class="tag"><c:out value="${routine.timeOfDay}"/></span>
                </div>
                <c:choose>
                    <%-- Проверяем, пуст ли список шагов ВНУТРИ этой конкретной схемы (routine.getSteps()) --%>
                    <c:when test="${empty routine.steps}">
                        <p class="muted">В схеме пока нет средств.</p>
                    </c:when>
                    <%-- Если шаги есть, перебираем их циклом --%>
                    <c:otherwise>
                        <c:forEach var="step" items="${routine.steps}">
                            <div class="routine-step">
                                <span>
                                    <%-- Безопасно выводим порядковый номер, название средства и название бренда --%>
                                    <c:out value="${step.stepOrder}"/>.
                                    <c:out value="${step.productName}"/>
                                    <span class="muted">· <c:out value="${step.brandName}"/></span>
                                </span>
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </article>

            <article class="card">
                <h2>Добавить средство</h2>
                <c:choose>
                    <%-- Проверяем, передал ли сервлет список доступных средств --%>
                    <c:when test="${empty products}">
                        <p>На полке нет активных средств. Закончившееся средство в схему не добавляется.</p>
                        <a class="btn btn-outline" href="<c:url value='/products/add'/>">Добавить средство на полку</a>
                    </c:when>
                    <%-- Если активные средства есть, показываем форму добавления --%>
                    <c:otherwise>
                        <%-- POST-запрос на добавление шага в схему --%>
                        <form method="post" action="<c:url value='/routines/products'/>">
                            <%-- СКРЫТОЕ ПОЛЕ: передает на сервер ID текущей схемы, чтобы сервлет знал, куда добавлять средство --%>
                            <input type="hidden" name="routineId" value="${routine.id}">
                            <div class="form-group">
                                <label for="productId">Средство</label>
                                <select id="productId" name="productId" required>
                                    <option value="">Выберите...</option>
                                    <%-- Цикл по доступным средствам для заполнения выпадающего списка --%>
                                    <c:forEach var="product" items="${products}">
                                        <%-- Тернарный оператор: сохраняет выбор пользователя при перезагрузке формы из-за ошибки --%>
                                        <option value="${product.id}" ${param.productId eq ('' += product.id) ? 'selected' : ''}>
                                            <c:out value="${product.name}"/> — <c:out value="${product.brandName}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="stepOrder">Номер шага</label>
                                <%-- Восстанавливаем введенный номер шага при ошибке с помощью param.stepOrder --%>
                                <input id="stepOrder" name="stepOrder" type="number" min="1" max="100" required
                                       value="${fn:escapeXml(param.stepOrder)}">
                            </div>
                            <button class="btn" type="submit">Добавить в схему</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </article>
        </div>
    </c:otherwise>
</c:choose>

<%-- Подгрузка подвала --%>
<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>