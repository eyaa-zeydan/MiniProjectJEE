package hotel.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class DashboardController extends BaseController {

    @Override
    public void handle(String action, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("stats", ctx.reservationService.statistiques());
        req.setAttribute("arrivees", ctx.reservationService.prochainesArrivees(5));
        render(req, resp, "dashboard", "Tableau de bord", "dashboard");
    }
}