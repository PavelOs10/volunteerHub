package com.volunteerhub.filter;

import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Требует авторизации для защищённых разделов. */
@WebFilter(filterName = "AuthFilter", urlPatterns = {
        "/profile/*", "/donate/*", "/forum/create", "/forum/reply",
        "/events/join", "/events/leave", "/news/like", "/reviews/create",
        "/topup/*", "/chat/*", "/admin/*"
})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest  request  = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        if (!SessionUtil.isLogged(request)) {
            SessionUtil.flashError(request, "Для этого действия нужно войти в аккаунт");
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        chain.doFilter(req, res);
    }
}
