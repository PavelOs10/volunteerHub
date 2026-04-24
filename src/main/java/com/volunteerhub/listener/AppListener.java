package com.volunteerhub.listener;

import com.volunteerhub.util.DatabaseManager;
import com.volunteerhub.util.PasswordUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebListener
public class AppListener implements ServletContextListener {
    private static final Logger log = LoggerFactory.getLogger(AppListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        log.info("=== Старт приложения VolunteerHub ===");
        DatabaseManager.init();
        sce.getServletContext().setAttribute("appName", "VolunteerHub");
        ensureDemoPasswords();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        log.info("=== Остановка приложения ===");
        DatabaseManager.shutdown();
    }

    private void ensureDemoPasswords() {
        String[] demoEmails = { "admin@vhub.ru", "demo@mail.ru", "anna@mail.ru", "petr@mail.ru", "maria@mail.ru" };
        String plainPassword = "password123";

        try (Connection c = DatabaseManager.getConnection()) {
            for (String email : demoEmails) {
                String currentHash = null;
                try (PreparedStatement ps = c.prepareStatement("SELECT password_hash FROM users WHERE email = ?")) {
                    ps.setString(1, email);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) currentHash = rs.getString(1);
                    }
                }
                if (currentHash == null) continue;

                if (!PasswordUtil.verify(plainPassword, currentHash)) {
                    String newHash = PasswordUtil.hash(plainPassword);
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE users SET password_hash = ? WHERE email = ?")) {
                        ps.setString(1, newHash);
                        ps.setString(2, email);
                        ps.executeUpdate();
                    }
                    log.info("Обновлён пароль для демо-пользователя: {}", email);
                }
            }
        } catch (Exception e) {
            log.warn("Не удалось проверить/обновить демо-пароли: {}", e.getMessage());
        }
    }
}
