package com.volunteerhub.servlets.admin;

import com.volunteerhub.dao.ReviewDao;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/reviews")
public class AdminReviewsServlet extends HttpServlet {

    private final ReviewDao reviewDao = new ReviewDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("reviews", reviewDao.findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/reviews.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            switch (action) {
                case "approve" -> { reviewDao.setApproved(id, true);  SessionUtil.flashSuccess(req, "Одобрено"); }
                case "hide"    -> { reviewDao.setApproved(id, false); SessionUtil.flashSuccess(req, "Скрыто"); }
                case "delete"  -> { reviewDao.delete(id);             SessionUtil.flashSuccess(req, "Удалено"); }
            }
        } catch (Exception ex) {
            SessionUtil.flashError(req, "Ошибка: " + ex.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/reviews");
    }
}
