package com.volunteerhub.servlets.donate;

import com.volunteerhub.dao.*;
import com.volunteerhub.model.*;
import com.volunteerhub.util.GamificationService;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/donate")
public class DonateServlet extends HttpServlet {

    private final DonationDao donationDao = new DonationDao();
    private final ProjectDao projectDao = new ProjectDao();
    private final UserDao userDao = new UserDao();
    private final GamificationService gamification = new GamificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int projectId = Integer.parseInt(req.getParameter("projectId"));
        Project p = projectDao.findById(projectId).orElseThrow();
        req.setAttribute("project", p);
        req.getRequestDispatcher("/WEB-INF/views/donate.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = SessionUtil.currentUser(req);

        try {
            int projectId = Integer.parseInt(req.getParameter("projectId"));
            BigDecimal amount = new BigDecimal(req.getParameter("amount"));
            if (amount.signum() <= 0) throw new IllegalArgumentException("Сумма должна быть > 0");
            String message = req.getParameter("message");
            boolean anon = "on".equals(req.getParameter("anonymous"));

            int xpEarned = donationDao.createTransactional(user.getId(), projectId, amount, message, anon);

            // перечитать пользователя из БД
            User fresh = userDao.findById(user.getId()).orElseThrow();
            // Пересчёт уровня + разблокировка достижений
            List<Achievement> newAch = gamification.recalculate(fresh);
            // Обновить сессию
            SessionUtil.refresh(req, userDao.findById(user.getId()).orElse(fresh));

            StringBuilder msg = new StringBuilder();
            msg.append("Спасибо! Пожертвование ").append(amount).append(" ₽ оформлено. +")
               .append(xpEarned).append(" XP");
            if (!newAch.isEmpty()) {
                msg.append(". 🎉 Новые достижения: ");
                for (int i = 0; i < newAch.size(); i++) {
                    msg.append(newAch.get(i).getIcon()).append(" ").append(newAch.get(i).getTitle());
                    if (i < newAch.size() - 1) msg.append(", ");
                }
            }
            SessionUtil.flashSuccess(req, msg.toString());
            resp.sendRedirect(req.getContextPath() + "/projects/" + projectId);

        } catch (IllegalStateException ise) {
            SessionUtil.flashError(req, ise.getMessage() + ". Пополните баланс.");
            resp.sendRedirect(req.getContextPath() + "/topup");
        } catch (Exception ex) {
            SessionUtil.flashError(req, "Ошибка: " + ex.getMessage());
            resp.sendRedirect(req.getContextPath() + "/projects");
        }
    }
}
