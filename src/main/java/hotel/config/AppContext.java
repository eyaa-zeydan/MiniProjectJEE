package hotel.config;

import hotel.dao.ChambreDao;
import hotel.dao.ClientDao;
import hotel.dao.ReservationDao;
import hotel.dao.UtilisateurDao;
import hotel.dao.impl.ChambreDaoJdbc;
import hotel.dao.impl.ClientDaoJdbc;
import hotel.dao.impl.ReservationDaoJdbc;
import hotel.dao.impl.UtilisateurDaoJdbc;
import hotel.model.Role;
import hotel.service.ChambreService;
import hotel.service.NotificationService;
import hotel.service.ReservationService;
import hotel.service.UtilisateurService;

import java.nio.file.Path;

public final class AppContext {

    private static final AppContext INSTANCE = new AppContext();

    public final ReservationService reservationService;
    public final ChambreService chambreService;
    public final NotificationService notificationService;
    public final UtilisateurService utilisateurService;

    /** Dossier des photos de profil : hors du projet, pour survivre aux redéploiements du WAR. */
    public final Path dossierPhotos =
            Path.of(System.getProperty("user.home"), "hotel-admin", "photos");

    private AppContext() {
        ChambreDao chambreDao = new ChambreDaoJdbc();
        ClientDao clientDao = new ClientDaoJdbc();
        ReservationDao reservationDao = new ReservationDaoJdbc();
        UtilisateurDao utilisateurDao = new UtilisateurDaoJdbc();

        reservationService = new ReservationService(reservationDao, chambreDao, clientDao);
        chambreService = new ChambreService(chambreDao, reservationDao);
        notificationService = new NotificationService(reservationService);
        utilisateurService = new UtilisateurService(utilisateurDao);

        if (utilisateurService.premierAdminActif().isEmpty()) {
            utilisateurService.creer("Administrateur", "admin@example.com", "+212 000 000 000",
                    "Admin@1234", Role.ADMIN);
        }
    }

    public static AppContext get() {
        return INSTANCE;
    }
}