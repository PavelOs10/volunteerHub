package com.volunteerhub.servlets.admin;

import com.volunteerhub.dao.OrganizationDao;
import com.volunteerhub.model.Organization;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/organizations")
public class AdminOrganizationsServlet extends HttpServlet {

    private final OrganizationDao orgDao = new OrganizationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("organizations", orgDao.findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/organizations.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        try {
            switch (action) {
                case "create" -> {
                    Organization o = new Organization();
                    fill(o, req);
                    orgDao.create(o);
                    SessionUtil.flashSuccess(req, "Организация добавлена");
                }
                case "update" -> {
                    Organization o = new Organization();
                    o.setId(Integer.parseInt(req.getParameter("id")));
                    fill(o, req);
                    orgDao.update(o);
                    SessionUtil.flashSuccess(req, "Изменения сохранены");
                }
                case "delete" -> {
                    orgDao.delete(Integer.parseInt(req.getParameter("id")));
                    SessionUtil.flashSuccess(req, "Организация удалена");
                }
            }
        } catch (Exception ex) {
            SessionUtil.flashError(req, "Ошибка: " + ex.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/organizations");
    }

    private void fill(Organization o, HttpServletRequest req) {
        o.setName(req.getParameter("name"));
        o.setDescription(req.getParameter("description"));
        o.setLogoUrl(req.getParameter("logoUrl"));
        o.setWebsite(req.getParameter("website"));
        o.setEmail(req.getParameter("email"));
        o.setPhone(req.getParameter("phone"));
        o.setAddress(req.getParameter("address"));
        o.setCategory(req.getParameter("category"));
        o.setVerified("on".equals(req.getParameter("verified")));
    }
}
