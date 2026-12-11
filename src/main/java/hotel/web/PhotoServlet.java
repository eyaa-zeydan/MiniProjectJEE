package hotel.web;

import hotel.config.AppContext;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Envoie les photos de profil enregistrées hors du projet : /photos/xxxxxxxx.png */
@WebServlet("/photos/*")
public class PhotoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String nom = req.getPathInfo() == null ? "" : req.getPathInfo().substring(1);
        if (!nom.matches("[0-9a-f-]{36}\\.(png|jpg)")) {        // refuse ../../ et tout le reste
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Path fichier = AppContext.get().dossierPhotos.resolve(nom);
        if (!Files.exists(fichier)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        resp.setContentType(nom.endsWith(".png") ? "image/png" : "image/jpeg");
        resp.setContentLengthLong(Files.size(fichier));
        Files.copy(fichier, resp.getOutputStream());
    }
}