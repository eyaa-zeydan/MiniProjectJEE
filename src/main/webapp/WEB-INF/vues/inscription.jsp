<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titre" value="Inscription" scope="request"/>
<c:set var="pageActive" value="inscription" scope="request"/>
<%@ include file="/WEB-INF/vues/fragments/entete.jspf" %>

<main class="section-auth">
    <div class="carte-auth carte-auth-large">
        <span class="etiquette-section">Nouveau voyageur</span>
        <h1>Créer un compte</h1>
        <p class="sous-titre-auth">Rejoignez l'Hôtel ATLAS pour réserver votre chambre en quelques instants.</p>

        <form method="post" action="${pageContext.request.contextPath}/app/inscription" id="form-inscription" novalidate>
            <div class="grille-2-colonnes">
                <div class="champ-form">
                    <label for="prenom">Prénom</label>
                    <input type="text" id="prenom" name="prenom" value="<c:out value='${prenomSaisi}'/>" required>
                    <span class="message-erreur" id="err-prenom"><c:out value="${erreurs['prenom']}"/></span>
                </div>
                <div class="champ-form">
                    <label for="nom">Nom</label>
                    <input type="text" id="nom" name="nom" value="<c:out value='${nomSaisi}'/>" required>
                    <span class="message-erreur" id="err-nom"><c:out value="${erreurs['nom']}"/></span>
                </div>
            </div>

            <div class="grille-2-colonnes">
                <div class="champ-form">
                    <label for="email">Adresse e-mail</label>
                    <input type="email" id="email" name="email" value="<c:out value='${emailSaisi}'/>" required>
                    <span class="message-erreur" id="err-email"><c:out value="${erreurs['email']}"/></span>
                </div>
                <div class="champ-form">
                    <label for="telephone">Téléphone</label>
                    <input type="tel" id="telephone" name="telephone" value="<c:out value='${telephoneSaisi}'/>"
                           placeholder="06 61 00 00 00" required>
                    <span class="message-erreur" id="err-telephone"><c:out value="${erreurs['telephone']}"/></span>
                </div>
            </div>

            <div class="grille-2-colonnes">
                <div class="champ-form">
                    <label for="motDePasse">Mot de passe (6 caractères min.)</label>
                    <input type="password" id="motDePasse" name="motDePasse" minlength="6" required>
                    <span class="message-erreur" id="err-motDePasse"><c:out value="${erreurs['motDePasse']}"/></span>
                </div>
                <div class="champ-form">
                    <label for="confirmation">Confirmer le mot de passe</label>
                    <input type="password" id="confirmation" name="confirmation" minlength="6" required>
                    <span class="message-erreur" id="err-confirmation"><c:out value="${erreurs['confirmation']}"/></span>
                </div>
            </div>

            <button type="submit" class="bouton bouton-dore bouton-bloc bouton-grand">Créer mon compte</button>
        </form>

        <p class="lien-auth">
            Déjà inscrit ?
            <a href="${pageContext.request.contextPath}/app/connexion">Se connecter</a>
        </p>
    </div>
</main>

<%@ include file="/WEB-INF/vues/fragments/pied.jspf" %>
