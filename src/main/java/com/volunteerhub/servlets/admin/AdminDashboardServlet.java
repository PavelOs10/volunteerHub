package com.volunteerhub.servlets.admin;

import com.volunteerhub.dao.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin")
public class AdminDashboardServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();
    private final OrganizationDao orgDao = new OrganizationDao();
    private final ProjectDao projectDao = new ProjectDao();
    private final DonationDao donationDao = new DonationDao();
    private final ReviewDao reviewDao = new ReviewDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("statUsers",     userDao.countAll());
        req.setAttribute("statOrgs",      orgDao.countAll());
        req.setAttribute("statProjects",  projectDao.countAll());
        req.setAttribute("statCollected", projectDao.sumCollected());
        req.setAttribute("statDonations", donationDao.sumAll());
        req.setAttribute("statReviews",   reviewDao.findAll().size());
        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
    }
}
