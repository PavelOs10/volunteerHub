package com.volunteerhub.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.volunteerhub.dao.ChatDao;
import com.volunteerhub.model.User;
import com.volunteerhub.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.*;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpoint;
import jakarta.websocket.server.ServerEndpointConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint(value = "/ws/chat", configurator = ChatEndpoint.Configurator.class)
public class ChatEndpoint {

    private static final Logger log = LoggerFactory.getLogger(ChatEndpoint.class);
    private static final Set<Session> SESSIONS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private final ChatDao chatDao = new ChatDao();

    /** Конфигуратор, чтобы подтащить HttpSession в WebSocket. */
    public static class Configurator extends ServerEndpointConfig.Configurator {
        @Override
        public void modifyHandshake(ServerEndpointConfig cfg, HandshakeRequest req, HandshakeResponse res) {
            HttpSession http = (HttpSession) req.getHttpSession();
            if (http != null) cfg.getUserProperties().put(HttpSession.class.getName(), http);
        }
    }

    @OnOpen
    public void onOpen(Session session, EndpointConfig cfg) {
        HttpSession http = (HttpSession) cfg.getUserProperties().get(HttpSession.class.getName());
        User user = http == null ? null : (User) http.getAttribute(SessionUtil.USER_KEY);
        if (user == null) {
            try { session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Not authorized")); }
            catch (Exception ignored) {}
            return;
        }
        session.getUserProperties().put("user", user);
        SESSIONS.add(session);

        broadcast(Map.of(
                "type",  "system",
                "text",  user.getUsername() + " зашёл в чат",
                "time",  LocalDateTime.now().format(TIME),
                "online", SESSIONS.size()
        ));
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        User user = (User) session.getUserProperties().get("user");
        if (user == null || message == null || message.isBlank()) return;
        String clean = message.trim();
        if (clean.length() > 500) clean = clean.substring(0, 500);

        chatDao.save(user.getId(), clean);

        broadcast(Map.of(
                "type",     "msg",
                "userId",   user.getId(),
                "username", user.getUsername(),
                "avatar",   user.getAvatarUrl(),
                "text",     clean,
                "time",     LocalDateTime.now().format(TIME)
        ));
    }

    @OnClose
    public void onClose(Session session) {
        SESSIONS.remove(session);
        User user = (User) session.getUserProperties().get("user");
        if (user != null) {
            broadcast(Map.of(
                    "type",  "system",
                    "text",  user.getUsername() + " покинул чат",
                    "time",  LocalDateTime.now().format(TIME),
                    "online", SESSIONS.size()
            ));
        }
    }

    @OnError
    public void onError(Session s, Throwable t) {
        log.warn("WebSocket error: {}", t.getMessage());
    }

    private void broadcast(Map<String, Object> payload) {
        try {
            String json = MAPPER.writeValueAsString(payload);
            for (Session s : SESSIONS) {
                if (s.isOpen()) s.getAsyncRemote().sendText(json);
            }
        } catch (Exception e) {
            log.error("Broadcast error", e);
        }
    }
}
