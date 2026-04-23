package com.volunteerhub.servlets.auth;

import com.volunteerhub.dao.UserDao;
import com.volunteerhub.model.User;
import com.volunteerhub.util.PasswordUtil;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (SessionUtil.isLogged(req)) { resp.sendRedirect(req.getContextPath() + "/"); return; }
        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (email == null || password == null || email.isBlank() || password.isBlank()) {
            req.setAttribute("error", "Заполните email и пароль");
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
            return;
        }

        Optional<User> found = userDao.findByEmail(email.trim());
        if (found.isEmpty() || !PasswordUtil.verify(password, found.get().getPasswordHash())) {
            req.setAttribute("error", "Неверный email или пароль");
            req.setAttribute("email", email);
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
            return;
        }

        User u = found.get();
        if (u.isBlocked()) {
            req.setAttribute("error", "Аккаунт заблокирован. Обратитесь к администратору.");
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
            return;
        }

        userDao.updateLastLogin(u.getId());
        SessionUtil.login(req, u);
        SessionUtil.flashSuccess(req, "С возвращением, " + (u.getFullName() != null ? u.getFullName() : u.getUsername()) + "!");
        resp.sendRedirect(req.getContextPath() + "/");
    }
}
