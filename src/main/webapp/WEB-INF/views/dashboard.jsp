<%@ include file="/WEB-INF/views/_header.jsp" %>
<div class="page-head"><h1><c:out value="${pageTitle}"/></h1></div>

<section class="cards">
  <div class="card"><div class="num">${stats.chambres}</div><div class="lbl">Chambres</div></div>
  <div class="card"><div class="num">${stats.occupees}</div><div class="lbl">Occupées aujourd'hui</div></div>
  <div class="card"><div class="num">${stats.clients}</div><div class="lbl">Clients</div></div>
  <div class="card"><div class="num">${stats.reservations}</div><div class="lbl">Réservations confirmées</div></div>
  <div class="card"><div class="num"><fmt:formatNumber value="${stats.revenu}" maxFractionDigits="0"/> MAD</div><div class="lbl">Revenu des réservations</div></div>
</section>

<section class="panel">
  <div class="panel-head">
    <h2>Prochaines arrivées</h2>
  </div>
  <table>
    <thead><tr><th>Chambre</th><th>Client</th><th>Arrivée</th><th>Départ</th><th>Nuits</th></tr></thead>
    <tbody>
    <c:forEach var="r" items="${arrivees}">
      <tr>
        <td>${r.chambreNumero}</td>
        <td><c:out value="${r.clientNom}"/></td>
        <td>${r.dateDebut}</td>
        <td>${r.dateFin}</td>
        <td>${r.nuits}</td>
      </tr>
    </c:forEach>
    <c:if test="${empty arrivees}"><tr><td colspan="5" class="empty">Aucune arrivée prévue.</td></tr></c:if>
    </tbody>
  </table>
</section>

<%@ include file="/WEB-INF/views/_footer.jsp" %>