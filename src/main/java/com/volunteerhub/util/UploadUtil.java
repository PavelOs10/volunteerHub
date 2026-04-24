package com.volunteerhub.util;

import jakarta.servlet.http.Part;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

public final class UploadUtil {

    private static final Logger log = LoggerFactory.getLogger(UploadUtil.class);
    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp");
    private static final long MAX_AVATAR_SIZE  = 3L * 1024 * 1024;
    private static final long MAX_LOGO_SIZE    = 3L * 1024 * 1024;
    private static final long MAX_COVER_SIZE   = 5L * 1024 * 1024;

    public enum Kind {
        AVATAR("avatars", "/avatar/",  MAX_AVATAR_SIZE),
        LOGO  ("logos",   "/logo/",    MAX_LOGO_SIZE),
        COVER ("projects","/cover/",   MAX_COVER_SIZE);

        final String subdir;
        final String urlPrefix;
        final long   maxSize;
        Kind(String s, String u, long m) { subdir = s; urlPrefix = u; maxSize = m; }
    }

    private UploadUtil() {}

    public static Path dirFor(Kind kind) {
        Path dir = Paths.get(System.getProperty("user.home"), "volunteerhub-uploads", kind.subdir);
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new RuntimeException("Не могу создать каталог для загрузок: " + dir, e);
        }
        return dir;
    }

    public static Path avatarsDir() { return dirFor(Kind.AVATAR); }

    public static String save(Part part, Kind kind) throws IOException {
        if (part == null || part.getSize() == 0) return null;

        if (part.getSize() > kind.maxSize) {
            throw new IOException("Файл слишком большой (макс. " + (kind.maxSize / (1024 * 1024)) + " МБ)");
        }
        String mime = part.getContentType();
        if (mime == null || !ALLOWED.contains(mime.toLowerCase())) {
            throw new IOException("Поддерживаются только JPG, PNG, GIF, WEBP");
        }

        String ext = switch (mime.toLowerCase()) {
            case "image/png"  -> ".png";
            case "image/gif"  -> ".gif";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        String fname = UUID.randomUUID().toString().replace("-", "") + ext;
        Path target = dirFor(kind).resolve(fname);

        try (InputStream in = part.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        log.info("Сохранён файл ({}): {}", kind, target);
        return kind.urlPrefix + fname;
    }

    public static String saveAvatar(Part part) throws IOException {
        return save(part, Kind.AVATAR);
    }

    public static void deleteIfLocal(String url) {
        if (url == null) return;
        for (Kind k : Kind.values()) {
            if (url.startsWith(k.urlPrefix)) {
                String fname = url.substring(k.urlPrefix.length());
                if (fname.contains("/") || fname.contains("..")) return;
                try {
                    Files.deleteIfExists(dirFor(k).resolve(fname));
                } catch (IOException e) {
                    log.warn("Не удалось удалить файл {}: {}", fname, e.getMessage());
                }
                return;
            }
        }
    }
}
