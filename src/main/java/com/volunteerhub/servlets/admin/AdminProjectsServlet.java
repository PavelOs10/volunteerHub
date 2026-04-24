package com.volunteerhub.servlets.admin;

import com.volunteerhub.dao.OrganizationDao;
import com.volunteerhub.dao.ProjectDao;
import com.volunteerhub.model.Project;
import com.volunteerhub.util.SessionUtil;
import com.volunteerhub.util.UploadUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

@WebServlet("/admin/projects")
@MultipartConfig(
        fileSizeThreshold = 512 * 1024,
        maxFileSize       = 5L * 1024 * 1024,
        maxRequestSize    = 8L * 1024 * 1024
)
public class AdminProjectsServlet extends HttpServlet {

    private final ProjectDao projectDao = new ProjectDao();
    private final OrganizationDao orgDao = new OrganizationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("projects", projectDao.findAll());
        req.setAttribute("organizations", orgDao.findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/projects.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String action = req.getParameter("action");
        try {
            switch (action) {
                case "create" -> {
                    Project p = new Project();
                    fill(p, req);
                    handleCover(p, req, null);
                    projectDao.create(p);
                    SessionUtil.flashSuccess(req, "Проект добавлен");
                }
                case "update" -> {
                    Project p = projectDao.findById(Integer.parseInt(req.getParameter("id"))).orElseThrow();
                    String oldCover = p.getImageUrl();
                    fill(p, req);
                    handleCover(p, req, oldCover);
                    projectDao.update(p);
                    SessionUtil.flashSuccess(req, "Проект обновлён");
                }
                case "delete" -> {
                    int id = Integer.parseInt(req.getParameter("id"));
                    projectDao.findById(id).ifPresent(p -> UploadUtil.deleteIfLocal(p.getImageUrl()));
                    projectDao.delete(id);
                    SessionUtil.flashSuccess(req, "Проект удалён");
                }
            }
        } catch (Exception ex) {
            SessionUtil.flashError(req, "Ошибка: " + ex.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/projects");
    }

    private void handleCover(Project p, HttpServletRequest req, String oldCover) throws IOException, ServletException {
        Part part = null;
        try { part = req.getPart("coverFile"); } catch (IllegalStateException ignored) {}

        String uploadedUrl = UploadUtil.save(part, UploadUtil.Kind.COVER);
        if (uploadedUrl != null) {
            UploadUtil.deleteIfLocal(oldCover);
            p.setImageUrl(uploadedUrl);
            return;
        }
        String urlField = req.getParameter("imageUrl");
        if (urlField != null && !urlField.isBlank()) {
            p.setImageUrl(urlField.trim());
        } else if (oldCover != null) {
            p.setImageUrl(oldCover);
        }
    }

    private void fill(Project p, HttpServletRequest req) {
        p.setOrganizationId(Integer.parseInt(req.getParameter("organizationId")));
        p.setTitle(req.getParameter("title"));
        p.setShortDesc(req.getParameter("shortDesc"));
        p.setFullDesc(req.getParameter("fullDesc"));
        p.setCategory(req.getParameter("category"));
        String goal = req.getParameter("goalAmount");
        p.setGoalAmount(goal == null || goal.isBlank() ? BigDecimal.ZERO : new BigDecimal(goal));
        String lat = req.getParameter("latitude");
        String lng = req.getParameter("longitude");
        p.setLatitude(lat == null || lat.isBlank() ? null : new BigDecimal(lat));
        p.setLongitude(lng == null || lng.isBlank() ? null : new BigDecimal(lng));
        p.setLocationName(req.getParameter("locationName"));
        p.setStatus(req.getParameter("status"));
        String dl = req.getParameter("deadline");
        p.setDeadline(dl == null || dl.isBlank() ? null : LocalDate.parse(dl));
    }
}
