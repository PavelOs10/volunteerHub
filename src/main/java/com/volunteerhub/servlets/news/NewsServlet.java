package com.volunteerhub.servlets.news;

import com.volunteerhub.dao.NewsDao;
import com.volunteerhub.model.News;
import com.volunteerhub.model.User;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Optional;

@WebServlet({"/news", "/news/*"})
public class NewsServlet extends HttpServlet {

    private final NewsDao newsDao = new NewsDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User cu = SessionUtil.currentUser(req);
        Integer uid = cu == null ? null : cu.getId();

        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            req.setAttribute("news", newsDao.findAll(uid));
            req.getRequestDispatcher("/WEB-INF/views/news/list.jsp").forward(req, resp);
            return;
        }

        try {
            int id = Integer.parseInt(path.substring(1));
            Optional<News> n = newsDao.findById(id, uid);
            if (n.isEmpty()) { resp.sendError(404); return; }
            newsDao.incrementViews(id);
            req.setAttribute("newsItem", n.get());
            req.getRequestDispatcher("/WEB-INF/views/news/detail.jsp").forward(req, resp);
        } catch (NumberFormatException nfe) {
            resp.sendError(404);
        }
    }
}
