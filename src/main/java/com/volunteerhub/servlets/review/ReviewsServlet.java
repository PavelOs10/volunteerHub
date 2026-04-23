package com.volunteerhub.servlets.review;

import com.volunteerhub.dao.ReviewDao;
import com.volunteerhub.dao.UserDao;
import com.volunteerhub.model.Review;
import com.volunteerhub.model.User;
import com.volunteerhub.util.GamificationService;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet({"/reviews", "/reviews/create"})
public class ReviewsServlet extends HttpServlet {

    private final ReviewDao reviewDao = new ReviewDao();
    private final UserDao userDao = new UserDao();
    private final GamificationService gamification = new GamificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("reviews", reviewDao.findAllApproved());
        req.setAttribute("averageRating", reviewDao.averageRating());
        req.getRequestDispatcher("/WEB-INF/views/reviews/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = SessionUtil.currentUser(req);
        if (u == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }

        try {
            Review r = new Review();
            r.setUserId(u.getId());
            r.setRating(Integer.parseInt(req.getParameter("rating")));
            r.setContent(req.getParameter("content").trim());
            if (r.getRating() < 1 || r.getRating() > 5) throw new IllegalArgumentException("Оценка 1–5");
            if (r.getContent().length() < 5) throw new IllegalArgumentException("Отзыв слишком короткий");

            reviewDao.create(r);
            User fresh = userDao.findById(u.getId()).orElseThrow();
            var newAch = gamification.recalculate(fresh);
            SessionUtil.refresh(req, userDao.findById(u.getId()).orElse(fresh));
            StringBuilder msg = new StringBuilder("Спасибо за отзыв!");
            if (!newAch.isEmpty()) msg.append(" 🎉 Достижение: ")
                    .append(newAch.get(0).getIcon()).append(" ").append(newAch.get(0).getTitle());
            SessionUtil.flashSuccess(req, msg.toString());
        } catch (Exception ex) {
            SessionUtil.flashError(req, "Ошибка: " + ex.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/reviews");
    }
}
