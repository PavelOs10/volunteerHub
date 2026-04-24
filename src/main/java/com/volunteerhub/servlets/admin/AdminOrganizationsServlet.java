package com.volunteerhub.servlets.admin;

import com.volunteerhub.dao.OrganizationDao;
import com.volunteerhub.model.Organization;
import com.volunteerhub.util.SessionUtil;
import com.volunteerhub.util.UploadUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/organizations")
@MultipartConfig(
        fileSizeThreshold = 512 * 1024,
        maxFileSize       = 3L * 1024 * 1024,
        maxRequestSize    = 6L * 1024 * 1024
)
public class AdminOrganizationsServlet extends HttpServlet {

    private final OrganizationDao orgDao = new OrganizationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("organizations", orgDao.findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/organizations.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String action = req.getParameter("action");
        try {
            switch (action) {
                case "create" -> {
                    Organization o = new Organization();
                    fill(o, req);
                    handleLogo(o, req, null);
                    orgDao.create(o);
                    SessionUtil.flashSuccess(req, "Организация добавлена");
                }
                case "update" -> {
                    Organization o = new Organization();
                    o.setId(Integer.parseInt(req.getParameter("id")));
                    String oldLogo = orgDao.findById(o.getId()).map(Organization::getLogoUrl).orElse(null);
                    fill(o, req);
                    handleLogo(o, req, oldLogo);
                    orgDao.update(o);
                    SessionUtil.flashSuccess(req, "Изменения сохранены");
                }
                case "delete" -> {
                    int id = Integer.parseInt(req.getParameter("id"));
                    orgDao.findById(id).ifPresent(o -> UploadUtil.deleteIfLocal(o.getLogoUrl()));
                    orgDao.delete(id);
                    SessionUtil.flashSuccess(req, "Организация удалена");
                }
            }
        } catch (Exception ex) {
            SessionUtil.flashError(req, "Ошибка: " + ex.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/organizations");
    }

    private void handleLogo(Organization o, HttpServletRequest req, String oldLogo) throws IOException, ServletException {
        Part part = null;
        try { part = req.getPart("logoFile"); } catch (IllegalStateException ignored) {}

        String uploadedUrl = UploadUtil.save(part, UploadUtil.Kind.LOGO);
        if (uploadedUrl != null) {
            UploadUtil.deleteIfLocal(oldLogo);
            o.setLogoUrl(uploadedUrl);
            return;
        }

        String urlField = req.getParameter("logoUrl");
        if (urlField != null && !urlField.isBlank()) {
            o.setLogoUrl(urlField.trim());
        } else if (oldLogo != null) {

            o.setLogoUrl(oldLogo);
        }
    }

    private void fill(Organization o, HttpServletRequest req) {
        o.setName(req.getParameter("name"));
        o.setDescription(req.getParameter("description"));
        o.setWebsite(req.getParameter("website"));
        o.setEmail(req.getParameter("email"));
        o.setPhone(req.getParameter("phone"));
        o.setAddress(req.getParameter("address"));
        o.setCategory(req.getParameter("category"));
        o.setVerified("on".equals(req.getParameter("verified")));
    }
}
