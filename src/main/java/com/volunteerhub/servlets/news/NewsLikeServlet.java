package com.volunteerhub.servlets.news;

import com.volunteerhub.dao.NewsDao;
import com.volunteerhub.model.User;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/news/like")
public class NewsLikeServlet extends HttpServlet {

    private final NewsDao newsDao = new NewsDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = SessionUtil.currentUser(req);
        try {
            int newsId = Integer.parseInt(req.getParameter("newsId"));
            int[] res = newsDao.toggleLike(newsId, u.getId());
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().printf("{\"liked\":%d,\"count\":%d}", res[0], res[1]);
        } catch (Exception ex) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"" + ex.getMessage() + "\"}");
        }
    }
}
