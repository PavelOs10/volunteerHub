package com.volunteerhub.servlets.profile;

import com.volunteerhub.dao.UserDao;
import com.volunteerhub.model.User;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;

/** Имитация пополнения баланса (без реальной оплаты). */
@WebServlet("/topup")
public class TopUpBalanceServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException,
            jakarta.servlet.ServletException {
        req.getRequestDispatcher("/WEB-INF/views/profile/topup.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = SessionUtil.currentUser(req);
        try {
            BigDecimal amount = new BigDecimal(req.getParameter("amount"));
            if (amount.signum() <= 0 || amount.compareTo(new BigDecimal("100000")) > 0) {
                throw new IllegalArgumentException("Сумма должна быть от 1 до 100 000 ₽");
            }
            userDao.topUpBalance(u.getId(), amount);
            SessionUtil.refresh(req, userDao.findById(u.getId()).orElse(u));
            SessionUtil.flashSuccess(req, "Баланс пополнен на " + amount + " ₽ (демо-режим)");
        } catch (Exception ex) {
            SessionUtil.flashError(req, "Ошибка: " + ex.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/profile");
    }
}
