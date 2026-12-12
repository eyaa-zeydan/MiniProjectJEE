<<<<<<< HEAD
// Confirmation avant les actions sensibles : <form class="confirmer" data-message="...">
document.querySelectorAll("form.confirmer").forEach(function (f) {
    f.addEventListener("submit", function (e) {
        if (!confirm(f.dataset.message)) {
            e.preventDefault();
        }
    });
});

// Filtre qui s'applique dès qu'on change la valeur : <select data-auto-submit>
document.querySelectorAll("select[data-auto-submit]").forEach(function (s) {
    s.addEventListener("change", function () {
        s.form.submit();
    });
});

// Aperçu d'une image choisie, avant l'envoi :
// <input type="file" data-preview="id-de-l-img" data-preview-hide="id-de-l-element-a-cacher">
document.querySelectorAll("input[type=file][data-preview]").forEach(function (champ) {
    champ.addEventListener("change", function () {
        var fichier = champ.files[0];
        var img = document.getElementById(champ.dataset.preview);
        var aCacher = champ.dataset.previewHide ? document.getElementById(champ.dataset.previewHide) : null;
        if (!fichier || !img) return;
        if (fichier.size > 2 * 1024 * 1024) {
            alert("Image trop lourde : 2 Mo maximum.");
            champ.value = "";                                  // annule le choix
            return;
        }
        img.src = URL.createObjectURL(fichier);                // aperçu local : rien n'est encore envoyé
        img.hidden = false;
        if (aCacher) aCacher.hidden = true;
    });
});

// Notifications (cloche)
(function () {
    var notif = document.querySelector("details.notif");
    if (!notif) return;
    var base = notif.dataset.base;

    function maj(data) {
        document.querySelectorAll("[data-notif-dot]").forEach(function (el) {
            el.hidden = data.nonLues === 0;
        });
        document.querySelectorAll("[data-pending-count]").forEach(function (el) {
            el.textContent = data.enAttente;
            el.hidden = data.enAttente === 0;
        });
    }

    // Rafraîchit la pastille et le badge toutes les 15 secondes
    setInterval(function () {
        fetch(base + "/compteur", { headers: { "Accept": "application/json" } })
            .then(function (r) { return r.ok ? r.json() : null; })
            .then(function (d) { if (d) maj(d); })
            .catch(function () { /* serveur indisponible : on réessaie au prochain tour */ });
    }, 15000);

    // Quand on ouvre la cloche : la pastille rouge disparaît
    notif.addEventListener("toggle", function () {
        if (notif.open) {
            document.querySelectorAll("[data-notif-dot]").forEach(function (el) { el.hidden = true; });
            fetch(base + "/vue", { method: "POST" }).catch(function () {});
        }
    });

    // Ferme le panneau quand on clique en dehors
    document.addEventListener("click", function (e) {
        if (!notif.contains(e.target)) notif.removeAttribute("open");
    });
})();
=======
/* ==========================================================================
   HÔTEL ATLAS — Script JavaScript côté client (écrit à la main, UTF-8)
   Aucune expression EL ici : les valeurs viennent du DOM et des attributs data-*.
   ========================================================================== */

