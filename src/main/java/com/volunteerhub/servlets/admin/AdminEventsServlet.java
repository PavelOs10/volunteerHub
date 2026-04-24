package com.volunteerhub.servlets.admin;

import com.volunteerhub.dao.EventDao;
import com.volunteerhub.dao.OrganizationDao;
import com.volunteerhub.model.Event;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@WebServlet("/admin/events")
public class AdminEventsServlet extends HttpServlet {

    private final EventDao eventDao = new EventDao();
    private final OrganizationDao orgDao = new OrganizationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("events", eventDao.findAll(null));
        req.setAttribute("organizations", orgDao.findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/events.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        try {
            switch (action) {
                case "create" -> {
                    Event e = new Event();
                    fill(e, req);
                    eventDao.create(e);
                    SessionUtil.flashSuccess(req, "Событие добавлено");
                }
                case "update" -> {
                    Event e = new Event();
                    e.setId(Integer.parseInt(req.getParameter("id")));
                    fill(e, req);

                    eventDao.update(e);
                    SessionUtil.flashSuccess(req, "Событие обновлено");
                }
                case "delete" -> {
                    eventDao.delete(Integer.parseInt(req.getParameter("id")));
                    SessionUtil.flashSuccess(req, "Событие удалено");
                }
            }
        } catch (Exception ex) {
            SessionUtil.flashError(req, "Ошибка: " + ex.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/events");
    }

    private void fill(Event e, HttpServletRequest req) {
        String orgIdStr = req.getParameter("organizationId");
        e.setOrganizationId((orgIdStr == null || orgIdStr.isBlank()) ? null : Integer.parseInt(orgIdStr));
        e.setTitle(req.getParameter("title"));
        e.setDescription(req.getParameter("description"));
        e.setLocation(req.getParameter("location"));
        String lat = req.getParameter("latitude");
        String lng = req.getParameter("longitude");
        e.setLatitude(lat == null || lat.isBlank() ? null : new BigDecimal(lat));
        e.setLongitude(lng == null || lng.isBlank() ? null : new BigDecimal(lng));

        String date = req.getParameter("eventDate");

        e.setEventDate(LocalDateTime.parse(date));

        String mp = req.getParameter("maxParticipants");
        e.setMaxParticipants(mp == null || mp.isBlank() ? null : Integer.parseInt(mp));
        String xp = req.getParameter("xpReward");
        e.setXpReward(xp == null || xp.isBlank() ? 50 : Integer.parseInt(xp));
    }
}
