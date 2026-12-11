package hotel.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(urlPatterns = "/admin/*")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024,        // 2 Mo par fichier
                 maxRequestSize = 5 * 1024 * 1024)     // 5 Mo pour tout le formulaire
public class FrontController extends HttpServlet {

    private final Map<String, BaseController> routes = Map.of(
            "dashboard", new DashboardController(),
            "demandes", new DemandesController(),
            "chambres", new ChambresController(),
            "notifications", new NotificationsController(),
            "parametres", new ParametresController()
    );

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }

        String[] parts = path.substring(1).split("/");
        BaseController controller = routes.get(parts[0]);
        if (controller == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String action = parts.length > 1 ? parts[1] : "";
        controller.handle(action, req, resp);
    }
}