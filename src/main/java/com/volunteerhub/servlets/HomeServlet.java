package com.volunteerhub.servlets;

import com.volunteerhub.dao.*;
import com.volunteerhub.model.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet({"/", "/index"})
public class HomeServlet extends HttpServlet {

    private final ProjectDao projectDao = new ProjectDao();
    private final DonationDao donationDao = new DonationDao();
    private final UserDao userDao = new UserDao();
    private final OrganizationDao orgDao = new OrganizationDao();
    private final EventDao eventDao = new EventDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Топ-3 активных проекта для главной
        List<Project> topProjects = projectDao.findFiltered(null, "ACTIVE");
        if (topProjects.size() > 3) topProjects = topProjects.subList(0, 3);

        // Статистика для счётчиков
        req.setAttribute("statUsers",    userDao.countAll());
        req.setAttribute("statOrgs",     orgDao.countAll());
        req.setAttribute("statProjects", projectDao.countAll());
        BigDecimal collected = projectDao.sumCollected();
        req.setAttribute("statCollected", collected == null ? BigDecimal.ZERO : collected);

        req.setAttribute("topProjects",   topProjects);
        req.setAttribute("topVolunteers", userDao.topByXp(5));
        req.setAttribute("upcomingEvents",
                eventDao.findUpcoming(null).stream().limit(3).toList());

        req.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(req, resp);
    }
}
