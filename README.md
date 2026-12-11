# Hôtel ATLAS — Application Web de Réservation d'Hôtel (JEE / MVC)

Application web complète de gestion et de réservation hôtelière développée en **Java 17 (Servlets, JSP, EL/JSTL, JDBC)** selon une architecture **MVC en couches** avec **Apache Tomcat 10** et **MySQL 8 / MariaDB**.

---

## 1. Prérequis

- **JDK 17**
- **Apache Tomcat 10.0+** (paquetages `jakarta.*`)
- **MySQL 8** ou **MariaDB** (ex. via XAMPP ou MySQL Workbench)
- **Eclipse IDE for Enterprise Java and Web Developers**
- **MySQL Connector/J** (`mysql-connector-j-9.7.0.jar`)

---

## 2. Création et initialisation de la base de données

Dans **MySQL Workbench** (ou en ligne de commande `mysql`), exécuter les deux scripts SQL dans l'ordre :

1. `sql/schema.sql` : crée la base `hotel_atlas`, les 6 tables normalisées (`type_chambre`, `chambre`, `utilisateur`, `service_hotel`, `reservation`, `reservation_service`) et le compte applicatif dédié (`hotel_atlas_app`).
2. `sql/data.sql` : insère les catégories, 10 chambres, 10 utilisateurs, 6 services et 10 réservations de démonstration.

> **Sécurité** : ne jamais utiliser le compte `root` dans l'application. Modifiez le mot de passe d'exemple dans `sql/schema.sql` et `src/main/webapp/META-INF/context.xml` avant toute mise en production.

---

## 3. Configuration de la connexion et de Tomcat

1. Copier `mysql-connector-j-9.7.0.jar` dans le dossier `lib/` de Tomcat (`apache-tomcat-10.0.27/lib/`) afin que le pool de connexions JNDI (`DataSource`) puisse charger le pilote.
2. Vérifier `src/main/webapp/META-INF/context.xml` (`Resource name="jdbc/hotel_atlas"`).
3. Vérifier la présence des bibliothèques JSTL Jakarta dans `src/main/webapp/WEB-INF/lib/`.

---

## 4. Import et lancement dans Eclipse

1. Ouvrir Eclipse sur le workspace `C:\jee\workspace`.
2. **File > Import > Existing Projects into Workspace** -> sélectionner `C:\jee\workspace\hotel-atlas`.
3. Dans la vue **Servers**, clic droit sur **Tomcat v10.0 Server at localhost** > **Add and Remove...** > ajouter `hotel-atlas`.
4. Démarrer le serveur Tomcat puis ouvrir :
   - **http://localhost:8081/hotel-atlas/** (ou port `8080` selon votre `server.xml`).

---

## 5. Comptes de démonstration

| Rôle | E-mail | Mot de passe |
| :--- | :--- | :--- |
| **Administrateur** | `admin@hotelatlas.com` | `admin123` |
| **Client** | `client@test.com` | `client123` |

---

## 6. Architecture & Règles métier

- **Contrôleur frontal** : `FrontServlet` mappé sur `/app/*` + commandes dans `ma.est.hotelatlas.web.commande` + filtre d'autorisation `AuthFiltre` sur `/app/*`.
- **Couches isolées par interfaces** : `dao` (`*Dao` / `*DaoJdbc` avec `PreparedStatement`, `try-with-resources`, transactions) -> `service` (`*Service` / `*ServiceImpl`) -> `web`, assemblées dans `Demarrage`.
- **Vues protégées** : toutes les JSP sont sous `WEB-INF/vues/` avec fragments communs (`entete.jspf`, `pied.jspf`, `menu-admin.jspf`).
- **Règles métier côté serveur** :
  - Aucun chevauchement de dates pour une même chambre (`en_attente` ou `confirmee`).
  - Vérification de la disponibilité de la chambre et du respect de sa capacité maximale.
  - Calcul intégral du prix total côté serveur (nuits × tarif + services choisis en transaction).
  - Interdiction de supprimer une chambre ayant des réservations actives.
