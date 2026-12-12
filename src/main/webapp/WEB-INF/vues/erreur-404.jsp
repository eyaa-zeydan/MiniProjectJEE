<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titre" value="Page introuvable" scope="request"/>
<%@ include file="/WEB-INF/vues/fragments/entete.jspf" %>

<main class="conteneur section-compacte">
    <div class="etat-vide">
        <span class="etiquette-section">Erreur 404</span>
        <h1>La page demandée est introuvable</h1>
        <p>Le lien que vous avez suivi n'existe plus ou a été déplacé.</p>
        <a href="${pageContext.request.contextPath}/app/accueil" class="bouton bouton-dore">Retour à l'accueil</a>
    </div>
</main>

<%@ include file="/WEB-INF/vues/fragments/pied.jspf" %>
