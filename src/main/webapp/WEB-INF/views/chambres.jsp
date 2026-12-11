<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/_header.jsp" %>
<div class="page-head">
  <h1><c:out value="${pageTitle}"/></h1>
  <p></p>
</div>

<form class="toolbar" method="get" action="${ctx}/admin/chambres">
  <input type="search" name="q" value="<c:out value='${q}'/>" placeholder="Rechercher une chambre...">
  <select name="etat" data-auto-submit>
    <option value="" ${etat == '' ? 'selected' : ''}>Tous les statuts</option>
    <option value="DISPONIBLE" ${etat == 'DISPONIBLE' ? 'selected' : ''}>Disponible</option>
    <option value="OCCUPEE" ${etat == 'OCCUPEE' ? 'selected' : ''}>Occupée</option>
    <option value="DESACTIVEE" ${etat == 'DESACTIVEE' ? 'selected' : ''}>Désactivée</option>
  </select>
  <a class="btn" href="${ctx}/admin/chambres/nouveau">+ Ajouter une chambre</a>
</form>

<div class="grid">
  <c:forEach var="c" items="${chambres}">
    <article class="room ${c.etat == 'DESACTIVEE' ? 'inactive' : ''}">
      <div class="room-top">
        <span class="badge st-${c.etat}">${c.etatLibelle}</span>
      </div>
      <h3>Chambre ${c.numero}</h3>
      <div class="room-box">
        <span><c:out value="${c.type}"/></span>
        <span><fmt:formatNumber value="${c.prix}" maxFractionDigits="0"/> MAD / nuit</span>
      </div>
      <div class="room-actions">
        <a class="btn btn-sm btn-light" href="${ctx}/admin/chambres/modifier?id=${c.id}">Modifier</a>

        <form method="post" action="${ctx}/admin/chambres/basculer" class="confirmer"
              data-message="${c.active ? 'Désactiver' : 'Activer'} la chambre ${c.numero} ?">
          <input type="hidden" name="id" value="${c.id}">
          <button class="btn btn-sm btn-light" type="submit">${c.active ? 'Désactiver' : 'Activer'}</button>
        </form>

        <form method="post" action="${ctx}/admin/chambres/supprimer" class="confirmer"
              data-message="Supprimer définitivement la chambre ${c.numero} ?">
          <input type="hidden" name="id" value="${c.id}">
          <button class="btn btn-sm btn-danger" type="submit">Supprimer</button>
        </form>
      </div>
    </article>
  </c:forEach>
</div>
<c:if test="${empty chambres}"><p class="empty">Aucune chambre trouvée.</p></c:if>

<%@ include file="/WEB-INF/views/_footer.jsp" %>