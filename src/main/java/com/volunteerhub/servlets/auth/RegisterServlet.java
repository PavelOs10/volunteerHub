package com.volunteerhub.servlets.auth;

import com.volunteerhub.dao.UserDao;
import com.volunteerhub.model.User;
import com.volunteerhub.util.PasswordUtil;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (SessionUtil.isLogged(req)) { resp.sendRedirect(req.getContextPath() + "/"); return; }
        req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = safe(req.getParameter("username"));
        String email    = safe(req.getParameter("email"));
        String fullName = safe(req.getParameter("fullName"));
        String city     = safe(req.getParameter("city"));
        String password = req.getParameter("password");
        String confirm  = req.getParameter("confirm");

        String error = validate(username, email, password, confirm);
        if (error == null && userDao.findByEmail(email).isPresent()) error = "Этот email уже зарегистрирован";
        if (error == null && userDao.findByUsername(username).isPresent()) error = "Этот логин занят";

        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("username", username);
            req.setAttribute("email", email);
            req.setAttribute("fullName", fullName);
            req.setAttribute("city", city);
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }

        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setFullName(fullName);
        u.setCity(city);
        u.setRole("USER");
        u.setPasswordHash(PasswordUtil.hash(password));
        int id = userDao.create(u);

        User created = userDao.findById(id).orElseThrow();
        // стартовый баланс для демо-режима — 500 ₽
        userDao.topUpBalance(id, new BigDecimal("500"));
        created = userDao.findById(id).orElseThrow();
        SessionUtil.login(req, created);
        SessionUtil.flashSuccess(req, "Добро пожаловать в VolunteerHub! Вам начислено 500 ₽ стартового баланса для демо.");
        resp.sendRedirect(req.getContextPath() + "/");
    }

    private String validate(String username, String email, String password, String confirm) {
        if (username == null || username.length() < 3) return "Логин должен быть от 3 символов";
        if (!username.matches("[a-zA-Z0-9_]+"))        return "Логин может содержать только латинские буквы, цифры и _";
        if (email == null || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) return "Введите корректный email";
        if (password == null || password.length() < 6) return "Пароль должен быть от 6 символов";
        if (!password.equals(confirm))                 return "Пароли не совпадают";
        return null;
    }

    private String safe(String s) { return s == null ? null : s.trim(); }
}
