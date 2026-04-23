package com.volunteerhub.filter;

import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter(filterName = "AdminFilter", urlPatterns = "/admin/*")
public class AdminFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest  r  = (HttpServletRequest) req;
        HttpServletResponse rr = (HttpServletResponse) res;

        if (!SessionUtil.isAdmin(r)) {
            SessionUtil.flashError(r, "Раздел доступен только администраторам");
            rr.sendRedirect(r.getContextPath() + "/");
            return;
        }
        chain.doFilter(req, res);
    }
}
