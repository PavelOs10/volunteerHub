package com.volunteerhub.servlets;

import com.volunteerhub.dao.DonationDao;
import com.volunteerhub.dao.ProjectDao;
import com.volunteerhub.model.Project;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Optional;

@WebServlet({"/projects", "/projects/*"})
public class ProjectsServlet extends HttpServlet {

    private final ProjectDao projectDao = new ProjectDao();
    private final DonationDao donationDao = new DonationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            String category = req.getParameter("category");
            String status   = req.getParameter("status");
            req.setAttribute("projects", projectDao.findFiltered(category, status));
            req.setAttribute("filterCategory", category);
            req.setAttribute("filterStatus", status);
            req.getRequestDispatcher("/WEB-INF/views/projects/list.jsp").forward(req, resp);
            return;
        }

        try {
            int id = Integer.parseInt(path.substring(1));
            Optional<Project> p = projectDao.findById(id);
            if (p.isEmpty()) { resp.sendError(404); return; }
            req.setAttribute("project",   p.get());
            req.setAttribute("donations", donationDao.findByProject(id));
            req.getRequestDispatcher("/WEB-INF/views/projects/detail.jsp").forward(req, resp);
        } catch (NumberFormatException nfe) {
            resp.sendError(404);
        }
    }
}
