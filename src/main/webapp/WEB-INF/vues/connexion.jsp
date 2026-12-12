<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titre" value="Connexion" scope="request"/>
<c:set var="pageActive" value="connexion" scope="request"/>
<%@ include file="/WEB-INF/vues/fragments/entete.jspf" %>

<main class="section-auth">
    <div class="carte-auth">
        <span class="etiquette-section">Espace membre</span>
        <h1>Connexion</h1>
        <p class="sous-titre-auth">Accédez à vos réservations et préparez votre prochain séjour à l'Hôtel ATLAS.</p>

        <form method="post" action="${pageContext.request.contextPath}/app/connexion" id="form-connexion" novalidate>
            <div class="champ-form">
                <label for="email">Adresse e-mail</label>
                <input type="email" id="email" name="email" value="<c:out value='${emailSaisi}'/>"
                       placeholder="exemple@domaine.com" required>
                <span class="message-erreur" id="err-email"><c:out value="${erreurs['email']}"/></span>
            </div>

            <div class="champ-form">
                <label for="motDePasse">Mot de passe</label>
                <input type="password" id="motDePasse" name="motDePasse" placeholder="Votre mot de passe" required>
                <span class="message-erreur" id="err-motDePasse"><c:out value="${erreurs['motDePasse']}"/></span>
            </div>

            <button type="submit" class="bouton bouton-dore bouton-bloc bouton-grand">Se connecter</button>
        </form>

        <p class="lien-auth">
            Pas encore de compte ?
            <a href="${pageContext.request.contextPath}/app/inscription">Créer un compte client</a>
        </p>

    </div>
</main>

<%@ include file="/WEB-INF/vues/fragments/pied.jspf" %>
