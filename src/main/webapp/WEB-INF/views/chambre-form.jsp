<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/_header.jsp" %>
<div class="page-head">
  <h1><c:out value="${pageTitle}"/></h1>
</div>

<form method="post" action="${ctx}/admin/chambres/enregistrer" class="panel form">
  <input type="hidden" name="id" value="${chambre.id}">

  <label>Numéro
    <input type="text" name="numero" value="<c:out value='${chambre.numero}'/>" maxlength="10" required>
  </label>

  <label>Type
    <select name="type">
      <c:forEach var="t" items="${types}">
        <option value="${t}" ${chambre.type == t ? 'selected' : ''}>${t}</option>
      </c:forEach>
    </select>
  </label>

  <label>Prix par nuit (MAD)
    <input type="number" name="prix" min="1" step="any" value="${chambre.prix > 0 ? chambre.prix : ''}" required>
  </label>

  <div class="form-actions">
    <button class="btn" type="submit">Enregistrer</button>
    <a class="btn btn-light" href="${ctx}/admin/chambres">Annuler</a>
  </div>
</form>

<%@ include file="/WEB-INF/views/_footer.jsp" %>