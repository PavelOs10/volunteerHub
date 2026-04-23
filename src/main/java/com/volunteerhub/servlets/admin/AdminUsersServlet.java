package com.volunteerhub.servlets.admin;

import com.volunteerhub.dao.UserDao;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("users", userDao.findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        int id = Integer.parseInt(req.getParameter("userId"));
        if ("block".equals(action))    userDao.setBlocked(id, true);
        if ("unblock".equals(action))  userDao.setBlocked(id, false);
        if ("topup".equals(action)) {
            try {
                java.math.BigDecimal amount = new java.math.BigDecimal(req.getParameter("amount"));
                userDao.topUpBalance(id, amount);
            } catch (Exception ignored) {}
        }
        SessionUtil.flashSuccess(req, "Готово");
        resp.sendRedirect(req.getContextPath() + "/admin/users");
    }
}
