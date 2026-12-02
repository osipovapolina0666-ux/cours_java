<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- JSTL библиотеки --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- Подгрузка шапки --%>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="header">
    <h1>Моя полка</h1>
    <a class="btn" href="<c:url value='/products/add'/>">+ Добавить средство</a>
</div>

<div class="filters">
    <%-- Если параметра categoryId в URL нет (фильтр сброшен), добавляем кнопке "Все" CSS-класс active для подсветки --%>
    <a class="tag ${empty param.categoryId ? 'active' : ''}" href="<c:url value='/shelf'/>">Все</a>
    <%-- Цикл для вывода кнопок-фильтров по всем категориям --%>
    <c:forEach var="category" items="${categories}">
        <%-- Генерируем ссылку для фильтра, например /shelf?categoryId=3, и кладем в переменную categoryUrl --%>
        <c:url var="categoryUrl" value="/shelf">
            <c:param name="categoryId" value="${category.id}"/>
        </c:url>
        <%-- Если параметр categoryId из URL совпадает с ID текущей категории (строковое сравнение через '' +=), подсвечиваем кнопку классом active --%>
        <a class="tag ${param.categoryId eq ('' += category.id) ? 'active' : ''}" href="${categoryUrl}">
            <c:out value="${category.name}"/>
        </a>
    </c:forEach>
</div>

<c:choose>
    <%-- Если после фильтрации или изначально список средств на полке пуст --%>
    <c:when test="${empty products}">
        <p class="muted">На полке ничего не найдено.</p>
    </c:when>
    <c:otherwise>
        <div class="grid">
            <%-- Перебираем все средства на полке --%>
            <c:forEach var="product" items="${products}">
                <%-- Если средство закончилось, добавляем класс card-empty (чтобы сделать карточку тусклой) --%>
                <article class="card ${product.finished ? 'card-empty' : ''}">
                    <div class="card-header">
                        <div>
                            <%-- Безопасный вывод названия и бренда --%>
                            <strong class="product-name"><c:out value="${product.name}"/></strong>
                            <span class="muted"><c:out value="${product.brandName}"/></span>
                        </div>
                        <span class="tag"><c:out value="${product.categoryName}"/></span>
                    </div>
                    <div class="ingredients"><strong>Состав:</strong> <c:out value="${product.ingredients}"/></div>
                    <%-- Если банка пуста, action ведет на сервлет "restore", если полна - на "write-off" (списание) --%>
                    <form method="post" action="<c:url value='${product.finished ? "/products/restore" : "/products/write-off"}'/>">
                        <%-- СКРЫТОЕ ПОЛЕ: передает на сервер ID средства, статус которого мы меняем --%>
                        <input type="hidden" name="id" value="${product.id}">
                        <%-- Если мы списали банку, находясь на отфильтрованной полке (param.categoryId не пуст),
                             передаем ID категории на сервер. Сервлет прочитает его и вернет нас на ту же отфильтрованную страницу --%>
                        <c:if test="${not empty param.categoryId}">
                            <input type="hidden" name="categoryId" value="${fn:escapeXml(param.categoryId)}">
                        </c:if>
                        <button class="btn btn-outline btn-block" type="submit">
                            <%-- Динамически меняем текст на кнопке в зависимости от статуса банки --%>
                            <c:choose>
                                <c:when test="${product.finished}">Вернуть на полку</c:when>
                                <c:otherwise>Отметить как закончившееся</c:otherwise>
                            </c:choose>
                        </button>
                    </form>
                </article>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%-- Подгрузка подвала --%>
<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>