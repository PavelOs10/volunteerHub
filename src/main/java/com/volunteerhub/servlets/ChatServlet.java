package com.volunteerhub.servlets;

import com.volunteerhub.dao.ChatDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/chat")
public class ChatServlet extends HttpServlet {

    private final ChatDao chatDao = new ChatDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("history", chatDao.loadRecent(50));
        req.getRequestDispatcher("/WEB-INF/views/chat/chat.jsp").forward(req, resp);
    }
}
