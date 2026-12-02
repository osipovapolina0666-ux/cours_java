<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Подключение JSTL core (логика) и functions (экранирование) --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- Подгрузка шапки --%>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="header">
    <h1>Новое средство</h1>
    <%-- Безопасная кнопка-ссылка для возврата на полку --%>
    <a class="btn btn-outline" href="<c:url value='/shelf'/>">На полку</a>
</div>

<c:choose>
    <%-- Если хотя бы один из списков (brands или categories) пуст, мы не сможем заполнить форму --%>
    <c:when test="${empty brands or empty categories}">
        <div class="card form-card">
            <p>Сначала добавьте хотя бы один бренд и одну категорию. Списки в форме берутся из базы.</p>
            <div class="actions">
                <%-- Выводим кнопки для перехода в справочники, чтобы пользователь добавил нужные данные --%>
                <a class="btn btn-outline" href="<c:url value='/brands'/>">Бренды</a>
                <a class="btn btn-outline" href="<c:url value='/categories'/>">Категории</a>
            </div>
        </div>
    </c:when>
    <%-- Если и бренды, и категории загрузились успешно, показываем саму форму --%>
    <c:otherwise>
        <div class="card form-card">
            <%-- Форма отправит POST-запрос на сервлет сохранения средства --%>
            <form method="post" action="<c:url value='/products/add'/>">
                <div class="form-group">
                    <label for="name">Название</label>
                    <%-- Сохраняем введенное название при перезагрузке формы с ошибкой --%>
                    <input id="name" name="name" type="text" maxlength="200" required
                           placeholder="Например: Увлажняющий мист"
                           value="${fn:escapeXml(param.name)}">
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label for="brandId">Бренд</label>
                        <select id="brandId" name="brandId" required>
                            <option value="">Выберите...</option>
                            <%-- Запускаем цикл для заполнения выпадающего списка брендов --%>
                            <c:forEach var="brand" items="${brands}">
                                <%-- Тернарный оператор в EL: ('' += brand.id) превращает число в строку для безопасного сравнения с param.brandId.
                                     Если они равны (eq), добавляем атрибут 'selected', чтобы выбранный пункт не сбросился при ошибке формы --%>
                                <option value="${brand.id}" ${param.brandId eq ('' += brand.id) ? 'selected' : ''}>
                                    <c:out value="${brand.name}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="categoryId">Категория</label>
                        <select id="categoryId" name="categoryId" required>
                            <option value="">Выберите...</option>
                            <c:forEach var="category" items="${categories}">
                                <option value="${category.id}" ${param.categoryId eq ('' += category.id) ? 'selected' : ''}>
                                    <c:out value="${category.name}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="form-group">
                    <label for="ingredients">Состав (ингредиенты)</label>
                    <%-- Для textarea введенный текст восстанавливается между тегами, а не в атрибуте value.
                         c:out безопасно выводит param.ingredients --%>
                    <textarea id="ingredients" name="ingredients" rows="5" maxlength="8000" required
                              placeholder="Aqua, Glycerin..."><c:out value="${param.ingredients}"/></textarea>
                </div>
                <button class="btn" type="submit">Сохранить на полку</button>
            </form>
        </div>
    </c:otherwise>
</c:choose>

<%-- Подгрузка подвала --%>
<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>