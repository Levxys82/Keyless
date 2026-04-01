package dev.keyless.models;

public class AuthSession {

    public enum State {
        WAITING_PASSWORD,
        WAITING_CONFIRM_PASSWORD,
        WAITING_EMAIL,
        AUTHENTICATED
    }

    private final String playerName;
    private final boolean registering;
    private final long startedAt;

    private State state;
    private String firstPassword;
    private int failedAttempts;

    public AuthSession(String playerName, boolean registering) {
        this.playerName  = playerName;
        this.registering = registering;
        this.state       = State.WAITING_PASSWORD;
        this.failedAttempts = 0;
        this.startedAt   = System.currentTimeMillis();
    }

    public String getPlayerName()               { return playerName; }
    public boolean isRegistering()              { return registering; }
    public long getStartedAt()                  { return startedAt; }

    public State getState()                     { return state; }
    public void setState(State state)           { this.state = state; }

    public String getFirstPassword()            { return firstPassword; }
    public void setFirstPassword(String p)      { this.firstPassword = p; }

    public int getFailedAttempts()              { return failedAttempts; }
    public void incrementFailedAttempts()       { this.failedAttempts++; }

    public long getElapsedSeconds() {
        return (System.currentTimeMillis() - startedAt) / 1000;
    }
}
