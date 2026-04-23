package com.volunteerhub.servlets;

import com.volunteerhub.dao.OrganizationDao;
import com.volunteerhub.dao.ProjectDao;
import com.volunteerhub.model.Organization;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Optional;

@WebServlet({"/organizations", "/organizations/*"})
public class OrganizationsServlet extends HttpServlet {

    private final OrganizationDao orgDao = new OrganizationDao();
    private final ProjectDao projectDao = new ProjectDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            req.setAttribute("organizations", orgDao.findAll());
            req.getRequestDispatcher("/WEB-INF/views/organizations/list.jsp").forward(req, resp);
            return;
        }

        try {
            int id = Integer.parseInt(path.substring(1));
            Optional<Organization> o = orgDao.findById(id);
            if (o.isEmpty()) { resp.sendError(404); return; }
            req.setAttribute("org",      o.get());
            req.setAttribute("projects", projectDao.findByOrganization(id));
            req.getRequestDispatcher("/WEB-INF/views/organizations/detail.jsp").forward(req, resp);
        } catch (NumberFormatException nfe) {
            resp.sendError(404);
        }
    }
}
