package com.volunteerhub.util;

import com.volunteerhub.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Удобный доступ к текущему пользователю из сессии. */
public final class SessionUtil {
    public static final String USER_KEY = "currentUser";
    public static final String FLASH_SUCCESS = "flashSuccess";
    public static final String FLASH_ERROR   = "flashError";

    private SessionUtil() {}

    public static User currentUser(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (User) s.getAttribute(USER_KEY);
    }

    public static void login(HttpServletRequest req, User user) {
        req.getSession(true).setAttribute(USER_KEY, user);
    }

    public static void refresh(HttpServletRequest req, User updated) {
        HttpSession s = req.getSession(false);
        if (s != null) s.setAttribute(USER_KEY, updated);
    }

    public static void logout(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
    }

    public static boolean isLogged(HttpServletRequest req)  { return currentUser(req) != null; }
    public static boolean isAdmin (HttpServletRequest req)  {
        User u = currentUser(req);
        return u != null && u.isAdmin();
    }

    public static void flashSuccess(HttpServletRequest req, String msg) {
        req.getSession(true).setAttribute(FLASH_SUCCESS, msg);
    }
    public static void flashError(HttpServletRequest req, String msg) {
        req.getSession(true).setAttribute(FLASH_ERROR, msg);
    }
}
