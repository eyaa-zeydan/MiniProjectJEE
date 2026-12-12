<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titre" value="Accueil" scope="request"/>
<c:set var="pageActive" value="accueil" scope="request"/>
<%@ include file="/WEB-INF/vues/fragments/entete.jspf" %>

<section class="hero-accueil">
    <div class="hero-voile">
        <div class="conteneur hero-contenu">
            <span class="surtitre">Maison d'hospitalité 5 étoiles</span>
            <h1>Bienvenue à l'Hôtel ATLAS</h1>
            <p class="hero-slogan">L'élégance au cœur de la ville — un refuge de sérénité aux teintes sable, cèdre et lumière dorée.</p>
            <c:choose>
                <c:when test="${empty sessionScope.utilisateur}">
                    <div class="hero-actions">
                        <a href="${pageContext.request.contextPath}/app/inscription" class="bouton bouton-dore bouton-grand">Créer un compte</a>
                        <a href="${pageContext.request.contextPath}/app/connexion" class="bouton bouton-clair bouton-grand">Se connecter</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="carte-session-hero">
                        <p>
                            Ravi de vous retrouver, <strong><c:out value="${sessionScope.utilisateur.nomComplet}"/></strong>
                            (<c:out value="${sessionScope.utilisateur.email}"/> — rôle : <c:out value="${sessionScope.utilisateur.role}"/>).
                        </p>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</section>

<section class="section">
    <div class="conteneur grille-apropos">
        <div class="apropos-texte">
            <span class="etiquette-section">À propos de l'Hôtel ATLAS</span>
            <h2>Une architecture intemporelle dédiée à votre bien-être</h2>
            <p>
                Pensé comme une oasis urbaine raffinée, l'Hôtel ATLAS marie la noblesse des matériaux naturels
                — pierre calcaire, bois de cèdre et tadelakt beige — au confort hôtelier contemporain.
            </p>
            <p>
                Notre équipe vous accueille 24h/24 pour faire de chaque séjour une expérience calme,
                chaleureuse et mémorable au cœur de la ville.
            </p>
            <div class="chiffres-cles">
                <div><strong>5 &#9733;</strong><span>Hospitalité d'exception</span></div>
                <div><strong>24/7</strong><span>Réception &amp; accueil</span></div>
                <div><strong>4,9/5</strong><span>Satisfaction clients</span></div>
            </div>
        </div>
        <div class="apropos-image">
            <img src="https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=950&q=80"
                 alt="Cour et architecture de l'Hôtel ATLAS">
        </div>
    </div>
</section>

<section class="section section-beige-fonce">
    <div class="conteneur">
        <div class="entete-section centre">
            <div>
                <span class="etiquette-section">Témoignages</span>
                <h2>Avis de nos clients</h2>
            </div>
        </div>

        <div class="grille-avis">
            <blockquote class="carte-avis">
                <div class="etoiles">&#9733;&#9733;&#9733;&#9733;&#9733;</div>
                <p>« Un accueil irréprochable et une atmosphère apaisante dès l'entrée. Une maison d'une élégance rare. »</p>
                <footer><strong>Leila Mansouri</strong> — Casablanca</footer>
            </blockquote>
            <blockquote class="carte-avis">
                <div class="etoiles">&#9733;&#9733;&#9733;&#9733;&#9733;</div>
                <p>« Un calme absolu et un personnel attentionné qui en font notre adresse favorite lors de chaque déplacement. »</p>
                <footer><strong>Marc Delacroix</strong> — Lyon</footer>
            </blockquote>
            <blockquote class="carte-avis">
                <div class="etoiles">&#9733;&#9733;&#9733;&#9733;&#9733;</div>
                <p>« Inscription fluide, accueil chaleureux et cadre raffiné. Nous reviendrons avec grand plaisir. »</p>
                <footer><strong>Nabil El Amrani</strong> — Rabat</footer>
            </blockquote>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/vues/fragments/pied.jspf" %>
