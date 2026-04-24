package com.volunteerhub.servlets.admin;

import com.volunteerhub.dao.NewsDao;
import com.volunteerhub.model.News;
import com.volunteerhub.model.User;
import com.volunteerhub.util.SessionUtil;
import com.volunteerhub.util.UploadUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/news")
@MultipartConfig(
        fileSizeThreshold = 512 * 1024,
        maxFileSize       = 5L * 1024 * 1024,
        maxRequestSize    = 8L * 1024 * 1024
)
public class AdminNewsServlet extends HttpServlet {

    private final NewsDao newsDao = new NewsDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("news", newsDao.findAll(null));
        req.getRequestDispatcher("/WEB-INF/views/admin/news.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String action = req.getParameter("action");
        User admin = SessionUtil.currentUser(req);
        try {
            switch (action) {
                case "create" -> {
                    News n = new News();
                    n.setAuthorId(admin.getId());
                    n.setTitle(req.getParameter("title"));
                    n.setContent(req.getParameter("content"));
                    handleImage(n, req, null);
                    newsDao.create(n);
                    SessionUtil.flashSuccess(req, "Новость добавлена");
                }
                case "update" -> {
                    int id = Integer.parseInt(req.getParameter("id"));
                    News existing = newsDao.findById(id, null).orElseThrow();
                    String oldImg = existing.getImageUrl();
                    News n = new News();
                    n.setId(id);
                    n.setAuthorId(existing.getAuthorId());
                    n.setTitle(req.getParameter("title"));
                    n.setContent(req.getParameter("content"));
                    handleImage(n, req, oldImg);
                    newsDao.update(n);
                    SessionUtil.flashSuccess(req, "Новость обновлена");
                }
                case "delete" -> {
                    int id = Integer.parseInt(req.getParameter("id"));
                    newsDao.findById(id, null).ifPresent(n -> UploadUtil.deleteIfLocal(n.getImageUrl()));
                    newsDao.delete(id);
                    SessionUtil.flashSuccess(req, "Новость удалена");
                }
            }
        } catch (Exception ex) {
            SessionUtil.flashError(req, "Ошибка: " + ex.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/news");
    }

    private void handleImage(News n, HttpServletRequest req, String oldImg) throws IOException, ServletException {
        Part part = null;
        try { part = req.getPart("imageFile"); } catch (IllegalStateException ignored) {}
        String uploadedUrl = UploadUtil.save(part, UploadUtil.Kind.COVER);
        if (uploadedUrl != null) {
            UploadUtil.deleteIfLocal(oldImg);
            n.setImageUrl(uploadedUrl);
            return;
        }
        String urlField = req.getParameter("imageUrl");
        if (urlField != null && !urlField.isBlank()) {
            n.setImageUrl(urlField.trim());
        } else if (oldImg != null) {
            n.setImageUrl(oldImg);
        }
    }
}
