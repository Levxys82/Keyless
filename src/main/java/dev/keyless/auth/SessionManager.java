package dev.keyless.auth;

import dev.keyless.models.AuthSession;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SessionManager {

    private final Map<UUID, AuthSession> sessions  = new HashMap<>();
    private final Set<UUID> loggedIn               = new HashSet<>();

    public AuthSession create(UUID uuid, String name, boolean registering) {
        AuthSession session = new AuthSession(name, registering);
        sessions.put(uuid, session);
        return session;
    }

    public AuthSession get(UUID uuid)  { return sessions.get(uuid); }
    public boolean has(UUID uuid)      { return sessions.containsKey(uuid); }
    public void remove(UUID uuid)      { sessions.remove(uuid); }

    public void setLoggedIn(UUID uuid) {
        sessions.remove(uuid);
        loggedIn.add(uuid);
    }

    public boolean isLoggedIn(UUID uuid) { return loggedIn.contains(uuid); }

    public void logout(UUID uuid) {
        sessions.remove(uuid);
        loggedIn.remove(uuid);
    }

    public void clearAll() {
        sessions.clear();
        loggedIn.clear();
    }
}
