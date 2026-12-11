<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titre" value="Erreur technique" scope="request"/>
<%@ include file="/WEB-INF/vues/fragments/entete.jspf" %>

<main class="conteneur section-compacte">
    <div class="etat-vide">
        <span class="etiquette-section">Erreur 500</span>
        <h1>Une erreur inattendue est survenue</h1>
        <p>Nos équipes techniques ont été notifiées. Veuillez réessayer dans quelques instants.</p>
        <a href="${pageContext.request.contextPath}/app/accueil" class="bouton bouton-dore">Retour à l'accueil</a>
    </div>
</main>

<%@ include file="/WEB-INF/vues/fragments/pied.jspf" %>
