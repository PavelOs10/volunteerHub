package com.volunteerhub.servlets.profile;

import com.volunteerhub.dao.*;
import com.volunteerhub.model.*;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private final DonationDao donationDao = new DonationDao();
    private final AchievementDao achDao   = new AchievementDao();
    private final EventDao eventDao       = new EventDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User u = SessionUtil.currentUser(req);
        req.setAttribute("myDonations", donationDao.findByUser(u.getId()));

        List<Achievement> all = achDao.findForUser(u.getId());
        long unlockedCount = all.stream().filter(Achievement::isUnlocked).count();
        req.setAttribute("achievements", all);
        req.setAttribute("unlockedCount", unlockedCount);
        req.setAttribute("totalAchievements", all.size());
        req.setAttribute("myEvents", eventDao.findAll(u.getId()).stream()
                .filter(Event::isCurrentUserJoined).toList());

        req.getRequestDispatcher("/WEB-INF/views/profile/profile.jsp").forward(req, resp);
    }
}
