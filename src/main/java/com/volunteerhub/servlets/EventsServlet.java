package com.volunteerhub.servlets;

import com.volunteerhub.dao.EventDao;
import com.volunteerhub.dao.UserDao;
import com.volunteerhub.model.Event;
import com.volunteerhub.model.User;
import com.volunteerhub.util.GamificationService;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet({"/events", "/events/*"})
public class EventsServlet extends HttpServlet {

    private final EventDao eventDao = new EventDao();
    private final UserDao userDao = new UserDao();
    private final GamificationService gamification = new GamificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User cu = SessionUtil.currentUser(req);
        Integer uid = cu == null ? null : cu.getId();

        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            req.setAttribute("events", eventDao.findAll(uid));
            req.getRequestDispatcher("/WEB-INF/views/events/list.jsp").forward(req, resp);
        } else {
            resp.sendError(404);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        User u = SessionUtil.currentUser(req);
        if (u == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }

        int eventId = Integer.parseInt(req.getParameter("eventId"));
        Event ev = eventDao.findById(eventId, u.getId()).orElseThrow();

        if ("/join".equals(path)) {
            boolean joined = eventDao.join(eventId, u.getId());
            if (joined) {
                // начисляем XP за участие
                try (Connection c = com.volunteerhub.util.DatabaseManager.getConnection()) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE users SET xp = xp + ? WHERE id = ?")) {
                        ps.setInt(1, ev.getXpReward()); ps.setInt(2, u.getId());
                        ps.executeUpdate();
                    }
                } catch (SQLException e) { throw new RuntimeException(e); }
                User fresh = userDao.findById(u.getId()).orElseThrow();
                var newAch = gamification.recalculate(fresh);
                SessionUtil.refresh(req, userDao.findById(u.getId()).orElse(fresh));
                String msg = "Вы записаны на событие. +" + ev.getXpReward() + " XP";
                if (!newAch.isEmpty()) {
                    msg += ". 🎉 Новое достижение: " + newAch.get(0).getIcon() + " " + newAch.get(0).getTitle();
                }
                SessionUtil.flashSuccess(req, msg);
            } else {
                SessionUtil.flashError(req, "Вы уже записаны на это событие");
            }
        } else if ("/leave".equals(path)) {
            eventDao.leave(eventId, u.getId());
            SessionUtil.flashSuccess(req, "Запись отменена");
        }
        resp.sendRedirect(req.getContextPath() + "/events");
    }
}
