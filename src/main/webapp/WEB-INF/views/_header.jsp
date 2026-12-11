<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${pageTitle}"/> – Hôtel</title>
  <link rel="stylesheet" href="${ctx}/css/style.css">
  <script src="${ctx}/js/app.js" defer></script>
</head>
<body>
<aside class="sidebar">
  <div class="brand">HÔTEL <span>ATLAS</span></div>

  <div class="menu-title">Menu principal</div>
  <nav>
    <a href="${ctx}/admin/dashboard" class="${active == 'dashboard' ? 'on' : ''}">Dashboard</a>
    <a href="${ctx}/admin/demandes" class="${active == 'demandes' ? 'on' : ''}">Mes demandes
      <span class="pill" data-pending-count ${demandesEnAttente > 0 ? '' : 'hidden'}>${demandesEnAttente}</span>
    </a>
    <a href="${ctx}/admin/chambres" class="${active == 'chambres' ? 'on' : ''}">Chambres</a>
    <a href="${ctx}/admin/parametres" class="${active == 'parametres' ? 'on' : ''}">Paramètres</a>
  </nav>

  <a class="quit" href="${ctx}/">⟵ Quitter l'admin</a>
</aside>

<main class="content">
  <div class="topbar">
    <details class="notif" data-base="${ctx}/admin/notifications">
      <summary class="bell">🔔<i data-notif-dot ${notifCount > 0 ? '' : 'hidden'}></i></summary>
      <div class="notif-panel">
        <div class="notif-head">Notifications</div>

        <c:forEach var="n" items="${notifications}">
          <div class="notif-item">
            <b>Nouvelle demande de réservation</b>
            <span><c:out value="${n.clientNom}"/> · <c:out value="${n.clientTelephone}"/></span>
            <span>Chambre ${n.chambreNumero} (<c:out value="${n.chambreType}"/>) · ${n.dateDebut} → ${n.dateFin} · ${n.nuits} nuit(s)</span>
            <span><fmt:formatNumber value="${n.total}" maxFractionDigits="0"/> MAD</span>
            <small>${n.dateDemandeAffichage}</small>
            <div class="notif-actions">
              <form method="post" action="${ctx}/admin/notifications/accepter" class="confirmer"
                    data-message="Confirmer cette réservation ?">
                <input type="hidden" name="id" value="${n.id}">
                <button class="btn btn-sm" type="submit">Confirmer</button>
              </form>
              <form method="post" action="${ctx}/admin/notifications/refuser" class="confirmer"
                    data-message="Refuser cette demande ?">
                <input type="hidden" name="id" value="${n.id}">
                <button class="btn btn-sm btn-danger" type="submit">Refuser</button>
              </form>
            </div>
          </div>
        </c:forEach>

        <c:if test="${empty notifications}"><div class="notif-empty">Aucune notification.</div></c:if>
        <a class="notif-foot" href="${ctx}/admin/demandes?tab=attente">Voir toutes les demandes</a>
      </div>
    </details>

    <a class="user" href="${ctx}/admin/parametres" title="Mes paramètres">
      <div><b><c:out value="${utilisateurCourant.nom}"/></b><small>${utilisateurCourant.role.libelle}</small></div>
      <c:choose>
        <c:when test="${not empty utilisateurCourant.photo}">
          <img class="avatar avatar-photo" src="${ctx}/photos/${utilisateurCourant.photo}" alt="">
        </c:when>
        <c:otherwise>
          <div class="avatar">${utilisateurCourant.initiale}</div>
        </c:otherwise>
      </c:choose>
    </a>
  </div>

  <c:if test="${not empty sessionScope.flash_msg}">
    <div class="alert ${sessionScope.flash_type == 'error' ? 'alert-error' : 'alert-success'}">
      <c:out value="${sessionScope.flash_msg}"/>
    </div>
    <c:remove var="flash_msg" scope="session"/>
    <c:remove var="flash_type" scope="session"/>
  </c:if>
  <c:if test="${not empty error}">
    <div class="alert alert-error"><c:out value="${error}"/></div>
  </c:if>