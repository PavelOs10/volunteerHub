package com.volunteerhub.servlets.admin;

import com.volunteerhub.dao.ForumDao;
import com.volunteerhub.model.ForumTopic;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/forum")
public class AdminForumServlet extends HttpServlet {

    private final ForumDao forumDao = new ForumDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("topics", forumDao.findTopics());
        req.getRequestDispatcher("/WEB-INF/views/admin/forum.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        try {
            switch (action) {
                case "update" -> {
                    ForumTopic t = forumDao.findTopic(Integer.parseInt(req.getParameter("id"))).orElseThrow();
                    t.setTitle(req.getParameter("title"));
                    t.setContent(req.getParameter("content"));
                    t.setCategory(req.getParameter("category"));
                    t.setPinned("on".equals(req.getParameter("pinned")));
                    t.setClosed("on".equals(req.getParameter("closed")));
                    forumDao.updateTopic(t);
                    SessionUtil.flashSuccess(req, "Тема обновлена");
                }
                case "pin" -> {
                    forumDao.togglePin(Integer.parseInt(req.getParameter("id")));
                    SessionUtil.flashSuccess(req, "Готово");
                }
                case "close" -> {
                    forumDao.toggleClose(Integer.parseInt(req.getParameter("id")));
                    SessionUtil.flashSuccess(req, "Готово");
                }
                case "delete" -> {
                    forumDao.deleteTopic(Integer.parseInt(req.getParameter("id")));
                    SessionUtil.flashSuccess(req, "Тема удалена");
                }
            }
        } catch (Exception ex) {
            SessionUtil.flashError(req, "Ошибка: " + ex.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/forum");
    }
}
