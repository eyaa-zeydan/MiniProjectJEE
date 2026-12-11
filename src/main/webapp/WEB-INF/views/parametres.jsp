<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/_header.jsp" %>

<div class="page-head page-head-row">
  <div>
    <h1><c:out value="${pageTitle}"/></h1>
    <p></p>
  </div>
  <button class="btn" type="submit" form="form-profil">Enregistrer les modifications</button>
</div>

<div class="settings">

  <%-- ===== Colonne de gauche : profil + sécurité ===== --%>
  <div class="settings-col">
    <section class="panel profile">
      <div class="avatar-wrap">
        <c:choose>
          <c:when test="${not empty utilisateurCourant.photo}">
            <img id="apercu-photo" class="avatar-img" src="${ctx}/photos/${utilisateurCourant.photo}" alt="Photo de profil">
            <div class="big" id="avatar-initiale" hidden>${utilisateurCourant.initiale}</div>
          </c:when>
          <c:otherwise>
            <img id="apercu-photo" class="avatar-img" alt="Aperçu de la photo" hidden>
            <div class="big" id="avatar-initiale">${utilisateurCourant.initiale}</div>
          </c:otherwise>
        </c:choose>
        <label class="cam" title="Changer la photo">📷
          <input type="file" name="photo" form="form-profil" accept="image/png, image/jpeg"
                 data-preview="apercu-photo" data-preview-hide="avatar-initiale" hidden>
        </label>
      </div>
      <h3><c:out value="${utilisateurCourant.nom}"/></h3>
      <span class="badge ok">${utilisateurCourant.role.libelle}</span>
    </section>

    <section class="panel">
      <h3 class="panel-sub">🔒 Sécurité</h3>
      <details class="pwd">
        <summary>Changer le mot de passe</summary>
        <form method="post" action="${ctx}/admin/parametres/motdepasse" class="stack">
          <input type="password" name="ancien" placeholder="Mot de passe actuel" autocomplete="current-password" required>
          <input type="password" name="nouveau" placeholder="Nouveau mot de passe (8 caractères min.)" minlength="8" autocomplete="new-password" required>
          <input type="password" name="confirmation" placeholder="Confirmer le nouveau mot de passe" minlength="8" autocomplete="new-password" required>
          <button class="btn btn-sm" type="submit">Mettre à jour</button>
        </form>
      </details>
    </section>
  </div>

  <%-- ===== Colonne de droite : informations générales + préférences ===== --%>
  <div class="settings-col">
    <form id="form-profil" class="panel" method="post" action="${ctx}/admin/parametres/profil"
          enctype="multipart/form-data">
      <h2 class="panel-title">Informations générales</h2>

      <div class="fields">
        <div class="pfield">
          <label for="nom">Nom complet</label>
          <input id="nom" type="text" name="nom" value="<c:out value='${utilisateurCourant.nom}'/>" required>
        </div>
        <div class="pfield">
          <label>Rôle administratif</label>
          <input type="text" value="${utilisateurCourant.role.libelle}" disabled>
        </div>
        <div class="pfield">
          <label for="email">Adresse e-mail (Gmail)</label>
          <input id="email" type="email" name="email" value="<c:out value='${utilisateurCourant.email}'/>" required>
        </div>
        <div class="pfield">
          <label for="telephone">Téléphone de l'hôtel</label>
          <input id="telephone" type="text" name="telephone" value="<c:out value='${utilisateurCourant.telephone}'/>" required>
        </div>
      </div>

      <div class="toggle-row">
        <div>
          <b>Archivage automatique</b>
          <small>Garder les rapports générés pendant 12 mois</small>
        </div>
        <label class="sw">
          <input type="checkbox" name="archivageAuto" ${utilisateurCourant.archivageAuto ? 'checked' : ''}>
          <span></span>
        </label>
      </div>

      <div class="toggle-row">
        <div>
          <b>Notifications système</b>
          <small>Recevoir les alertes de maintenance et mises à jour</small>
        </div>
        <label class="sw">
          <input type="checkbox" name="notificationsSysteme" ${utilisateurCourant.notificationsSysteme ? 'checked' : ''}>
          <span></span>
        </label>
      </div>
    </form>
  </div>
</div>

<%-- ===== Comptes ===== --%>
<section class="panel comptes">
  <div class="panel-head">
    <h2>Comptes</h2>
  </div>

  <table>
    <thead>
      <tr><th>Nom</th><th>E-mail</th><th>Téléphone</th><th>Rôle</th><th>Statut</th><th></th></tr>
    </thead>
    <tbody>
    <c:forEach var="c" items="${comptes}">
      <tr>
        <td>
          <c:out value="${c.nom}"/>
          <c:if test="${c.id == utilisateurCourant.id}"><span class="sub">(vous)</span></c:if>
        </td>
        <td><c:out value="${c.email}"/></td>
        <td><c:out value="${c.telephone}"/></td>
        <td>${c.role.libelle}</td>
        <td><span class="badge ${c.actif ? 'ok' : 'off'}">${c.actif ? 'Actif' : 'Désactivé'}</span></td>
        <td class="actions">
          <c:if test="${c.id != utilisateurCourant.id}">
            <form method="post" action="${ctx}/admin/parametres/basculer" class="confirmer"
                  data-message="${c.actif ? 'Désactiver' : 'Activer'} le compte de ${c.nom} ?">
              <input type="hidden" name="id" value="${c.id}">
              <button class="btn btn-sm btn-light" type="submit">${c.actif ? 'Désactiver' : 'Activer'}</button>
            </form>
          </c:if>
        </td>
      </tr>
    </c:forEach>
    </tbody>
  </table>

  <details class="pwd nouveau-compte">
    <summary>+ Créer un compte</summary>
    <form method="post" action="${ctx}/admin/parametres/compte" class="stack">
      <input type="text" name="nom" placeholder="Nom complet" required>
      <input type="email" name="email" placeholder="Adresse e-mail" required>
      <input type="text" name="telephone" placeholder="Téléphone" required>
      <input type="password" name="motdepasse" placeholder="Mot de passe (8 caractères min.)" minlength="8" autocomplete="new-password" required>
      <select name="role">
        <c:forEach var="r" items="${roles}">
          <option value="${r}">${r.libelle}</option>
        </c:forEach>
      </select>
      <button class="btn btn-sm" type="submit">Créer le compte</button>
    </form>
  </details>
</section>

<%@ include file="/WEB-INF/views/_footer.jsp" %>