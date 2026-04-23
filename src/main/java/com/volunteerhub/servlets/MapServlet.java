package com.volunteerhub.servlets;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.volunteerhub.dao.EventDao;
import com.volunteerhub.dao.ProjectDao;
import com.volunteerhub.model.Event;
import com.volunteerhub.model.Project;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.*;

@WebServlet("/map")
public class MapServlet extends HttpServlet {

    private final ProjectDao projectDao = new ProjectDao();
    private final EventDao eventDao = new EventDao();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Если запросили JSON, отдаём данные. Иначе — HTML.
        String format = req.getParameter("format");
        if ("json".equals(format)) {
            List<Map<String, Object>> markers = new ArrayList<>();
            for (Project p : projectDao.findAll()) {
                if (p.getLatitude() == null || p.getLongitude() == null) continue;
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", p.getId());
                m.put("type", "project");
                m.put("title", p.getTitle());
                m.put("subtitle", p.getOrganizationName());
                m.put("lat", p.getLatitude());
                m.put("lng", p.getLongitude());
                m.put("location", p.getLocationName());
                m.put("progress", p.progressPercent());
                m.put("goal", p.getGoalAmount());
                m.put("collected", p.getCollected());
                m.put("category", p.getCategory());
                m.put("url", req.getContextPath() + "/projects/" + p.getId());
                markers.add(m);
            }
            for (Event e : eventDao.findUpcoming(null)) {
                if (e.getLatitude() == null || e.getLongitude() == null) continue;
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", e.getId());
                m.put("type", "event");
                m.put("title", e.getTitle());
                m.put("subtitle", e.getOrganizationName());
                m.put("lat", e.getLatitude());
                m.put("lng", e.getLongitude());
                m.put("location", e.getLocation());
                m.put("date", e.getEventDate() == null ? null : e.getEventDate().toString());
                m.put("xp", e.getXpReward());
                m.put("url", req.getContextPath() + "/events");
                markers.add(m);
            }
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write(mapper.writeValueAsString(markers));
            return;
        }

        req.getRequestDispatcher("/WEB-INF/views/map/map.jsp").forward(req, resp);
    }
}
