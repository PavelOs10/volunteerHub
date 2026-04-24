package com.volunteerhub.servlets;

import com.volunteerhub.util.UploadUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@WebServlet({"/avatar/*", "/logo/*", "/cover/*"})
public class UploadServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String servletPath = req.getServletPath();
        String path = req.getPathInfo();
        if (path == null || path.length() < 2) { resp.sendError(404); return; }

        String fname = path.substring(1);
        if (fname.contains("/") || fname.contains("..")) { resp.sendError(400); return; }

        UploadUtil.Kind kind = switch (servletPath) {
            case "/avatar" -> UploadUtil.Kind.AVATAR;
            case "/logo"   -> UploadUtil.Kind.LOGO;
            case "/cover"  -> UploadUtil.Kind.COVER;
            default        -> null;
        };
        if (kind == null) { resp.sendError(404); return; }

        Path file = UploadUtil.dirFor(kind).resolve(fname);
        if (!Files.isRegularFile(file)) { resp.sendError(404); return; }

        String mime = Files.probeContentType(file);
        if (mime == null) mime = "application/octet-stream";
        resp.setContentType(mime);
        resp.setHeader("Cache-Control", "public, max-age=604800");
        resp.setContentLengthLong(Files.size(file));

        try (OutputStream out = resp.getOutputStream()) {
            Files.copy(file, out);
        }
    }
}
