<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/_header.jsp" %>
<div class="page-head">
  <h1><c:out value="${pageTitle}"/></h1>
  <p></p>
</div>

<nav class="tabs">
  <a class="tab ${tab == 'attente' ? 'on' : ''}" href="${ctx}/admin/demandes?tab=attente">En attente <span class="count">${compteurs.attente}</span></a>
  <a class="tab ${tab == 'confirmees' ? 'on' : ''}" href="${ctx}/admin/demandes?tab=confirmees">Confirmées <span class="count">${compteurs.confirmees}</span></a>
  <a class="tab ${tab == 'refusees' ? 'on' : ''}" href="${ctx}/admin/demandes?tab=refusees">Refusées <span class="count">${compteurs.refusees}</span></a>
  <a class="tab ${tab == 'annulees' ? 'on' : ''}" href="${ctx}/admin/demandes?tab=annulees">Annulées <span class="count">${compteurs.annulees}</span></a>
</nav>

<form class="toolbar" method="get" action="${ctx}/admin/demandes">
  <input type="hidden" name="tab" value="${tab}">
  <input type="search" name="q" value="<c:out value='${q}'/>" placeholder="Rechercher un client, une chambre...">
  <button class="btn" type="submit">Rechercher</button>
  <span class="total">Total enregistré : <b>${demandes.size()}</b></span>
</form>

<section class="panel">
  <table>
    <thead>
      <tr>
        <th>Client</th><th>Chambre</th><th>Arrivée</th><th>Départ</th><th>Nuits</th>
        <th>Total</th><th>Demandée le</th><th>Statut</th>
        <c:if test="${tab == 'attente'}"><th>Actions</th></c:if>
      </tr>
    </thead>
    <tbody>
    <c:forEach var="d" items="${demandes}">
      <tr>
        <td>
          <c:out value="${d.clientNom}"/>
          <span class="sub"><c:out value="${d.clientEmail}"/> · <c:out value="${d.clientTelephone}"/></span>
        </td>
        <td>${d.chambreNumero} <span class="sub"><c:out value="${d.chambreType}"/></span></td>
        <td>${d.dateDebut}</td>
        <td>${d.dateFin}</td>
        <td>${d.nuits}</td>
        <td><fmt:formatNumber value="${d.total}" maxFractionDigits="0"/> MAD</td>
        <td>${d.dateDemandeAffichage}</td>
        <td>
          <span class="badge st-${d.statut}">${d.statut.libelle}</span>
          <c:if test="${not empty d.motifRefus}"><span class="sub">Motif : <c:out value="${d.motifRefus}"/></span></c:if>
        </td>
        <c:if test="${tab == 'attente'}">
          <td>
            <div class="row-actions">
              <form method="post" action="${ctx}/admin/demandes/accepter" class="confirmer"
                    data-message="Confirmer cette réservation ?">
                <input type="hidden" name="id" value="${d.id}">
                <input type="hidden" name="tab" value="${tab}">
                <button class="btn btn-sm" type="submit">Accepter</button>
              </form>
              <form method="post" action="${ctx}/admin/demandes/refuser" class="confirmer"
                    data-message="Refuser cette demande ?">
                <input type="hidden" name="id" value="${d.id}">
                <input type="hidden" name="tab" value="${tab}">
                <input type="text" name="motif" placeholder="Motif (facultatif)" maxlength="120">
                <button class="btn btn-sm btn-danger" type="submit">Refuser</button>
              </form>
            </div>
          </td>
        </c:if>
      </tr>
    </c:forEach>
    <c:if test="${empty demandes}">
      <tr><td colspan="9" class="empty">Aucune demande trouvée.</td></tr>
    </c:if>
    </tbody>
  </table>
</section>

<%@ include file="/WEB-INF/views/_footer.jsp" %>