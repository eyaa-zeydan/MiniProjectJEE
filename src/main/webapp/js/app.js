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