(function () {
    "use strict";

    // 1. Menu mobile
    var boutonMenu = document.getElementById("bouton-menu");
    var nav = document.getElementById("navigation-principale");
    if (boutonMenu && nav) {
        boutonMenu.addEventListener("click", function () {
            nav.classList.toggle("ouverte");
        });
    }

    // 2. Confirmation avant suppression ou annulation
    document.querySelectorAll("form.confirmer").forEach(function (formulaire) {
        formulaire.addEventListener("submit", function (event) {
            var message = formulaire.dataset.message || "Confirmer cette action ?";
            if (!window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    // 3. Validation formulaire de connexion
    var formConnexion = document.getElementById("form-connexion");
    if (formConnexion) {
        formConnexion.addEventListener("submit", function (event) {
            var email = document.getElementById("email").value.trim();
            var mdp = document.getElementById("motDePasse").value;
            var valide = true;

            valide = afficherErreur("err-email",
                /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) ? "" : "Veuillez saisir une adresse e-mail valide.") && valide;
            valide = afficherErreur("err-motDePasse",
                mdp.length > 0 ? "" : "Le mot de passe est obligatoire.") && valide;

            if (!valide) {
                event.preventDefault();
            }
        });
    }

    // 4. Validation formulaire d'inscription
    var formInscription = document.getElementById("form-inscription");
    if (formInscription) {
        formInscription.addEventListener("submit", function (event) {
            var prenom = document.getElementById("prenom").value.trim();
            var nom = document.getElementById("nom").value.trim();
            var email = document.getElementById("email").value.trim();
            var telephone = document.getElementById("telephone").value.trim();
            var mdp = document.getElementById("motDePasse").value;
            var confirmation = document.getElementById("confirmation").value;
            var valide = true;

            valide = afficherErreur("err-prenom", prenom.length >= 2 ? "" : "Le prénom doit contenir au moins 2 caractères.") && valide;
            valide = afficherErreur("err-nom", nom.length >= 2 ? "" : "Le nom doit contenir au moins 2 caractères.") && valide;
            valide = afficherErreur("err-email", /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) ? "" : "Adresse e-mail invalide.") && valide;
            valide = afficherErreur("err-telephone", telephone.length >= 8 ? "" : "Numéro de téléphone invalide.") && valide;
            valide = afficherErreur("err-motDePasse", mdp.length >= 6 ? "" : "6 caractères minimum requis.") && valide;
            valide = afficherErreur("err-confirmation", mdp === confirmation ? "" : "Les mots de passe ne correspondent pas.") && valide;

            if (!valide) {
                event.preventDefault();
            }
        });
    }

    // 5. Calcul automatique du prix et validation du formulaire de réservation
    var formReservation = document.getElementById("form-reservation");
    if (formReservation) {
        var selectChambre = document.getElementById("chambreId");
        var inputArrivee = document.getElementById("dateArrivee");
        var inputDepart = document.getElementById("dateDepart");
        var inputNbPers = document.getElementById("nbPersonnes");
        var casesServices = document.querySelectorAll(".case-option-service");

        var elNuits = document.getElementById("resume-nuits");
        var elChambre = document.getElementById("resume-chambre");
        var elServices = document.getElementById("resume-services");
        var elTotal = document.getElementById("resume-total");

        function calculerResume() {
            var option = selectChambre.options[selectChambre.selectedIndex];
            var prixNuit = option ? parseFloat(option.dataset.prix || "0") : 0;

            var nuits = 0;
            if (inputArrivee.value && inputDepart.value) {
                var d1 = new Date(inputArrivee.value + "T00:00:00");
                var d2 = new Date(inputDepart.value + "T00:00:00");
                var diff = Math.round((d2.getTime() - d1.getTime()) / (1000 * 60 * 60 * 24));
                if (diff > 0) {
                    nuits = diff;
                }
            }

            var totalServices = 0;
            casesServices.forEach(function (cb) {
                if (cb.checked) {
                    totalServices += parseFloat(cb.dataset.prix || "0");
                }
            });

            var totalChambre = nuits * prixNuit;
            var total = totalChambre + totalServices;

            elNuits.textContent = nuits > 0 ? nuits + " nuit(s)" : "-";
            elChambre.textContent = formaterMontant(totalChambre);
            elServices.textContent = formaterMontant(totalServices);
            elTotal.textContent = formaterMontant(total);
        }

        selectChambre.addEventListener("change", calculerResume);
        inputArrivee.addEventListener("change", calculerResume);
        inputDepart.addEventListener("change", calculerResume);
        casesServices.forEach(function (cb) {
            cb.addEventListener("change", calculerResume);
        });
        calculerResume();

        formReservation.addEventListener("submit", function (event) {
            var option = selectChambre.options[selectChambre.selectedIndex];
            var capaciteMax = option ? parseInt(option.dataset.capacite || "0", 10) : 0;
            var nbPers = parseInt(inputNbPers.value || "0", 10);
            var valide = true;

            valide = afficherErreur("err-chambreId", selectChambre.value ? "" : "Veuillez choisir une chambre.") && valide;
            valide = afficherErreur("err-dateArrivee", inputArrivee.value ? "" : "Date d'arrivée requise.") && valide;

            var datesOk = inputArrivee.value && inputDepart.value && inputDepart.value > inputArrivee.value;
            valide = afficherErreur("err-dateDepart", datesOk ? "" : "La date de départ doit être postérieure à l'arrivée.") && valide;

            var capaciteMsg = "";
            if (nbPers < 1) {
                capaciteMsg = "Au moins 1 personne requise.";
            } else if (capaciteMax > 0 && nbPers > capaciteMax) {
                capaciteMsg = "Capacité maximale de cette chambre : " + capaciteMax + " personne(s).";
            }
            valide = afficherErreur("err-nbPersonnes", capaciteMsg) && valide;

            if (!valide) {
                event.preventDefault();
            }
        });
    }

    function afficherErreur(idElement, message) {
        var el = document.getElementById(idElement);
        if (el) {
            el.textContent = message;
        }
        return message === "";
    }

    function formaterMontant(valeur) {
        return Math.round(valeur).toLocaleString("fr-FR") + " MAD";
    }
})();
>>>>>>> 74ed1ee424c9d7036122f349f5dda94da1cc3f6f
