package com.volunteerhub.servlets.forum;

import com.volunteerhub.dao.ForumDao;
import com.volunteerhub.model.ForumReply;
import com.volunteerhub.model.ForumTopic;
import com.volunteerhub.model.User;
import com.volunteerhub.util.GamificationService;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Optional;

@WebServlet({"/forum", "/forum/*"})
public class ForumServlet extends HttpServlet {

    private final ForumDao forumDao = new ForumDao();
    private final GamificationService gamification = new GamificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            req.setAttribute("topics", forumDao.findTopics());
            req.getRequestDispatcher("/WEB-INF/views/forum/list.jsp").forward(req, resp);
            return;
        }
        if (path.equals("/create")) {
            if (!SessionUtil.isLogged(req)) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
            req.getRequestDispatcher("/WEB-INF/views/forum/create.jsp").forward(req, resp);
            return;
        }
        // /forum/{id}
        try {
            int id = Integer.parseInt(path.substring(1));
            Optional<ForumTopic> t = forumDao.findTopic(id);
            if (t.isEmpty()) { resp.sendError(404); return; }
            forumDao.incrementViews(id);
            req.setAttribute("topic",   t.get());
            req.setAttribute("replies", forumDao.findReplies(id));
            req.getRequestDispatcher("/WEB-INF/views/forum/topic.jsp").forward(req, resp);
        } catch (NumberFormatException nfe) {
            resp.sendError(404);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        User u = SessionUtil.currentUser(req);
        if (u == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }

        if ("/create".equals(path)) {
            ForumTopic t = new ForumTopic();
            t.setAuthorId(u.getId());
            t.setTitle(req.getParameter("title").trim());
            t.setContent(req.getParameter("content").trim());
            t.setCategory(req.getParameter("category"));
            int id = forumDao.createTopic(t);
            gamification.recalculate(u);   // может разблокировать «Оратор»
            SessionUtil.flashSuccess(req, "Тема создана");
            resp.sendRedirect(req.getContextPath() + "/forum/" + id);

        } else if ("/reply".equals(path)) {
            ForumReply r = new ForumReply();
            r.setTopicId(Integer.parseInt(req.getParameter("topicId")));
            r.setAuthorId(u.getId());
            r.setContent(req.getParameter("content").trim());
            forumDao.createReply(r);
            SessionUtil.flashSuccess(req, "Ответ добавлен");
            resp.sendRedirect(req.getContextPath() + "/forum/" + r.getTopicId());

        } else {
            resp.sendError(404);
        }
    }
}
