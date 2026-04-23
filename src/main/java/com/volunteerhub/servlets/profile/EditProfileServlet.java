package com.volunteerhub.servlets.profile;

import com.volunteerhub.dao.UserDao;
import com.volunteerhub.model.User;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/profile/edit")
public class EditProfileServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/profile/edit.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        User u = SessionUtil.currentUser(req);
        u.setFullName(trim(req.getParameter("fullName")));
        u.setPhone(trim(req.getParameter("phone")));
        u.setCity(trim(req.getParameter("city")));
        u.setBio(trim(req.getParameter("bio")));
        String avatar = trim(req.getParameter("avatarUrl"));
        if (avatar != null && !avatar.isBlank()) u.setAvatarUrl(avatar);

        userDao.updateProfile(u);
        SessionUtil.refresh(req, userDao.findById(u.getId()).orElse(u));
        SessionUtil.flashSuccess(req, "Профиль обновлён");
        resp.sendRedirect(req.getContextPath() + "/profile");
    }

    private String trim(String s) { return s == null ? null : s.trim(); }
}
